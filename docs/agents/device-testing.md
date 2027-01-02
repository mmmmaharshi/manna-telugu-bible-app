# Device checks

Use the helper instead of writing ad-hoc uiautomator XML parsers:

```sh
python3 scripts/device_smoke.py dump
python3 scripts/device_smoke.py tap-text "సెట్టింగులు"
python3 scripts/device_smoke.py tap-desc "తదుపరి అధ్యాయం"
python3 scripts/device_smoke.py assert-reader
python3 scripts/device_smoke.py restore
```

Pass `--serial <id>` when more than one device is attached. `tap-text` and
`tap-desc` wait up to 5 seconds by default; change that with `--timeout`.

Before testing, note the current reading position, highlights, theme, font size,
orientation, and font scale. Do not leave the device in the notification shade
or another orientation after a check.

To restore after a check:

1. Run `python3 scripts/device_smoke.py restore`. This closes the notification
   shade and resets rotation and `font_scale` to portrait / `1.0`.
2. If the check changed reading position, highlights, theme, or verse font size,
   restore them through the app (or reset app data only with user permission).
