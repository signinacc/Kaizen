<p align="center">
  <img src="app/src/main/res/drawable-nodpi/kaizen_wordmark.jpg" alt="Kaizen" width="72%">
</p>

<h1 align="center">Kaizen</h1>

<p align="center">
  A free, open-source Android app blocker for more intentional screen time.<br>
  No subscription. No account. Your settings and usage data stay on your device.
</p>

<p align="center">
  <img src="store-listing/readme/screens/home.png" alt="Kaizen home screen with screen-time and blocking summaries" width="23%">
  <img src="store-listing/readme/screens/delay.png" alt="Delay screen with a countdown and a choice to leave" width="23%">
  <img src="store-listing/readme/screens/hard-block.png" alt="Hard-block screen with a Go Back action" width="23%">
  <img src="store-listing/readme/screens/nuke.png" alt="Nuke Mode controls" width="23%">
</p>

<p align="center"><sub>Fresh CI renders of Kaizen's real Android UI components, using fictional sample data—not screenshots from a user's phone.</sub></p>

---

Kaizen adds a deliberate pause before distracting apps, offers stronger blocks when you want them, and helps you understand where your time goes. You choose which apps and sites to target and how much friction to add.

## What it can do

### App and website controls

- **Delay, breathing, and hold-to-open:** Add a short pause before a selected app opens. In hold mode, the countdown runs only while you keep holding.
- **Hard blocks and schedules:** Block apps at chosen times, on selected days, or for a window after your first unlock.
- **Daily limits:** Set app or supported site time budgets. Limits apply to the configured target.
- **Website rules:** Use browser website blocking and content-filter rules. Matching depends on Kaizen being able to inspect the browser's visible URL or page title; this is not DNS-level or VPN-based filtering.
- **Feed controls:** Rules can target supported in-app surfaces such as YouTube Shorts, Instagram Reels, and TikTok's For You feed. Detection depends on the app's UI and Android accessibility access, and may change when those apps update.
- **YouTube link allowlist:** Optionally allow specific YouTube video or playlist links detected in supported browsers. This does not yet provide native YouTube channel or in-app context allowlisting.
- **App groups and redirects:** Apply a rule to a group and put chosen alternative apps on block screens.

### Focus and self-control

- **Focus timer:** Start a timed block for apps in your Focus list, from 5 minutes to 24 hours. The countdown is persistent, the session is saved locally, and it is restored after a reboot or app update. It does not modify your permanent app rules.
- **Nuke Mode:** A separate, stronger app lock with QR/barcode unlock and timed lock options.
- **Strict Mode:** Add an unlock challenge before selected actions that weaken protection.
- **Optional wellbeing tools:** Use reminders, a whole-phone pause, grayscale mode, interaction counts, and auto-kick where supported.

### Screen-time insights

- **Daily and weekly usage:** Review screen time, app usage, blocks, walk-aways, charts, and trends.
- **Usage categories:** Assign apps to Productive, Distractions, or Others. Kaizen stores these choices locally and shows daily category totals in a proportional bar.
- **Widgets and exports:** Add supported home-screen summaries and export a file backup when you choose.

## Privacy by design

- No account, ads, analytics, or telemetry.
- The Android manifest does not request the `INTERNET` permission.
- Settings, app categories, and usage records are stored locally. Automatic Android backup is disabled; exports are user-initiated files.
- Accessibility access is used to identify the foreground app and, for supported feed/site rules, inspect visible interface elements. Usage access reads app usage durations. These permissions are sensitive; review the implementation and [privacy policy](PRIVACY.md) before enabling them.

Kaizen is open source under GPL-3.0. Review the [source](app/src/main) and [license](LICENSE).

## Platform limits

Kaizen relies on Android's Accessibility and Usage Access permissions for app controls and screen-time totals. Android and device manufacturers can stop background services; users can revoke permissions, force-stop, or uninstall the app. No ordinary Android app can guarantee unbypassable blocking. Website filtering is limited to supported browser interfaces; Kaizen does not currently run a local VPN or DNS filter.

## Build from source

Requirements: JDK 17 or newer and Android SDK Platform 36.

```bash
git clone https://github.com/signinacc/Kaizen.git
cd Kaizen
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Install it on a connected device with:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Run the JVM tests and lint checks with:

```bash
./gradlew testDebugUnitTest lintDebug
```

## Permissions

| Android access | Why Kaizen uses it |
| --- | --- |
| Accessibility service | Detects the foreground app and supported visible in-app/browser UI needed for rules. |
| Usage access | Reads per-app usage durations for screen-time reports and limits. |
| Display over other apps | Presents delay and block screens over the app being controlled. |
| Notifications and alarms | Shows ongoing status/countdown and schedules timed session expiry. Android may use an inexact alarm if exact-alarm access is unavailable. |
| Camera (optional) | Used for QR/barcode scanning and optional camera-based screens; camera access is not needed for basic app blocking. |

Kaizen is not affiliated with the apps it helps you manage. Their names and marks belong to their respective owners.

## Contributing

Bug reports, accessibility feedback, and code contributions are welcome. Please open an issue or pull request in this repository. See [the project backlog](docs/BACKLOG.md) and [testing notes](docs/TESTING.md) before making larger changes.

## License

[GNU General Public License v3.0](LICENSE)
