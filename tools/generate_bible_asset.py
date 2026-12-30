#!/usr/bin/env python3
"""Generate the bundled Manna Telugu Bible asset from the pinned upstream dataset.

Source: godlytalias/Bible-Database Telugu (GPLv3), derived from Wordproject.
The output is a deterministic gzip-compressed UTF-8 text asset read by
BundledBibleTextSource.
"""

import argparse
import gzip
import json
import re
import urllib.request
from pathlib import Path

UPSTREAM_COMMIT = "edd4eb0a80ddeaea54ec0b2ff3e1cb72c09b85d0"
UPSTREAM_BASE = (
    f"https://raw.githubusercontent.com/godlytalias/Bible-Database/{UPSTREAM_COMMIT}/Telugu"
)
ASSET_HEADER = "MANNA-BIBLE-ASSET 1"
DEFAULT_OUTPUT = (
    Path(__file__).resolve().parent.parent
    / "src/main/assets/bible/telugu_bible.bin"
)


def read_source(local_path, url):
    if local_path is not None:
        return Path(local_path).read_text(encoding="utf-8")
    with urllib.request.urlopen(url) as response:
        return response.read().decode("utf-8")


def parse_book_names(books_h):
    names = [" ".join(raw.split()) for raw in re.findall(r'"([^"]*)"', books_h)]
    if len(names) != 66:
        raise ValueError(f"Expected 66 book names, found {len(names)}")
    if any(not name for name in names):
        raise ValueError("Book names must not be blank")
    return names


def parse_bible_books(bible_json):
    books = json.loads(bible_json).get("Book")
    if not isinstance(books, list) or len(books) != 66:
        raise ValueError("Expected 66 books in bible.json")
    return books


def chapter_line(chapter):
    verses = [entry["Verse"] for entry in chapter["Verse"]]
    if any("\t" in text or "\n" in text or "\r" in text for text in verses):
        raise ValueError("Verse text contains a line or field delimiter")
    return "\t".join([str(len(verses)), *verses])


def encode_asset(names, books):
    lines = [ASSET_HEADER]
    for name, book in zip(names, books):
        chapters = book["Chapter"]
        if not chapters:
            raise ValueError(f"Book {name!r} has no chapters")
        lines.append(f"{name}\t{len(chapters)}")
        for chapter in chapters:
            if not chapter["Verse"]:
                raise ValueError(f"Book {name!r} has an empty chapter")
            lines.append(chapter_line(chapter))
    return ("\n".join(lines) + "\n").encode("utf-8")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--bible-json", type=Path)
    parser.add_argument("--books-h", type=Path)
    parser.add_argument("--output", type=Path, default=DEFAULT_OUTPUT)
    args = parser.parse_args()

    books_h = read_source(args.books_h, f"{UPSTREAM_BASE}/books.h")
    bible_json = read_source(args.bible_json, f"{UPSTREAM_BASE}/bible.json")
    names = parse_book_names(books_h)
    books = parse_bible_books(bible_json)
    asset = encode_asset(names, books)

    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_bytes(gzip.compress(asset, compresslevel=9, mtime=0))

    chapters = sum(len(book["Chapter"]) for book in books)
    verses = sum(
        len(chapter["Verse"]) for book in books for chapter in book["Chapter"]
    )
    print(
        f"Wrote {args.output}: {len(names)} books, {chapters} chapters, "
        f"{verses} verses, {args.output.stat().st_size} bytes"
    )


if __name__ == "__main__":
    main()
