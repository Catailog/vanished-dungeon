# Building for Android

## What you need

- [Android Studio](https://developer.android.com/studio)
- An Android phone or an emulator to test on. A phone is easier.
- [Git](https://git-scm.com/downloads) and a GitHub account, if you want your own fork

## Get the code

Fork this repository and clone it, or press 'Code' then 'Download ZIP' on the [main page](https://github.com/Catailog/vanished-dungeon) and unzip it. Open the folder in Android Studio and accept the defaults. The first time takes a while because it downloads the build tools.

## Run it

Pick your device and press Run. See [Run apps](https://developer.android.com/studio/run), with sections for [phones](https://developer.android.com/studio/run/device.html) and [emulators](https://developer.android.com/studio/run/emulator).

Most of the game is in `core` and `engine`, so the [desktop build](getting-started-desktop.md) is often quicker for testing.

## Build an APK or AAB

Use 'Generate Signed App Bundle or APK' in the Build menu ([guide](https://developer.android.com/studio/run/build-for-release)). An APK is for handing out directly. Google Play takes an AAB.

**Signing:** You make the key yourself, no certificate needed ([guide](https://developer.android.com/studio/publish/app-signing.html)). Back it up and keep it out of the repository. Players only get updates signed with the same key.

**R8:** Release builds use R8, which makes the app smaller and faster but stack traces harder to read ([guide](https://developer.android.com/studio/build/shrink-code)). Keep `android/build/outputs/mapping/release/mapping.txt` from each release to read them. To turn it off, set `minifyEnabled` to false in [android/build.gradle](../android/build.gradle).

## Publish

Anyone who gets your build must be able to get its source (GPLv3). A public fork with your changes pushed and a tag for each release covers that.

### Google Play

Before you publish, email Evan Debenham, the developer of Shattered Pixel Dungeon, at Evan@ShatteredPixel.com, and [open an issue](https://github.com/Catailog/vanished-dungeon/issues) here. Without the right precautions, Google will likely take your app down for impersonating Shattered Pixel Dungeon or Pixel Dungeon.

Build it with `-Pchannel=play`, which leaves out the GitHub update check and the support button. It also turns on the Google Play features: in-app purchases, saving progress to a Google account, and analytics. These talk to my projects, so set up your own first:

- **Analytics:** make a [Firebase](https://firebase.google.com/docs/android/setup) project and put its `google-services.json` in `services/analytics/playAnalytics/`. The build stops without it.
- **Play Games:** replace the number in `services/cloud/playCloud/src/main/res/values/strings.xml` with your own Play Games project ID.
- **Purchases:** make in-app products with the IDs listed in [PlayPurchases.java](/services/purchases/playPurchases/src/main/java/dev/catailog/vanisheddungeon/services/purchases/PlayPurchases.java).
