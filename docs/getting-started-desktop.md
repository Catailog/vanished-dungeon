# Building for desktop

## Quick start

You need a [JDK](https://adoptium.net/). Java 21 is recommended.

Fork this repository and clone it, or press 'Code' then 'Download ZIP' on the [main page](https://github.com/Catailog/vanished-dungeon) and unzip it. Then, from the project folder:
- `./gradlew desktop:debug` runs the game in debug mode.
- `./gradlew desktop:phone` runs it in a phone-sized portrait window.
- `./gradlew desktop:release` builds a JAR in `desktop/build/libs`. Players need [Java](https://www.java.com/en/download/) to run it.
- `./gradlew desktop:jpackageImage` builds a standalone app in `desktop/build/jpackage`. Players don't need Java, but it's bigger, slower to build, and only for the OS you build on.

## Using an IDE

[Android Studio](https://developer.android.com/studio) and [IntelliJ](https://www.jetbrains.com/idea/download) both work. Android Studio also lets you [build for Android](getting-started-android.md).

Open the folder and accept the defaults, then add a Gradle run configuration: project `vanished-dungeon:desktop`, task `debug`, `release` or `jpackageImage`.

## Standalone builds

The settings are in the `runtime` block of [desktop/build.gradle](../desktop/build.gradle), using [jpackage](https://docs.oracle.com/en/java/javase/21/docs/specs/man/jpackage.html) and [Badass Runtime](https://badass-runtime-plugin.beryx.org/releases/latest/).

- Windows and Linux: you get a folder. Zip it before sharing.
- macOS: you get a .app. Most players will need it [notarized](https://developer.apple.com/documentation/security/notarizing_macos_software_before_distribution), which takes a paid Apple Developer membership. [desktop/notarize.sh](../desktop/notarize.sh) helps once that's set up.

## Publish

Anyone who gets your build must be able to get its source (GPLv3). A public fork with your changes pushed and a tag for each release covers that.
