# Chord Reader

Chord Reader fetches chord charts and tabulatures from the web, saves them, and displays them in an easy-to-read format with the chords highlighted. Chords can be transposed up or down, and a capo can be applied. Useful for changing a song's key to fit your vocal range.

## Status

This is a fork of the [ChordReader](https://github.com/marcelklehr/chordreader) app by [ Marcel Klehr ](https://github.com/marcelklehr), updated so it keeps working on current Android versions. The UI is now Kotlin and Jetpack Compose with Material 3; chord parsing, persistence, and web extraction remain Java. It works with ultimate-guitar.com.

## Build

Requirements: JDK 17 or newer, Android SDK 36, and `ANDROID_HOME` / `ANDROID_SDK_ROOT` set (or `local.properties` with `sdk.dir=...`).

```bash
./gradlew :app:assembleDebug
adb install -r ChordReader/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.rotsenacob.materialchordreader/.FindChordsActivity
```

Run the unit tests:

```bash
./gradlew :app:testDebugUnitTest
```

## Credits

Original app and design by [Nolan Lawson](https://nolanlawson.com). Original source: [nolanlawson/ChordReaderRoot](https://github.com/nolanlawson/ChordReaderRoot).

Fork lineage also includes [marcelklehr/chordreader](https://github.com/marcelklehr/chordreader).

## License

[WTFPL][1], although attribution is appreciated.

[1]: http://sam.zoy.org/wtfpl/
