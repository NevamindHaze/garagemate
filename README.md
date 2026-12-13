<div align="center">

# GarageMate

**Log your kilometres. Know when your Royal Enfield Meteor 350 was last serviced, and when the next one is due.**

A small, native Android app in the spirit of [AttendSmartly](https://github.com/NevamindHaze/AttendSmartly) — soft pastel tiles by day, deep jewel tones by night, one screen that tells you what matters at a glance. Everything stays on your phone.

[![Build Android APK](https://github.com/NevamindHaze/garagemate/actions/workflows/android-build.yml/badge.svg)](https://github.com/NevamindHaze/garagemate/actions/workflows/android-build.yml)

</div>

## What it does

- **At a glance.** Your current odometer, your last service, and the next service due — **by kilometres and by date** — with a plain verdict such as *"Next service in 1,240 km or 94 days"* or *"Overdue by 1,000 km"*.
- **Log km in seconds.** Update the odometer whenever you like; the app keeps the history.
- **Record each service.** Odometer, date and an optional note.
- **Royal Enfield Meteor 350 schedule, built in.** First service at 500 km / 45 days, then every 5,000 km / 6 months — the dealer-visit schedule. All four numbers are **editable** in Settings so you can match your own owner's manual exactly.
- **Survives an odometer reset.** If your cluster was replaced or reset (e.g. after an accident), set the lifetime km ridden before the reset in **Settings → Odometer reset**. You keep entering the plain dash reading; the app adds the baseline so services keep counting on true lifetime km.
- **History.** Every reading and service in one list, newest first, each deletable.
- **Private.** No account, no servers, no analytics. Data is a single JSON file in the app's own storage.

> [!NOTE]
> The defaults follow Royal Enfield's periodic **service-visit** schedule for the Meteor 350 (J-series). The manual's **engine-oil** drain interval is different (first at 500 km, then longer). Third-party sources don't always agree, so treat the built-in numbers as a sensible default and adjust them to your manual in **Settings → Service schedule**.

## Install

GarageMate is not on the Play Store — you sideload the APK.

1. Open the [**latest release**](https://github.com/NevamindHaze/garagemate/releases/tag/apk-latest) and download `GarageMate.apk`.
2. Copy it to your phone and open it. Allow "install unknown apps" if prompted.
3. Install and open.

Every push to `main` rebuilds the APK and updates that release automatically. You can also grab the APK from any [Actions run](https://github.com/NevamindHaze/garagemate/actions) under **Artifacts**.

**Auto-updates with [Obtainium](https://github.com/ImranR98/Obtainium):** add this repo's URL (`https://github.com/NevamindHaze/garagemate`) as an app. Obtainium tracks the rolling `apk-latest` release, so each push updates you automatically.

> The APK is signed with a stable self-signed key that every build reuses, so updates install over each other. It is not a Play Store release key.

## Tech stack

| Area | Choice |
| --- | --- |
| UI | Jetpack Compose + Material 3 |
| Language | Kotlin |
| Storage | kotlinx.serialization JSON, on device only |
| State | ViewModel + StateFlow |
| Min / target SDK | 26 / 34 |
| CI | GitHub Actions (Ubuntu runner) builds and tests the APK |

No local Android toolchain is needed to ship it — GitHub builds it.

## Project structure

```
app/src/main/java/com/nevamind/meteorcare/
  MainActivity.kt           Entry point
  MainViewModel.kt          State + actions, persists on every change
  data/Models.kt            AppData, readings, services, schedule
  data/Repository.kt        JSON load/save
  logic/ServiceSchedule.kt  Next-service maths and verdict (unit-tested)
  ui/HomeScreen.kt          At-a-glance tiles
  ui/HistoryScreen.kt       Readings + services list
  ui/SettingsScreen.kt      Purchase date + editable schedule
  ui/theme/Theme.kt         Pastel-light / jewel-dark palette
app/src/test/...            ServiceSchedule unit tests
.github/workflows/          Build, test and publish the APK
```

## Build from source (optional)

You only need this if you want to build locally instead of via CI.

```bash
git clone https://github.com/NevamindHaze/garagemate.git
cd garagemate
gradle assembleDebug   # needs JDK 17 and the Android SDK (compileSdk 34)
```

The APK lands at `app/build/outputs/apk/debug/app-debug.apk`.

## License

GNU General Public License v3.0, matching the AttendSmartly project.
