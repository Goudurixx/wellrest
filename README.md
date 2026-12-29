<div align="center">

<img src="docs/images/icon.png" width="96" alt="WellRest icon" />

# WellRest

**Automatic rest timer for WHOOP strength workouts.**
Finish a set, and the countdown starts on its own. When rest is over, it rings once.

[![Android CI](https://github.com/Goudurixx/wellrest/actions/workflows/android-ci.yml/badge.svg)](https://github.com/Goudurixx/wellrest/actions/workflows/android-ci.yml)
[![iOS CI](https://github.com/Goudurixx/wellrest/actions/workflows/ios-ci.yml/badge.svg)](https://github.com/Goudurixx/wellrest/actions/workflows/ios-ci.yml)
[![Release](https://img.shields.io/github/v/release/Goudurixx/wellrest?include_prereleases&sort=date)](https://github.com/Goudurixx/wellrest/releases)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-16EC9F?logo=android&logoColor=white)
![iOS 26 — in progress](https://img.shields.io/badge/iOS%2026-in%20progress-8A939C?logo=apple&logoColor=white)

<img src="docs/images/demo.gif" width="300" alt="WellRest rest dial counting down from 1:00 after tapping Start" />

</div>

---

## Platforms

| | Folder | Status |
|---|---|---|
| **Android** (Kotlin) | [`android/`](android) | ✅ Working, automatic start from WHOOP's notification. Google Play coming soon |
| **iOS** (SwiftUI) | [`ios/`](ios) | 🚧 Planned: manual one-tap start + Live Activity. See the [handover plan](ios/HANDOVER.md) |
| Website & privacy policy | [`docs/`](docs) | ✅ [goudurixx.github.io/wellrest](https://goudurixx.github.io/wellrest/) |
| Shared design tokens & copy | [`shared/`](shared) | Used by both apps |

## Screenshots (Android)

| Rest countdown, next to WHOOP's own card | App |
|:---:|:---:|
| <img src="docs/images/notification.png" width="420" alt="WellRest rest countdown above the WHOOP workout notification" /> | <img src="docs/images/main.png" width="260" alt="WellRest rest dial with presets" /> |

## Why

The WHOOP Strength Trainer tracks your sets, but it doesn't tell you when your rest is over, and
the WHOOP app can't be modified. WellRest sits next to it: it follows WHOOP's workout notification,
starts a rest countdown the moment a set ends, and alerts you when it's time for the next one.

## Features

- **Hands-free** — starts automatically when WHOOP switches from a set to “Up Next”
- **Shows what's next** — the next exercise and a live countdown, in a card styled to match WHOOP's
- **Rings once, even on vibrate** — a single chime on the media stream (so it reaches your headphones), plus a double buzz
- **Adjustable rest** — turn the crown dial from 15 s to 10 min, or tap a 30 s / 45 s / 1:00 / 1:30 / 2:00 preset
- **Smart cancel** — stops by itself if you start the next set early
- **Private by design** — no internet permission, no account, no analytics; everything stays on the phone

## How it works (Android)

```mermaid
stateDiagram-v2
    direction LR
    [*] --> Set: WHOOP card appears
    Set --> Rest: “Up Next:” becomes visible<br/>(set lasted ≥ 2 s) → start countdown
    Rest --> Set: next set starts<br/>→ cancel countdown
    Rest --> Rest: countdown ends → ring once
    Set --> [*]: card gone > 5 s (workout over)
    Rest --> [*]
```

- `WhoopListener` — a `NotificationListenerService` that ignores every app except WHOOP, inflates
  WHOOP's custom notification layout and reads **only the text that is actually visible**
  (WHOOP keeps a hidden “Up Next” label in its layout). Short blips at workout start and
  remove/re-post cycles are filtered out.
- `RestTimer` / `RestService` — the countdown, shown through a short-lived foreground service so the
  card can be fully colorized; falls back to a regular notification if Android refuses.
- `MainActivity` / `SettingsActivity` — rest length and toggles; setup, detection tuning,
  a live listener log and the About section.

## Install

Google Play listing coming soon. Until then, pick one:

### Recommended: Obtainium + Shizuku (installs and auto-updates)

1. Install and start [Shizuku](https://shizuku.rikka.app/).
2. Install [Obtainium](https://github.com/ImranR98/Obtainium), and in its settings set the installer to **Shizuku**.
3. In Obtainium tap **Add app** and paste `https://github.com/Goudurixx/wellrest`.
   Obtainium installs the latest release and updates WellRest whenever a new one is published.
4. Open WellRest → **Continue** → approve the request in Shizuku. WellRest grants itself
   notification access and the battery exemption. Done.

### Manual APK

Download the latest APK from [Releases](https://github.com/Goudurixx/wellrest/releases), then:

1. Open WellRest and allow **Notification access** when asked (one tap if Shizuku is running).
2. *Sideloaded APK only:* if the toggle is greyed out, go to App info → ⋮ → **Allow restricted settings** first.
3. Set battery usage to **Unrestricted** (Samsung: *Never sleeping apps*) so Android doesn't stop the listener.
4. Start a WHOOP Strength Trainer workout.

If Play Protect blocks the install, install through Shizuku instead:
`sh rish -c "cp /sdcard/Download/WellRest.apk /data/local/tmp/wr.apk && pm install -r /data/local/tmp/wr.apk"`

## Build

**Android:** JDK 17, Android SDK 36.

```bash
cd android
./gradlew assembleDebug        # android/app/build/outputs/apk/{github,play}/debug/
./gradlew lintGithubDebug lintPlayDebug
```

**iOS:** Xcode 26. See [`ios/README.md`](ios/README.md).

## Releasing

Each platform has its own tag prefix, so the two release streams stay separate.

**Android:** [`android-release.yml`](.github/workflows/android-release.yml) releases automatically:
bump `versionName` (and the default `versionCode`) in
[`android/app/build.gradle.kts`](android/app/build.gradle.kts), push to `main`, and the workflow builds
and publishes **android-vX.Y.Z**. Pushes that don't change the version, or whose version already has a
release, are skipped. A tag (`git tag android-v1.6.3 && git push origin android-v1.6.3`) or
**Actions → Android Release → Run workflow** (optionally with a commit) works too.

The workflow derives `versionCode` from the version (`1.6.2` → `10602`), builds the signed **AAB** and
**APK**, attaches them to a GitHub Release with notes, and, if Play credentials are configured,
uploads the AAB to the Play **internal testing** track. The AAB is the `play` build, without Shizuku; the APK is the
`github` build, with it. Until the signing secrets below exist, it
publishes a **pre-release with a debug-signed preview APK** instead (installable, not for Play).

**iOS:** `ios-v*` tags, pipeline to be added (see [handover §7](ios/HANDOVER.md#7-release-pipeline-to-add-at-milestone-7)).

| Repository secret | Value |
|---|---|
| `KEYSTORE_BASE64` | `base64 -w0 upload-keystore.jks` |
| `KEYSTORE_PASSWORD` | keystore password |
| `KEY_ALIAS` | key alias (e.g. `upload`) |
| `KEY_PASSWORD` | key password |
| `PLAY_SERVICE_ACCOUNT_JSON` | *optional* — Play Console service-account JSON |

Create the upload key once and keep a backup outside the repo:

```bash
keytool -genkeypair -v -keystore upload-keystore.jks -alias upload \
  -keyalg RSA -keysize 4096 -validity 10000
```

For local release builds, put the same values in `keystore.properties` (git-ignored) — see
[`android/app/build.gradle.kts`](android/app/build.gradle.kts). Store submission notes are in [`android/STORE.md`](android/STORE.md).

## Privacy

On Android, WellRest reads only the WHOOP app's workout notification, processes it on the device and
never transmits anything. Neither app collects data. Full policy: **[goudurixx.github.io/wellrest/privacy-policy.html](https://goudurixx.github.io/wellrest/privacy-policy.html)**

## Disclaimer

WellRest is an independent project. It is not affiliated with, endorsed or sponsored by WHOOP, Inc.
WHOOP is a trademark of WHOOP, Inc.

---

<div align="center">
Made by <a href="https://github.com/Goudurixx">Sylvain Rousseau</a> · <a href="mailto:sylvain.rousseau.apps@gmail.com">sylvain.rousseau.apps@gmail.com</a>
</div>
