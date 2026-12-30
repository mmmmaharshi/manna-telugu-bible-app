# Compose Demo

A small Jetpack Compose Android app.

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
