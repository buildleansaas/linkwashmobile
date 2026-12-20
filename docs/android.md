# LinkWash on Android

On Android, LinkWash is a **share target**. Share a link, pick *Wash Link*, and the cleaned link goes to the clipboard. The activity has no screen, so the share sheet closes straight away.

Android 10+ blocks apps from reading the clipboard in the background, so a background watcher isn't an option. The share target is the natural way to do it.

## Build the share receiver

You need Android Studio (or Gradle) and an Android SDK.

1. Create a new **Empty Views Activity** project in Android Studio. Name it `LinkWash`, package `com.buildleansaas.linkwashmobile`, minimum SDK 26.
2. Replace the generated `AndroidManifest.xml` with `android/ShareReceiver/app/src/main/AndroidManifest.xml`.
3. Copy `LinkWash.kt` and `ShareReceiverActivity.kt` into `app/src/main/java/com/buildleansaas/linkwashmobile/`.
4. Delete the generated `MainActivity` (and its layout) if you don't need it. The share receiver doesn't use a layout.
5. Run on a device or emulator, then install.

## Use it

1. Open a link in any app.
2. Tap **Share**.
3. Tap **Wash Link**. A "Clean link copied" toast appears, and the clean link is on the clipboard.

If *Wash Link* doesn't show up, open the share sheet's **Edit** or **More** menu and turn it on.

## Sideload without Play Store

Build a debug APK (`./gradlew assembleDebug`), copy it to the phone, and install it with "Install unknown apps" enabled for your file manager. Publishing to Google Play needs a developer account and a privacy policy URL. Use `PRIVACY.md` from this repo.

## Keep the rules in sync

`LinkWash.kt` is a port of `src/clean.js`. When you change the rules, change both files. Every case in `test/clean.test.js` should also pass in Kotlin. A tiny JVM test for that is still to be written.

## Verification status

- The Kotlin code and manifest are written, but **not compiled or run on a device yet**.
- Before you rely on this, check:
  - [ ] Build with `./gradlew assembleDebug`.
  - [ ] Share `https://x.com/user/status/123?s=20&t=abc` and check the clipboard reads `https://x.com/user/status/123`.
  - [ ] Share a plain sentence and check the clipboard doesn't change.
  - [ ] *Wash Link* shows in the share sheet on Android 14 and up.
