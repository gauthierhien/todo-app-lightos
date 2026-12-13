# To-do for LightOS

This repo is a clone of [lightphone/light-sdk](https://github.com/lightphone/light-sdk) (remote `upstream`, SDK 0.4.4). The tool lives only in `tool/` (`com.gauthierhien.todo`, label "To-do"); everything else is the SDK and stays untouched so `git pull upstream main` keeps working. Always pass `-R gauthierhien/todo-app-lightos` to `gh` (plain `gh` resolves to upstream). Commits use code@hien.design (repo-local git config).

Naming: "todo" for everything internal (folder, repo, package, data folder `todo`), "To-do" for everything the user sees.

A single list of to-dos: open ones on top, completed ones below, checked and struck through. Spec: `spec.md` (French). Submission notes: `SUBMISSION.md`. Linear project: "Todo App LightOS" (P-GAU-29), stories GAU-593 (S1 setup) to GAU-600 (S8 submission).

Conventions inherited from Countdowns, Trails, Babylog and Subscriptions: command line only (no Android Studio), emulator AVD `LP3`, phone install with `tool/scripts/upload_tool.py` and the git-excluded `device/` keys, LightOS components first, bar labels in CAPS, no long-press, no animation, scroll wheel left to the system, plain JVM tests with `kotlin.test`, UI in US English only. Never use the em-dash character.

The repo stays private until submission; making it public and every publishing step need Gauthier's OK.

## Build and test

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17) ANDROID_HOME=$HOME/Library/Android/sdk
./gradlew :tool:testDebugUnitTest :tool:assembleDebug
$ANDROID_HOME/emulator/emulator -avd LP3 -no-audio -no-snapshot-save &
$ANDROID_HOME/platform-tools/adb install -r tool/build/outputs/apk/debug/tool-debug.apk
$ANDROID_HOME/platform-tools/adb shell monkey -p com.gauthierhien.todo -c android.intent.category.LAUNCHER 1
```

Light Phone III (USB cable, Tool Manager open): `./gradlew :tool:assembleDebug && python3 tool/scripts/upload_tool.py http://lightphone-4422.local:54448 device/auth-key.txt`. Check the APK date before uploading. Quit and relaunch the phone's Tool Manager after an install. Shut the emulator down when done (`adb emu kill`).

## Code layout

- `TodoEntryPoint.kt`: Tool Manager folder `todo` (one path segment, backed up).
- `ListScreen.kt`: initial screen (placeholder until S4).
- Planned: `model/` and `logic/` and `store/` without any `android.*` import, covered by JVM tests; `ui/` for the screens (reuse `ScrollColumn`, `swipeBack` and `DeleteScreen` from Subscriptions).

## Data

`files/shared/todo/todos.json` (field `version: 1`), through `LightFileShare.writeBytes` (atomic). Read it on the emulator with `adb shell run-as com.gauthierhien.todo cat files/shared/todo/todos.json`.
