# Location Privacy Control for Samsung Galaxy

<img src="docs/location-control.svg" width="72" alt="Blue View’s gold and blue switch logo">

**A Blue View Android app by Frank Perez.** Location Privacy Control for Samsung Galaxy puts two manual controls on one screen. One button changes Android’s main Location setting. The other turns Samsung’s receiver-side Wi-Fi L4S setting on or off.

<img src="docs/location-control.png" width="390" alt="Location Privacy Control for Samsung Galaxy showing separate Location and Wi-Fi L4S buttons, with Location off and Wi-Fi L4S off">

## Phone compatibility

| Phone tested | Software tested | Location switch | Wi-Fi L4S switch |
| --- | --- | --- | --- |
| Samsung Galaxy S24 Ultra (SM-S928U1) | Android 17 · One UI 9.0 | On and Off verified | On and Off verified |

**Other Galaxy models and software versions are unverified.** Android 12 (API 31) is the minimum for installation. Both switches require the one-time ADB grant in [Install](#install). Wi-Fi L4S also requires Samsung firmware that exposes the setting. If the app shows **Unavailable** for L4S, that button is disabled; you can still try the separate Location control.

To compare your phone, open **Settings → About phone** for the model, then **Software information** for the Android and One UI versions. [Samsung’s instructions](https://www.samsung.com/ae/support/mobile-devices/how-to-check-the-operating-system-of-samsung-galaxy-devices/)

Tested another model? [Report compatibility](https://github.com/frank-blueview-ai/location-privacy-control-for-samsung-galaxy/issues/new) with the model, Android and One UI versions, and the result for each switch. No serial number, IMEI or screenshot is needed.

## Reading the buttons

| Control | Color and state | What it means |
| --- | --- | --- |
| Location | Green · **OFF** | The main location switch is off for ordinary apps. |
| Location | Red · **ON** | An app with permission can request location. Red alone does not indicate active use or sharing. |
| Wi-Fi L4S | Gray · **OFF** | Samsung’s receiver-side L4S option is disabled. |
| Wi-Fi L4S | Blue · **ON** | The option is enabled on the phone. |
| Wi-Fi L4S | Amber · **AUTO** | Samsung decides when to enable the feature. |
| Wi-Fi L4S | Gray · **Unavailable** | The phone does not expose a recognized value. The button is disabled. |

Each button names its current state and what a tap will do. The L4S colors describe network performance settings.

## Blue View

Built by Frank Perez. [Blue View](https://blueview.ai) · [BVOS](https://bvos.blueview.ai) · [App page](https://frank-blueview-ai.github.io/location-privacy-control-for-samsung-galaxy/)

## Who is it for?

Location Privacy Control for Samsung Galaxy is for people who want to choose when their phone can use location, and Galaxy owners who want to test Wi-Fi L4S compatibility. Frank Perez built it for Blue View on an Omarchy workstation. The app runs on Android. Open **About Location** or **About Wi-Fi L4S** in the app to read the guides offline.

## Location

**What and why.** This is Android’s main Location switch. Turn it on when you want directions or a local weather forecast. Turn it off afterward if you prefer to choose when ordinary apps can access the phone’s position. Features such as live navigation may stop working while it is off.

**How and who.** Tap the Location button and check its new state. You control the main switch, and Android also enforces a separate permission for each app. An app with an existing grant can resume using location when the main switch comes back on. On Galaxy devices, open **Settings → Location → App permissions** to select **Ask every time** for apps that offer it. Google Maps Timeline and Google Location Sharing have their own controls. [Android app permissions](https://support.google.com/android/answer/9431959) · [Maps Timeline](https://support.google.com/maps/answer/6258979) · [Google Location Sharing](https://support.google.com/accounts/answer/9363497)

**Technical details.** Location Privacy Control for Samsung Galaxy reads `LocationManager.isLocationEnabled()` and writes the secure `location_mode` setting for the current Android user. The app never requests coordinates. The main switch does not erase saved activity. Emergency location behavior depends on the device and region.

## Wi-Fi L4S

**What and why.** L4S stands for *Low Latency, Low Loss, and Scalable Throughput*. On compatible networks, equipment can mark packets as a queue begins to fill. The receiver reports the marks and the sender can adjust its pace. For example, that can keep a call responsive during a large download. Turning L4S off can help diagnose a connection that joins Wi-Fi successfully but times out when opening websites.

**How and who.** You choose the phone setting. The access network and remote endpoint also influence how a connection behaves. To compare modes, open the same site on the same Wi-Fi with L4S On, then Off. Confirm Wi-Fi carries both tests, since automatic cellular fallback can make a failed Wi-Fi connection look healthy. The setting applies across Wi-Fi networks. Where supported, Samsung also offers Auto under **Intelligent Wi-Fi → Connectivity labs**.

**Technical details.** ECN means *Explicit Congestion Notification*. TCP can request more precise feedback, called Accurate ECN, in its initial handshake. Some network equipment drops that request. If Off restores connectivity, that is evidence for a compatibility investigation. A timeout by itself has many possible causes. The app reads Samsung’s `sem_wifi_l4s_enabled` value, displays Off, On or Auto, and lets you select Off or On. [L4S architecture](https://www.rfc-editor.org/rfc/rfc9330.html) · [Accurate ECN in TCP](https://www.rfc-editor.org/rfc/rfc9768.html)

## Permissions

Android requires `WRITE_SECURE_SETTINGS` for these changes. It is a broad permission, so inspect the source and grant it only to a build you trust. Location Privacy Control for Samsung Galaxy uses it for the two settings above. The app requests neither location data nor internet access and runs only when opened.

## Install

Download **LocationPrivacyControlForSamsungGalaxy.apk** from [Releases](https://github.com/frank-blueview-ai/location-privacy-control-for-samsung-galaxy/releases/latest). Use Android SDK Platform Tools on your computer and authorize your device for ADB debugging. Install the APK and grant its settings permission once for the primary phone user.

```sh
adb install --user 0 -r LocationPrivacyControlForSamsungGalaxy.apk
adb shell pm grant --user 0 local.galaxy.switches android.permission.WRITE_SECURE_SETTINGS
```

Open **Location Privacy Control for Samsung Galaxy** from the app drawer. You can turn debugging off after setup. To withdraw the settings permission, run the following command.

```sh
adb shell pm revoke --user 0 local.galaxy.switches android.permission.WRITE_SECURE_SETTINGS
```

## Build from source

Use JDK 17, Android SDK Platform 35, Android SDK Build Tools 35.0.1, and the `zip` utility. Generate a PKCS12 signing key with the alias `galaxy-switches` for your own builds. Keep the keystore and its password file outside the checkout.

```sh
export ANDROID_JAR="$ANDROID_SDK_ROOT/platforms/android-35/android.jar"
export BUILD_TOOLS="$ANDROID_SDK_ROOT/build-tools/35.0.1"
export SIGNING_KEY="/path/to/your/keystore.p12"
export SIGNING_PASS_FILE="/path/to/your/keystore-password-file"
./build.sh
```

The build produces a signed, verified `LocationPrivacyControlForSamsungGalaxy.apk`. Android requires the same signing key to install an update over an existing copy.

## License and credits

Copyright 2026 Frank Perez. Released under the [Apache License, Version 2.0](LICENSE). See [NOTICE](NOTICE) for attribution. Section 6 of the license covers trademarks.
