# EcoDala

**Android Final Exam** · KBTU · Android Development, Fall 2026<br>
**Author** Zhanarys Akmurzayev

[GitHub Releases](https://github.com/zhakoX/EcoDala---SIS/releases) · [Architecture](#architecture) · [Skills matrix](#skills-matrix) · [Verification](#verification)<br>
**Demo video** · [Watch Demo](https://drive.google.com/file/d/1hAyyWVq0IKA8YpVdaThqhYXOAz-Ug-Qt/view?usp=sharing)

## Project overview

A resident of Almaty with a bag of recyclable waste needs to answer two questions. Where can I take this material, and how can I keep track of what I have recycled?

EcoDala combines a map of collection points with a personal recycling journal. Users can check which materials a point accepts, plan a route, and record a handoff. A virtual tree, challenges and achievements turn the journal into visible progress. A saved copy of the last successful point search keeps location information available when connectivity drops.

## Screenshots

Captured with `adb exec-out screencap -p` on an Android API 37 emulator. The zero values reflect an account with no recorded submissions. The quantity in the form is the app's initial value. No entry was submitted for these images.

| Home | Challenges | Virtual tree |
| :---: | :---: | :---: |
| ![Home with eco rating and monthly impact](screens/final/home.png) | ![Daily and weekly recycling challenges](screens/final/challenges.png) | ![Tree growth at level zero](screens/final/tree.png) |

| Submit Waste · dark theme | Photo confirmation · dark theme |
| :---: | :---: |
| <img src="screens/final/submit-dark.png" width="270" alt="Waste type, quantity, unit and optional comment"> | <img src="screens/final/camera-dark.png" width="270" alt="Camera entry screen with manual material selection"> |

## Features

- **Find a location.** Search and filter recycling points, inspect details and request a street route. The map also offers water stations, public toilets and eco reports.
- **Record a handoff.** Choose a material, quantity and unit. Add a comment or capture a local photo. Review submissions, update comments and delete entries from history.
- **Follow progress.** Check monthly impact, EcoPoints, streaks, challenges, achievements and tree growth. The leaderboard displays published student aliases and faculty results.
- **Manage an account.** Register with email, verify the address, sign in, reset a password and edit a profile.
- **Personalize the app.** Choose English, Russian or Kazakh, switch themes, set a preferred unit and manage notifications.

## Technology stack

| Area | Implementation |
| --- | --- |
| Android | Kotlin 2.0.20, Jetpack Compose, Material 3, Navigation Compose, AndroidX ViewModel |
| Architecture | MVVM, Koin, domain interfaces and use cases, coroutines, Flow and StateFlow |
| Local data | Room 2.6.1 with KSP 2.0.20-1.0.25, DataStore |
| Network and maps | Retrofit, OkHttp, Moshi, osmdroid, OpenStreetMap, Overpass, Google Play services location |
| Device and cloud | CameraX, Firebase Authentication, Cloud Firestore, Cloud Messaging and Analytics |
| Build | JDK 17, Gradle 8.13 wrapper, Android Gradle Plugin 8.13.2, compile/target SDK 35, minimum API 24 |

## Installation and Firebase setup

1. Clone the repository and open the directory containing [settings.gradle.kts](settings.gradle.kts) in Android Studio.

   ```shell
   git clone https://github.com/zhakoX/EcoDala---SIS.git
   cd EcoDala---SIS
   ```

2. Install Android SDK Platform 35 and select **JDK 17** as the Gradle JDK. For terminal builds, point `JAVA_HOME` to the same JDK. Let Android Studio create the local SDK path in `local.properties`.
3. Use an authorized Firebase project. For an independent installation, register an Android app with package `com.ecodala` and replace the tracked Android client configuration at `app/google-services.json` locally with the file from that project. Keep replacement configs, service-account credentials and signing passwords out of submissions.
4. Enable **Email/Password** in Authentication. Create the default Cloud Firestore database and publish [firestore.rules](firestore.rules) in the intended project's Rules tab. Verify the project selection before publishing. The rules in a checkout only describe the intended policy.
5. For leaderboard data, an administrator can populate `rankings/published` with `students` and `faculties` arrays following the [ranking reader](app/src/main/java/com/ecodala/core/data/repository/RankingsRepository.kt). An empty leaderboard is expected without published results.
6. Sync Gradle. Choose the **app** run configuration and a device or emulator with Google Play services. For a fresh account, register, open the verification email and sign in. No Google Maps API key is needed for the Overpass search.

### Debug build

Run from the repository root in PowerShell with one connected device. On macOS or Linux, use `./gradlew` in place of `.\gradlew.bat`.

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
.\gradlew.bat installDebug
```

The debug artifact is `app/build/outputs/apk/debug/app-debug.apk`. Release signing is separate. The [Releases page](https://github.com/zhakoX/EcoDala---SIS/releases) lists any builds published by the maintainer.

### Optional Firebase checks

For FCM, enable notifications in the app, grant the Android permission and use Firebase Console's test-message feature with the installation token obtained privately. Check foreground and background delivery. For Analytics, enable Analytics in the project, run `adb shell setprop debug.firebase.analytics.app com.ecodala`, open the app and inspect DebugView. Restore the setting with `adb shell setprop debug.firebase.analytics.app .none.`.

## Architecture

EcoDala has one Android application module. Feature packages hold screen state and presentation logic. Koin supplies repository implementations and use cases at runtime. Some ViewModels call a repository interface directly, including Submit Waste.

```mermaid
flowchart TD
    UI["Compose routes and screens"] -->|Actions| VM["ViewModel"]
    VM -->|StateFlow of UiState| UI
    VM --> UC["Domain use cases"]
    UC --> API["Domain repository interfaces"]
    VM --> API
    Cloud["Firebase repositories"] -. implements .-> API
    Points["Overpass recycling repository"] -. implements .-> API
    Local["Settings and notes repositories"] -. implements .-> API
    Cloud --> FB["Firebase Auth and Firestore"]
    Points --> HTTP["Retrofit and Overpass"]
    Points --> DAO["Room PointDao"]
    Local --> DS["DataStore"]
    Koin["Koin modules"] -. provides .-> VM
    Koin -. binds .-> API
```

### Package tree

Production Kotlin sources under [com.ecodala](app/src/main/java/com/ecodala). Each feature below has a presentation subpackage.

```text
com.ecodala
├── core
│   ├── analytics
│   ├── data
│   │   ├── dummy
│   │   ├── remote
│   │   └── repository
│   ├── domain
│   │   ├── model
│   │   ├── repository
│   │   └── usecase
│   ├── localization
│   ├── logging
│   ├── navigation
│   ├── notifications
│   ├── settings
│   ├── state
│   ├── ui
│   │   ├── adaptive
│   │   ├── components
│   │   └── theme
│   └── validation
├── di
└── feature
    ├── achievements
    │   └── presentation
    ├── auth
    │   └── presentation
    ├── challenges
    │   └── presentation
    ├── home
    │   └── presentation
    ├── leaderboard
    │   └── presentation
    ├── map
    │   └── presentation
    ├── profile
    │   └── presentation
    ├── scanner
    │   └── presentation
    ├── splash
    │   └── presentation
    ├── submit
    │   └── presentation
    └── tree
        └── presentation
```

### Submit Waste data flow

1. [SubmitWasteScreen](app/src/main/java/com/ecodala/feature/submit/presentation/SubmitWasteScreen.kt) collects UI state and forwards changes to the ViewModel. The user chooses the material manually, including after taking a photo.
2. [SubmitWasteViewModel](app/src/main/java/com/ecodala/feature/submit/presentation/SubmitWasteViewModel.kt) updates the estimated reward, guards against a second submission while saving and calls [SubmissionRepository.add](app/src/main/java/com/ecodala/core/domain/repository/SubmissionRepository.kt).
3. [FirestoreSubmissionRepository](app/src/main/java/com/ecodala/core/data/repository/SubmissionRepository.kt) writes the material type, quantity, unit, trimmed comment and server timestamp to `users/{uid}/submissions/{entryId}`. Neither the photo nor a client-supplied reward is part of this document.
4. On success, the ViewModel resets the draft. [Navigation](app/src/main/java/com/ecodala/core/navigation/EcoDalaNavGraph.kt) removes the form from the back stack and opens the tree. On failure, the draft remains available for retry.
5. Firestore snapshots feed history and the [challenge and tree use cases](app/src/main/java/com/ecodala/core/domain/usecase/ObserveProgress.kt). These derive progress from the recorded entries.

### Room offline caching

[MapSource](app/src/main/java/com/ecodala/core/data/repository/MapSource.kt) loads recycling, toilets and tagged drinking water from [© OpenStreetMap contributors](https://www.openstreetmap.org/copyright) via Overpass. Searches start in Almaty (43.12, 76.75 to 43.38, 77.10). Search here uses the visible area only on request. A way or relation centre is approximate. Water tags do not confirm safety. Straight-line distances use recent device fixes locally. OSRM street routes require confirmation and a network connection.

[PointCache.kt](app/src/main/java/com/ecodala/core/data/repository/PointCache.kt) adds a Room v2 cache keyed by layer and bounding box. The v1 table is retained, but lacks the original tags and cannot supply a verified snapshot. An empty success replaces only that query. Missing elements, server remarks and network failures use the matching saved response if available. Tiles are separate and may be missing offline.

**Reproduce offline behavior.** Open Map online, wait for recycling points, close the app, disable connectivity, relaunch and open Map. Check the saved-data indicator, restore connectivity and tap Retry. This test covers point records. Map tiles and route calculation have separate network requirements.

## Firebase security rules

The following summarizes the checked-in [Firestore rules](firestore.rules).

| Document | Client access |
| --- | --- |
| `rankings/published` | Authenticated clients may fetch this specific document. The rules grant no client writes or collection listing. |
| `users/{uid}` | The matching signed-in user may fetch the document. Creates and updates allow only a string `fcmToken` of at most 4,096 characters. |
| `users/{uid}/submissions/{entryId}` | The owner may read and delete entries. Creation requires the defined fields, a supported material, an integer quantity from 1 to 100,000, a unit of `kg`, `pcs` or `bag`, a comment up to 1,000 characters and a timestamp matching server request time. Updates may change only the comment and must still pass validation. |

No other client operations receive a grant from these rules. The [two-account acceptance test](app/src/androidTest/java/com/ecodala/FirebaseAcceptanceTest.kt) exercises ownership and live updates against a configured backend. Run it only in an authorized test project. It creates accounts and writes data.

## Permissions

Declared in [AndroidManifest.xml](app/src/main/AndroidManifest.xml).

| Permission | Purpose and fallback |
| --- | --- |
| `INTERNET` | Firebase, map tiles, Overpass and routing. Android grants this at installation. |
| `ACCESS_COARSE_LOCATION`, `ACCESS_FINE_LOCATION` | Locate the device and provide a route origin. Users can browse the map manually without location access. |
| `CAMERA` | CameraX photo capture. Denial shows an explanation and offers another request or app settings. A submission can be recorded without a photo. |
| `POST_NOTIFICATIONS` | Allows notification display on Android 13 and later. Recycling workflows remain available when denied. |

## Skills matrix

The IDs follow the KBTU Android Development final project rubric. Each row identifies code to inspect or a check to perform during the demo.

| ID | Priority | Requirement | Evidence or verification |
|---|---|---|---|
| AR-1 | Must | Presentation, domain, data and DI packages | [RecyclingHistoryScreen.kt](app/src/main/java/com/ecodala/feature/profile/presentation/RecyclingHistoryScreen.kt) [RecyclingPointsRepository.kt](app/src/main/java/com/ecodala/core/domain/repository/RecyclingPointsRepository.kt) [OverpassRecyclingPointsRepository.kt](app/src/main/java/com/ecodala/core/data/repository/OverpassRecyclingPointsRepository.kt) [AppModule.kt](app/src/main/java/com/ecodala/di/AppModule.kt) |
| AR-2 | Must | Pure Kotlin domain | Inspect imports in [domain](app/src/main/java/com/ecodala/core/domain). |
| AR-3 | Must | Domain repository interfaces and data implementations | [RecyclingPointsRepository.kt](app/src/main/java/com/ecodala/core/domain/repository/RecyclingPointsRepository.kt) [OverpassRecyclingPointsRepository.kt](app/src/main/java/com/ecodala/core/data/repository/OverpassRecyclingPointsRepository.kt) |
| AR-4 | Should | Business rules in use cases invoked by ViewModels | [PointsEconomyUseCases.kt](app/src/main/java/com/ecodala/core/domain/usecase/PointsEconomyUseCases.kt) [EngagementUseCases.kt](app/src/main/java/com/ecodala/core/domain/usecase/EngagementUseCases.kt) [HomeViewModel.kt](app/src/main/java/com/ecodala/feature/home/presentation/HomeViewModel.kt) |
| AR-5 | Must | One read-only UI state per screen | [RecyclingHistoryViewModel.kt](app/src/main/java/com/ecodala/feature/profile/presentation/RecyclingHistoryViewModel.kt) [MapViewModel.kt](app/src/main/java/com/ecodala/feature/map/presentation/MapViewModel.kt) |
| AR-6 | Must | State down and events up | [SubmitWasteScreen.kt](app/src/main/java/com/ecodala/feature/submit/presentation/SubmitWasteScreen.kt) [SubmitWasteViewModel.kt](app/src/main/java/com/ecodala/feature/submit/presentation/SubmitWasteViewModel.kt) |
| AR-7 | Must | Koin dependency injection | [EcoDalaApplication.kt](app/src/main/java/com/ecodala/EcoDalaApplication.kt) [AppModule.kt](app/src/main/java/com/ecodala/di/AppModule.kt) [FirebaseModule.kt](app/src/main/java/com/ecodala/di/FirebaseModule.kt) [NetworkModule.kt](app/src/main/java/com/ecodala/core/data/remote/NetworkModule.kt) |
| AR-8 | Should | DTO and Room mapping to domain models | [OverpassRecyclingPointsRepository.kt](app/src/main/java/com/ecodala/core/data/repository/OverpassRecyclingPointsRepository.kt) [PointCache.kt](app/src/main/java/com/ecodala/core/data/repository/PointCache.kt) |
| AR-9 | Must | Single Activity hosting navigation | [MainActivity.kt](app/src/main/java/com/ecodala/MainActivity.kt) [EcoDalaNavGraph.kt](app/src/main/java/com/ecodala/core/navigation/EcoDalaNavGraph.kt) |
| AR-10 | Should | Registered Android service | [EcoMessagingService.kt](app/src/main/java/com/ecodala/core/notifications/EcoMessagingService.kt) [Manifest](app/src/main/AndroidManifest.xml) |
| FN-1 | Must | Clean install and main flow | Install the release APK on a fresh emulator. Sign in, submit and open history. |
| FN-2 | Must | Create, read, update and delete submissions | [SubmitWasteViewModel.kt](app/src/main/java/com/ecodala/feature/submit/presentation/SubmitWasteViewModel.kt) [RecyclingHistoryViewModel.kt](app/src/main/java/com/ecodala/feature/profile/presentation/RecyclingHistoryViewModel.kt) [SubmissionRepository.kt](app/src/main/java/com/ecodala/core/data/repository/SubmissionRepository.kt) |
| FN-3 | Must | Four or more screens and a route argument | [EcoDalaNavGraph.kt](app/src/main/java/com/ecodala/core/navigation/EcoDalaNavGraph.kt) [RecyclingPointDetailsViewModel.kt](app/src/main/java/com/ecodala/feature/map/presentation/RecyclingPointDetailsViewModel.kt) |
| FN-4 | Must | Retrofit and JSON parsing | [OverpassApi.kt](app/src/main/java/com/ecodala/core/data/remote/OverpassApi.kt) [NetworkModule.kt](app/src/main/java/com/ecodala/core/data/remote/NetworkModule.kt) |
| FN-5 | Must | Loading, empty, error and retry on data screens | [RecyclingPointList.kt](app/src/main/java/com/ecodala/feature/map/presentation/RecyclingPointList.kt) [EcoStateViews.kt](app/src/main/java/com/ecodala/core/ui/components/EcoStateViews.kt) • Test empty search and offline retry before the first successful load. |
| FN-6 | Must | Room entity, DAO and database | [PointCache.kt](app/src/main/java/com/ecodala/core/data/repository/PointCache.kt) |
| FN-7 | Must | Persistent settings | [AppSettingsStore.kt](app/src/main/java/com/ecodala/core/settings/AppSettingsStore.kt) [SettingsScreen.kt](app/src/main/java/com/ecodala/feature/profile/presentation/SettingsScreen.kt) • Change theme and reopen. |
| FN-8 | Should | Room cache for REST results | [OverpassRecyclingPointsRepository.kt](app/src/main/java/com/ecodala/core/data/repository/OverpassRecyclingPointsRepository.kt) • Load points, go offline and restart. |
| FN-9 | Must | Rotation and lifecycle state | [SubmitWasteViewModel.kt](app/src/main/java/com/ecodala/feature/submit/presentation/SubmitWasteViewModel.kt) [RecyclingHistoryScreen.kt](app/src/main/java/com/ecodala/feature/profile/presentation/RecyclingHistoryScreen.kt) • Rotate a partially completed form. |
| FN-10 | Must | Scoped coroutines and appropriate I/O | [MapViewModel.kt](app/src/main/java/com/ecodala/feature/map/presentation/MapViewModel.kt) [SubmissionRepository.kt](app/src/main/java/com/ecodala/core/data/repository/SubmissionRepository.kt) |
| FN-11 | Must | Data Flow to StateFlow with error handling | [RecyclingHistoryViewModel.kt](app/src/main/java/com/ecodala/feature/profile/presentation/RecyclingHistoryViewModel.kt) • Inspect stateIn and catch. |
| FN-12 | Must | Runtime permission and device feature | [AiWasteScannerScreen.kt](app/src/main/java/com/ecodala/feature/scanner/presentation/AiWasteScannerScreen.kt) [EcoCameraCapturePanel.kt](app/src/main/java/com/ecodala/core/ui/components/EcoCameraCapturePanel.kt) • Deny, retry and allow. |
| FN-13 | Must | Sign up, sign in, sign out and session persistence | [FirebaseAuthRepository.kt](app/src/main/java/com/ecodala/core/data/repository/FirebaseAuthRepository.kt) [SplashViewModel.kt](app/src/main/java/com/ecodala/feature/splash/presentation/SplashViewModel.kt) |
| FN-14 | Must | Owner-only Firestore access under users/{uid} | [Rules](firestore.rules) • Test owner and unrelated UID in Rules Playground. |
| UI-1 | Must | Compose layouts and modifiers | [HomeScreen.kt](app/src/main/java/com/ecodala/feature/home/presentation/HomeScreen.kt) [SubmitWasteScreen.kt](app/src/main/java/com/ecodala/feature/submit/presentation/SubmitWasteScreen.kt) |
| UI-2 | Must | Keyed lazy lists, Scaffold and TopAppBar | [RecyclingPointList.kt](app/src/main/java/com/ecodala/feature/map/presentation/RecyclingPointList.kt) [EcoDalaNavGraph.kt](app/src/main/java/com/ecodala/core/navigation/EcoDalaNavGraph.kt) [RecyclingPointDetailsScreen.kt](app/src/main/java/com/ecodala/feature/map/presentation/RecyclingPointDetailsScreen.kt) |
| UI-3 | Must | Custom Material 3 colors and typography | [Theme.kt](app/src/main/java/com/ecodala/core/ui/theme/Theme.kt) [Color.kt](app/src/main/java/com/ecodala/core/ui/theme/Color.kt) |
| UI-4 | Should | Consistent spacing, components and app identity | [EcoAdaptive.kt](app/src/main/java/com/ecodala/core/ui/adaptive/EcoAdaptive.kt) [EcoDalaBottomBar.kt](app/src/main/java/com/ecodala/core/ui/components/EcoDalaBottomBar.kt) [Manifest](app/src/main/AndroidManifest.xml) |
| UI-5 | Should | Dark theme | [Theme.kt](app/src/main/java/com/ecodala/core/ui/theme/Theme.kt) [Dark form](screens/final/submit-dark.png) |
| UI-6 | Should | Portrait and landscape | [SubmitWasteScreen.kt](app/src/main/java/com/ecodala/feature/submit/presentation/SubmitWasteScreen.kt) • Rotate with keyboard open and check that Submit remains reachable. |
| UI-7 | Should | Accessibility | [EcoCameraCapturePanel.kt](app/src/main/java/com/ecodala/core/ui/components/EcoCameraCapturePanel.kt) • Check action labels, contrast and 48 dp targets. |
| UI-8 | Should | Validation, keyboards, feedback and empty states | [FormValidator.kt](app/src/main/java/com/ecodala/core/validation/FormValidator.kt) [RegisterScreen.kt](app/src/main/java/com/ecodala/feature/auth/presentation/RegisterScreen.kt) [EcoStateViews.kt](app/src/main/java/com/ecodala/core/ui/components/EcoStateViews.kt) |
| UI-9 | Nice | Meaningful animations | [VirtualTreeScreen.kt](app/src/main/java/com/ecodala/feature/tree/presentation/VirtualTreeScreen.kt) |
| UI-10 | Must | Hoisted state and local UI state | [RecyclingHistoryScreen.kt](app/src/main/java/com/ecodala/feature/profile/presentation/RecyclingHistoryScreen.kt) [RecyclingHistoryViewModel.kt](app/src/main/java/com/ecodala/feature/profile/presentation/RecyclingHistoryViewModel.kt) |
| CQ-1 | Must | Idiomatic Kotlin, data classes and sealed state | [EcoModels.kt](app/src/main/java/com/ecodala/core/domain/model/EcoModels.kt) [AsyncUiState.kt](app/src/main/java/com/ecodala/core/state/AsyncUiState.kt) |
| CQ-2 | Must | Null safety for external data | [OverpassRecyclingPointsRepository.kt](app/src/main/java/com/ecodala/core/data/repository/OverpassRecyclingPointsRepository.kt) [SubmissionRepository.kt](app/src/main/java/com/ecodala/core/data/repository/SubmissionRepository.kt) |
| CQ-3 | Should | Clear names and single responsibilities | [RecyclingHistoryViewModel.kt](app/src/main/java/com/ecodala/feature/profile/presentation/RecyclingHistoryViewModel.kt) [RecyclingPointsRepository.kt](app/src/main/java/com/ecodala/core/domain/repository/RecyclingPointsRepository.kt) |
| CQ-4 | Should | Lint, string resources and code hygiene | Run <code>./gradlew :app:lintDebug</code> and inspect [resources](app/src/main/res/values/strings.xml). |
| DD-1 | Must | Meaningful commit history | [Git history](https://github.com/zhakoX/EcoDala---SIS/commits/main/) |
| DD-2 | Must | Idea, features, setup and libraries | See the project overview and setup in this README. |
| DD-3 | Must | Architecture diagram and package tree | See the architecture section in this README. |
| DD-4 | Should | Four to six screenshots including dark mode | [Emulator screenshots](screens/final/) |
| DD-5 | Should | Two-minute video linked in README | Check that the demo link opens without requesting access. |
| DD-6 | Must | Debug APK in a GitHub Release | [Releases](https://github.com/zhakoX/EcoDala---SIS/releases) • Download and install on a clean emulator. |
| DD-7 | Should | Skills table mapping requirements to files | This matrix. |

## Verification

| Check | Observed result |
| --- | --- |
| JDK 17 debug build | `assembleDebug` passed. |
| JVM tests | `testDebugUnitTest` passed 21 tests with zero failures, errors or skips. |
| Android lint | `lintDebug` completed with 0 errors and 32 warnings about dependency versions, the Android Gradle Plugin and target SDK. |
| Emulator | API 37 cold launch reached Home. No fatal exception was observed in the app process during the launch check. |
| Offline recovery | The test run cached 46 real Overpass points. A cold start without connectivity displayed the saved-point indicator and Retry. The live count can change. |
| Interaction checks | Quantity survived rotation. System Back and bottom navigation requested draft confirmation. Camera denial, retry and one-time permission were exercised. Light and dark screens were inspected. |

The results above refer to the latest recorded app verification. The Firebase acceptance test is separate from the 21 JVM tests. The documentation pass did not rerun the cloud test, FCM delivery or Analytics DebugView.

## Limitations and future improvements

| Current limitation | Next improvement |
| --- | --- |
| Coverage uses a fixed Almaty query. Public map data can be incomplete or stale. | Display cache age and support explicit region selection. |
| Room stores a snapshot per layer and area. Offline routes and complete tile coverage are unavailable. | Evaluate downloadable regional maps and routing with suitable data licensing. |
| Photos stay local and material classification is manual. | Improve material guidance and test the capture flow across more devices. |
| Local JVM tests use a fake DAO for repository behavior. | Add instrumented Room rollback and migration tests, plus automated UI checks across languages and window sizes. |
| Rankings require administrator-published data. | Add a trusted server-side aggregation process with privacy review. |

## Supporting documents

[AI assistance](AI_USAGE.md) · [Architecture notes](ARCHITECTURE.md) · [Course evidence](COURSE_COMPLIANCE.md) · [Development history](REFACTOR_PROGRESS.md)
