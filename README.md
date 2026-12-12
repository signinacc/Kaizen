<p align="center">
  <img src="app/src/main/res/drawable-nodpi/kaizen_wordmark.jpg" alt="Kaizen" width="68%">
</p>

<h1 align="center">Kaizen</h1>

<p align="center">
  A free, open-source Android app blocker for more intentional screen time.<br>
  No subscription. No account. Your settings and usage data stay on your device.
</p>

<p align="center">
  <img src="store-listing/readme/screens/home.png" alt="Kaizen home screen with screen-time, weekly insights, and blocked-app summaries" width="31%">
  <img src="store-listing/readme/screens/delay.png" alt="Kaizen delay screen with a countdown and options to change your mind or pick a better app" width="31%">
  <img src="store-listing/readme/screens/hard-block.png" alt="Kaizen hard-block screen with a Go Back action and allowed alternatives" width="31%">
</p>

<p align="center"><sub>Current Kaizen UI, rendered from the app's real Android interface in CI with fictional sample data.</sub></p>

---

Kaizen helps you make intentional choices about app use. Add a pause before opening selected apps, schedule stronger blocks, and review your screen-time patterns—all without an account or telemetry.

## Features

### App and website controls

- **A pause before opening:** Choose a delay, breathing pause, or hold-to-open countdown for selected apps.
- **Schedules and limits:** Set app blocks by time and day, after your first unlock, or with daily usage budgets.
- **Website rules:** Block supported websites in browsers and apply content-filter rules. Matching relies on visible browser UI such as the URL or page title; it is not DNS- or VPN-level filtering.
- **In-app feed controls:** Target supported surfaces such as YouTube Shorts, Instagram Reels, and TikTok's For You feed. Detection relies on Android accessibility and can change when those apps update.
- **Allowlist and alternatives:** Optionally allow specific YouTube video or playlist links detected in supported browsers, group apps under shared rules, and offer alternative apps on block screens.

### Focus and self-control

- **Focus timer:** Start a temporary block for apps in your Focus list, from 5 minutes to 24 hours. The session is saved locally, restored after reboot or app update, and does not change your permanent rules.
- **Nuke Mode:** Apply a separate, stronger app lock with QR/barcode unlock and timed lock options.
- **Strict Mode:** Require an unlock challenge before selected actions that weaken protection.
- **Optional wellbeing tools:** Use reminders, a whole-phone pause, grayscale mode, interaction counts, and auto-kick where supported.

### Screen-time insights

- **Usage reports:** Review daily and weekly screen time, app usage, blocks, walk-aways, charts, and trends.
- **Categories:** Assign apps to Productive, Distractions, or Others and see local daily category totals.
- **Widgets and exports:** Add supported home-screen summaries and export a backup file when you choose.

## Privacy by design

- No account, ads, analytics, or telemetry.
- The Android manifest does not request the `INTERNET` permission.
- Settings, app categories, and usage records are stored locally. Automatic Android backup is disabled; exports are user-initiated files.
- Accessibility access identifies the foreground app and, for supported feed and website rules, inspects visible interface elements. Usage access reads app-usage durations. These permissions are sensitive; review the [implementation](app/src/main) and [privacy policy](PRIVACY.md) before enabling them.

Kaizen's Android application ID is `com.animexdevil.kaizen`. The project is open source under GPL-3.0; see the [license](LICENSE).

## Platform limits

App controls and screen-time totals rely on Android's Accessibility and Usage Access permissions. Android and device manufacturers can stop background services; users can revoke permissions, force-stop, or uninstall the app. No ordinary Android app can guarantee unbypassable blocking. Website rules are limited to supported browser interfaces; Kaizen does not currently run a local VPN or DNS filter.

## Build from source

**Requirements:** JDK 17 or newer and Android SDK Platform 36.

```bash
git clone https://github.com/signinacc/Kaizen.git
cd Kaizen
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Install it on a connected device with:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Run JVM tests and lint checks with:

```bash
./gradlew testDebugUnitTest lintDebug
```

## Android access used

| Access | Why it is used |
| --- | --- |
| Accessibility service | Detects the foreground app and supported visible in-app or browser UI needed for rules. |
| Usage access | Reads per-app usage durations for screen-time reports and limits. |
| Display over other apps | Shows delay and block screens over the app being controlled. |
| Notifications and alarms | Shows ongoing status and countdowns, and schedules timed session expiry. Android may use an inexact alarm if exact-alarm access is unavailable. |
| Camera (optional) | Scans QR codes/barcodes and supports optional camera-based screens; not required for basic app blocking. |

Kaizen is not affiliated with the apps it helps you manage. Their names and marks belong to their respective owners.

## Contributing

Bug reports, accessibility feedback, and code contributions are welcome. Please open an issue or pull request in this repository. See the [project backlog](docs/BACKLOG.md) and [testing notes](docs/TESTING.md) before making larger changes.

## License

[GNU General Public License v3.0](LICENSE)
