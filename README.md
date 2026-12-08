# fr-auto-mbux-2026

FR AUTO MBUX 2026 – Premium Android Automotive Launcher

A lightweight, native Android home-screen launcher for 7-inch landscape car head units
running Android 11 or newer. Black luxury interface with champagne-gold and silver accents,
large touch targets, and a day/night theme system.

> The look is inspired by premium in-car dashboards. This is an independent project: it uses
> no third-party brand assets, logos or fonts. "MBUX" is a trademark of Mercedes-Benz AG.

## Scope and safety

This is a **regular Android app** (a HOME launcher). It installs and uninstalls like any APK.
It does **not** modify firmware, the MCU, the bootloader or any system partition, needs no
root, and requests no runtime permissions. Uninstall it, or pick another launcher, to go back.

## Features (v0.1.0)

| Area | What it does |
|---|---|
| Home dashboard | Brand bar, clock + date floating on the wallpaper, glass navigation and media panels, 7-button glass dock |
| Wallpaper | Built-in FR AUTO artwork, your own image (Settings → Choose image, no storage permission), or none. A dark fade (stronger at night) keeps everything readable; large photos are downscaled to save memory |
| Apple CarPlay / Android Auto | Two home-screen buttons that open the head unit's phone-link app (ZLink, AutoKit/Carlinkit, TLink, EasyConnection, …). CarPlay and Android Auto are licensed only to car/head-unit makers, so the launcher opens that app rather than providing them itself; no Apple or Google logos are used |
| Radio | Dock button opens the head unit's FM/AM radio app: tries common head-unit radio packages, then any app named like "Radio"/"FM"/"Tuner" |
| App launcher | Grid of all launchable apps with modern icons (every icon in one squircle shape: adaptive icons full-bleed, legacy icons on a graphite tile, soft highlight); pill search bar with modern magnifier icon and clear button; long-press opens app info |
| Clock & date | `TextClock` views (follow the system 12/24h setting), time-of-day greeting |
| Settings shortcuts | Wi-Fi, Bluetooth, Display, Sound, Date & time, Apps, Default launcher, All settings |
| Navigation shortcuts | Open Maps, and nearby Fuel / Parking / Food / EV charging / Hotels via `geo:` intents (works with any installed maps app) |
| Music (placeholder) | Previous / Play-Pause / Next send standard media keys to the active player; "Open music player" button. Now-playing metadata is a later milestone |
| Day/night themes | Auto (by time, 19:00–07:00 night), System, Day, Night; dock toggle and Settings selector |

## Screenshots

Rendered at 1024×600 (160dpi, landscape) from the real layouts and themes using Paparazzi
(Android's layoutlib, the Android Studio preview renderer), not a device or emulator.
Sample apps in the launcher grid are placeholders.

| Day | Night |
|---|---|
| ![Home, day](docs/screenshots/homeDay.png) | ![Home, night](docs/screenshots/homeNight.png) |
| ![Home with photo wallpaper, day](docs/screenshots/homePhotoWallpaperDay.png) | ![Home with photo wallpaper, night](docs/screenshots/homePhotoWallpaperNight.png) |
| ![App launcher, day](docs/screenshots/appLauncherDay.png) | ![App launcher, night](docs/screenshots/appLauncherNight.png) |
| ![Settings, day](docs/screenshots/settingsDay.png) | ![Settings, night](docs/screenshots/settingsNight.png) |

Regenerate with `ANDROID_HOME=<sdk> ./gradlew :app:recordPaparazziDebug`
(full-size copies land in `app/build/screenshots-1024x600/`); check for visual
regressions with `./gradlew :app:verifyPaparazziDebug`.

## Project layout

```
app/src/main/
├── AndroidManifest.xml            HOME launcher, landscape, Android 11 <queries>
├── java/com/frauto/launcher/
│   ├── LauncherApplication.kt     applies saved theme at startup
│   ├── home/HomeActivity.kt       dashboard + dock
│   ├── apps/                      AppDrawerActivity, AppRepository, AppGridAdapter, AppEntry, IconStyler
│   ├── settings/                  SettingsShortcutsActivity (system shortcuts + theme picker)
│   ├── navigation/                NavigationActivity, NavigationShortcuts (geo: intents)
│   ├── music/                     MusicActivity, MediaControls (media keys)
│   ├── projection/                PhoneProjection (CarPlay / Android Auto buttons)
│   ├── radio/                     RadioLauncher (finds the head unit's radio app)
│   ├── wallpaper/                 WallpaperStore, WallpaperLoader (custom image decoding)
│   ├── theme/                     ThemeMode, ThemeManager, DayNightSchedule
│   └── util/                      launchSafely(), AppFinder, shared screen header
└── res/
    ├── values/colors.xml          DAY palette   (graphite, bright gold/silver)
    ├── values-night/colors.xml    NIGHT palette (pure black, dimmed gold/silver)
    ├── values/dimens.xml          sizes for ~1024x600dp, 72dp minimum touch targets
    ├── values/themes.xml, styles.xml
    ├── layout/                    one XML layout per screen + shared includes
    └── drawable/                  panels, buttons, vector icons, adaptive launcher icon
```

### Day/night architecture

Every view uses semantic colour names (`fr_background`, `fr_surface`, `fr_gold`, `fr_silver`, …).
Each name is defined twice: in `values/colors.xml` (day) and `values-night/colors.xml` (night).
`ThemeManager` stores the chosen `ThemeMode` and maps it to AppCompat's DayNight mode, which
recreates the visible screens when the palette changes. `DayNightSchedule` holds the pure,
unit-tested time logic. The home screen re-checks the schedule every minute.

## Tech stack

- Kotlin 1.9.24, Android Gradle Plugin 8.5.2, Gradle 8.7 (wrapper included)
- `minSdk 30` (Android 11), `targetSdk`/`compileSdk 34`, Java 17 bytecode
- AndroidX only: `core-ktx`, `appcompat`, `recyclerview`; XML layouts with View Binding
- No Compose, no Material Components, no third-party libraries

## Building

Open the folder in Android Studio (Hedgehog or newer), or from a terminal with JDK 17+ and
the Android SDK (platform 34) installed:

```bash
./gradlew assembleDebug testDebugUnitTest
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Installing on a head unit

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Then press Home and choose **FR AUTO**, or set it under
*Settings → Apps → Default apps → Home app* (the app's Settings screen has a shortcut).

## Roadmap

- Now-playing title/artist/artwork via a media-session listener
- Favourite apps on the home screen
- Configurable day/night hours
- Release signing configuration
