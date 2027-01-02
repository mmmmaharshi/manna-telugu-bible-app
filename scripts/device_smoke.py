#!/usr/bin/env python3
"""Small adb/uiautomator helper for checking the Manna Android app."""

import argparse
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

APP_PACKAGE = "com.maharshi.mannabible"
READER_LABELS = ("చదవండి", "హైలెట్లు", "సెట్టింగులు")
PICKER_DESC = "పుస్తకాలు మరియు అధ్యాయాలను ఎంచుకోవడానికి తెరవండి"
DUMP_PATH = "/data/local/tmp/manna_window_dump.xml"
RETRY_DELAY_SECONDS = 0.5
DUMP_ATTEMPTS = 5
BOUNDS = re.compile(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]")


def adb_command(serial):
    return ["adb", *(["-s", serial] if serial else [])]


def run_adb(serial, *args):
    command = adb_command(serial) + list(args)
    result = subprocess.run(command, capture_output=True, text=True)
    if result.returncode != 0:
        detail = result.stderr.strip() or result.stdout.strip()
        raise RuntimeError(f"{' '.join(command)} failed: {detail}")
    return result.stdout


def dump_ui(serial=None):
    last_error = None
    for _ in range(DUMP_ATTEMPTS):
        try:
            run_adb(serial, "shell", "uiautomator", "dump", DUMP_PATH)
            return ET.fromstring(run_adb(serial, "exec-out", "cat", DUMP_PATH))
        except (RuntimeError, ET.ParseError) as error:
            last_error = error
            time.sleep(RETRY_DELAY_SECONDS)
        finally:
            subprocess.run(
                adb_command(serial) + ["shell", "rm", "-f", DUMP_PATH],
                capture_output=True,
            )
    raise RuntimeError(f"uiautomator dump failed: {last_error}")


def nodes_with_attribute(root, attribute, value):
    return [node for node in root.iter("node") if node.get(attribute) == value]


def parse_center(bounds):
    match = BOUNDS.fullmatch(bounds or "")
    if match is None:
        return None
    x1, y1, x2, y2 = map(int, match.groups())
    return (x1 + x2) // 2, (y1 + y2) // 2


def wait_for_root(serial, matches, timeout, error_message):
    deadline = time.monotonic() + timeout
    while True:
        root = dump_ui(serial)
        if matches(root):
            return root
        if time.monotonic() >= deadline:
            raise RuntimeError(error_message(root))
        time.sleep(RETRY_DELAY_SECONDS)


def wait_for_center(serial, attribute, value, timeout, index):
    if index < 0:
        raise ValueError("--index must be 0 or greater")
    root = wait_for_root(
        serial,
        lambda candidate: len(nodes_with_attribute(candidate, attribute, value)) > index,
        timeout,
        lambda _: f"No node with {attribute}={value!r} appeared within {timeout}s",
    )
    node = nodes_with_attribute(root, attribute, value)[index]
    center = parse_center(node.get("bounds", ""))
    if center is None:
        raise RuntimeError(f"Matched node has invalid bounds: {node.get('bounds')}")
    return center


def tap(serial, attribute, value, timeout, index):
    x, y = wait_for_center(serial, attribute, value, timeout, index)
    run_adb(serial, "shell", "input", "tap", str(x), str(y))


def is_reader_screen(root):
    nodes = list(root.iter("node"))
    if not any(node.get("package") == APP_PACKAGE for node in nodes):
        return False
    texts = {node.get("text", "") for node in nodes}
    descriptions = {node.get("content-desc", "") for node in nodes}
    has_verse = any(re.match(r"^\d+\s", description) for description in descriptions)
    return (
        all(label in texts for label in READER_LABELS)
        and PICKER_DESC in descriptions
        and has_verse
    )


def assert_reader(serial, timeout):
    wait_for_root(
        serial,
        is_reader_screen,
        timeout,
        lambda root: (
            f"Reader screen was not visible within {timeout}s (packages: "
            f"{', '.join(sorted({node.get('package', '') for node in root.iter('node')}))})"
        ),
    )
    print("Reader screen OK")


def restore(serial=None):
    run_adb(serial, "shell", "cmd", "statusbar", "collapse")
    run_adb(serial, "shell", "settings", "put", "system", "accelerometer_rotation", "0")
    run_adb(serial, "shell", "settings", "put", "system", "user_rotation", "0")
    run_adb(serial, "shell", "settings", "put", "system", "font_scale", "1.0")


def parse_args():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--serial", help="adb serial (defaults to ANDROID_SERIAL)")
    subparsers = parser.add_subparsers(dest="command", required=True)
    dump_parser = subparsers.add_parser("dump", help="print the current UI hierarchy")
    dump_parser.add_argument("--serial", default=argparse.SUPPRESS)

    for command, attribute in (("tap-text", "text"), ("tap-desc", "content-desc")):
        tap_parser = subparsers.add_parser(command, help=f"tap a node by {attribute}")
        tap_parser.add_argument("query", help=f"exact {attribute} value")
        tap_parser.add_argument("--serial", default=argparse.SUPPRESS)
        tap_parser.add_argument("--timeout", type=float, default=5.0)
        tap_parser.add_argument("--index", type=int, default=0)

    reader_parser = subparsers.add_parser("assert-reader", help="check that the reader screen is visible")
    reader_parser.add_argument("--serial", default=argparse.SUPPRESS)
    reader_parser.add_argument("--timeout", type=float, default=5.0)

    restore_parser = subparsers.add_parser("restore", help="close the shade and reset orientation/font scale")
    restore_parser.add_argument("--serial", default=argparse.SUPPRESS)
    return parser.parse_args()


def main():
    args = parse_args()
    try:
        if args.command == "dump":
            print(ET.tostring(dump_ui(args.serial), encoding="unicode"))
        elif args.command == "tap-text":
            tap(args.serial, "text", args.query, args.timeout, args.index)
        elif args.command == "tap-desc":
            tap(args.serial, "content-desc", args.query, args.timeout, args.index)
        elif args.command == "assert-reader":
            assert_reader(args.serial, args.timeout)
        elif args.command == "restore":
            restore(args.serial)
    except (RuntimeError, ValueError) as error:
        print(f"error: {error}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
