# PeakFit

**A hiking companion for Android: offline maps, live GPS tracking, and step and calorie counting, built for the mountain where there is no signal.**

PeakFit was built by a team of three as a university course project. This repository continues to be maintained by [@Musaaan](https://github.com/Musaaan).

<!-- TODO: add 3 to 4 screenshots (map, adventure list, calories, profile) -->
<!-- ![Map screen](docs/screenshots/map.png) -->

## Features

- **Google sign-in** with Firebase Authentication
- **Offline maps** with elevation: bundled MBTiles map packs rendered with MapLibre, over an online OpenStreetMap base layer, with a GeoJSON trail overlay
- **GPS tracking** of your route on the mountain, using Google's fused location provider
- **Real-time altitude** display
- **Steps and calories burned**, counted by a foreground service so tracking continues while the screen is off
- **Adventure planning**: plan a hike, browse your list of adventures, and see the details of each one
- **Hiking equipment checklist**
- **Share card**: turn a finished hike into an image you can share
- **Profile** with editable details

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3, Navigation Compose, Coil |
| Architecture | MVVM (ViewModels with Compose state) |
| Maps | MapLibre Android SDK, MapCompose, MBTiles |
| Backend | Firebase Authentication (FirebaseUI), Cloud Firestore |
| Location and sensors | Google Play Services Location, activity recognition (step counter) |
| Build | Gradle (Kotlin DSL), version catalog |
| Targets | minSdk 24, targetSdk 36 |

## Project structure

```
app/src/main/java/com/musaan0129/peakfit/
├── data/          # models, repository, local MBTiles handler, step counter service
├── navigation/    # NavHost and routes
└── ui/
    ├── components/  # shared composables
    ├── features/    # auth, map, gohike, listadventure, calories, altitude, equipment, profile, share
    └── theme/
```

## Getting started

### Requirements

- Android Studio (latest stable)
- An Android device or emulator (API 24 or higher). A real device is recommended, because GPS and the step counter work best there.
- A Firebase project. The `google-services.json` file is **not** included in this repository, so you need your own.

### Setup

1. Clone the repository and open it in Android Studio (open the folder that contains `settings.gradle.kts`).

   ```bash
   git clone https://github.com/Musaaan/peakfit.git
   ```

2. In the [Firebase console](https://console.firebase.google.com), create a project and add an Android app with the package name `com.musaan0129.peakfit`.
3. Enable **Authentication → Google** and create a **Cloud Firestore** database.
4. Add your debug **SHA-1** fingerprint to the Firebase app (needed for Google sign-in):

   ```bash
   ./gradlew signingReport
   ```

5. Download `google-services.json` and place it in the `app/` folder.
6. Sync Gradle and run the app.

> **Note:** the repository is about 95 MB because the offline map packs (`app/src/main/assets/*.mbtiles`) are committed with it.

### Run the tests

```bash
./gradlew test                    # unit tests
./gradlew connectedAndroidTest    # instrumented UI tests (needs a device or emulator)
```

## Team

| Name | GitHub |
|---|---|
| Muhammad Ihsan | [@Musaaan](https://github.com/Musaaan) |
| Arya Meidi Abiyasa | [@aryaabiyasa](https://github.com/aryaabiyasa) |
| Adam Maulana Chaniago | [@Adammossst](https://github.com/Adammossst) |

### My contribution

<!-- Edit this so it matches what you actually did. -->
I worked mainly on the offline map screen, the adventure planning and listing screens, app navigation, and the profile screens.
