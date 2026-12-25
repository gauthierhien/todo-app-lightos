# To-do

One list of things to do. Nothing more.

<p align="center">
  <img src="screenshots/1-list.png" width="32%" alt="The list, open to-dos on top and completed ones struck through">
  <img src="screenshots/2-edit.png" width="32%" alt="Editing a to-do">
  <img src="screenshots/3-clear.png" width="32%" alt="Clearing completed to-dos">
</p>

Not on the Light Tool Library yet. In the meantime, you can [build it from source](#build-from-source).

## What it does

- **One list.** Open to-dos on top, completed ones below, checked and struck through.
- **Quick to use.** Tap the circle to check or uncheck a to-do, tap its text to edit or delete it.
- **Clean up in one go.** Clear all completed to-dos at once.
- **Nothing more.** No dates, no reminders, no multiple lists, no account.

## Privacy

Your to-dos are stored only on your phone, in the tool's `todo` folder (visible in the Light Tool Manager, so they are included in your backups). The tool makes no network request: no account, no analytics, no tracking. The APK may list permissions such as `INTERNET` that come from the Light SDK itself; the tool does not use them.

## Build from source

You need JDK 17 and the Android SDK, with `JAVA_HOME` and `ANDROID_HOME` set.

```bash
./gradlew :tool:testDebugUnitTest :tool:assembleDebug
```

The APK is written to `tool/build/outputs/apk/debug/`. To put it on a Light Phone III, see [sideloading](docs/sideloading).

## Built with the Light SDK

To-do is a community tool for LightOS, not made by Light. Its code is in [`tool/`](tool). The rest of this repository is the [Light SDK](https://github.com/lightphone/light-sdk) it is built against; to make your own tool, start there.

## License

MIT, see [LICENSE](LICENSE).
