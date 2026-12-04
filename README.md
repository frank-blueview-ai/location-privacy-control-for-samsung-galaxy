# Galaxy Switches

<img src="docs/galaxy-switches.svg" width="72" alt="Blue View’s gold and blue switch logo">

**A Blue View Android app by Frank Perez.** Galaxy Switches puts two manual controls on one screen. One button changes Android’s main Location setting. The other turns Samsung’s receiver-side Wi-Fi L4S setting on or off.

<img src="docs/galaxy-switches.png" width="390" alt="Galaxy Switches showing separate Location and Wi-Fi L4S buttons, each displaying its current state">

## What the buttons do

- **Location** controls the device’s main Location switch for the current Android user. Individual app permissions, saved history and live-sharing preferences are managed separately.
- **Wi-Fi L4S** controls low-latency congestion signaling on compatible Samsung software. The button displays Samsung’s current value, including Auto if selected in Settings. Tapping it selects On or Off.

The app requests one permission, `WRITE_SECURE_SETTINGS`, to perform those writes. This is a powerful Android permission. The app requests neither location data nor internet access and runs only when opened.

## Install

Download **GalaxySwitches.apk** from [Releases](https://github.com/frank-blueview-ai/galaxy-switches/releases/latest). Use Android SDK Platform Tools on your computer and authorize your device for ADB debugging. Install the APK and grant its settings permission once for the primary phone user.

```sh
adb install --user 0 -r GalaxySwitches.apk
adb shell pm grant --user 0 local.galaxy.switches android.permission.WRITE_SECURE_SETTINGS
```

Open **Galaxy Switches** from the app drawer. You can turn debugging off after setup. To withdraw the settings permission, run:

```sh
adb shell pm revoke --user 0 local.galaxy.switches android.permission.WRITE_SECURE_SETTINGS
```

Requires Android 12 or later. Galaxy S24 Ultra hardware was used for testing. L4S availability depends on Samsung firmware. An unavailable setting is shown as disabled.

## Build from source

Use JDK 17, Android SDK Platform 35, Android SDK Build Tools 35.0.1, and the `zip` utility. Generate a PKCS12 signing key with the alias `galaxy-switches` for your own builds. Keep the keystore and its password file outside the checkout.

```sh
export ANDROID_JAR="$ANDROID_SDK_ROOT/platforms/android-35/android.jar"
export BUILD_TOOLS="$ANDROID_SDK_ROOT/build-tools/35.0.1"
export SIGNING_KEY="/path/to/your/keystore.p12"
export SIGNING_PASS_FILE="/path/to/your/keystore-password-file"
./build.sh
```

The build produces a signed, verified `GalaxySwitches.apk`. Android requires the same signing key to install an update over an existing copy.

## License and credits

Copyright 2026 Frank Perez. Released under the [Apache License, Version 2.0](LICENSE). See [NOTICE](NOTICE) for attribution. Section 6 of the license covers trademarks.
