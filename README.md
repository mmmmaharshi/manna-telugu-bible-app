# Holy Manna - Offline Telugu Bible

An offline Jetpack Compose Android app for reading the Telugu Bible and marking Verses.

## Run on a connected phone

Enable USB debugging, plug the phone in, accept the prompt, then:

```sh
./gradlew installDebug
adb shell am start -n com.maharshi.mannabible/.MainActivity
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
adb shell am force-stop com.maharshi.mannabible
adb shell am start -n com.maharshi.mannabible/.MainActivity --es compose.reload.orchestration.port 42179
```

## Build only

```sh
./gradlew assembleDebug
```

The APK is in `build/outputs/apk/debug/`.

## Bible dataset

The app bundles the Telugu Bible SQLite database generated from
[godlytalias/Bible-Database](https://github.com/godlytalias/Bible-Database) (`Telugu/holybible.db`
and `Telugu/books.h`): 66 Books, 1,189 Chapters, and 31,102 Verses.

The upstream data is derived from [Wordproject](http://wordproject.org) and is released under the
GNU General Public License v3 (GPLv3). Copyright © 2015 Godly T.Alias. The upstream repository
states GPLv3 and has no separate license file. The bundled database is distributed under the same
license.

Regenerate `src/main/assets/bible/telugu_bible.db` with:

```sh
python3 tools/generate_bible_db.py
```

The script reads the pinned upstream commit and writes a deterministic SQLite database with
`books` and `verses` tables and the Room identity hash. The app uses Room with
`createFromAsset` to copy the prepackaged database to its private databases directory on first open
and reads it with SQL queries.

## Fonts

All app text uses RamaneeyaWin by Appaji Ambarisha Darbha (Aditya Dreamscape Pvt. Ltd.,
Hyderabad).
