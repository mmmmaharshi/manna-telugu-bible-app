# Manna - Telugu Offline Bible

An offline Jetpack Compose Android app for reading the Telugu Bible and marking Verses.

## Run on a connected phone

Enable USB debugging, plug the phone in, accept the prompt, then:

```sh
./gradlew installDebug
adb shell am start -n com.example.composedemo/.MainActivity
```

## Hot reload (experimental)

Keep this running in one terminal:

```sh
./gradlew hotRun
```

After editing code, reload in another terminal:

```sh
./gradlew reload
```

Only method-body edits reload. New classes, lambdas, or structural changes need a restart.

If `reload` times out with `No ReloadClassesResult within 30s`, the app missed the startup
connection. Restart it using the port printed by `hotRun` (usually `42179`):

```sh
adb shell am force-stop com.example.composedemo
adb shell am start -n com.example.composedemo/.MainActivity --es compose.reload.orchestration.port 42179
```

## Build only

```sh
./gradlew assembleDebug
```

The APK is in `build/outputs/apk/debug/`.

## Bible dataset

The app bundles the Telugu Bible from
[godlytalias/Bible-Database](https://github.com/godlytalias/Bible-Database) (`Telugu/bible.json`
and `Telugu/books.h`): 66 Books, 1,189 Chapters, and 31,102 Verses.

The upstream data is derived from [Wordproject](http://wordproject.org) and is released under the
GNU General Public License v3 (GPLv3). Copyright © 2015 Godly T.Alias. The upstream repository
states GPLv3 and has no separate license file. The bundled asset is distributed under the same
license.

Regenerate `src/main/assets/bible/telugu_bible.bin` with:

```sh
python3 tools/generate_bible_asset.py
```

The script reads the pinned upstream commit and writes a deterministic gzipped asset.

## Fonts

Normal UI text uses [Google Sans](https://github.com/googlefonts/googlesans) from Google Fonts
under the SIL Open Font License 1.1; the license text is bundled at
`src/main/assets/licenses/GoogleSans-OFL.txt`. Telugu text uses Subhadra by the Lohit Fonts
Project contributors under the SIL Open Font License 1.1; the license text is bundled at
`src/main/assets/licenses/Subhadra-OFL.txt`.
