# EcoDala

EcoDala is an Android recycling app for Almaty. The original Compose interface includes a recycling map, point details, waste submission, progress, a virtual tree, challenges, a leaderboard, profile and settings. The map uses osmdroid. Device location uses Google Play services. Camera capture uses CameraX. The interface includes English, Russian and Kazakh resources and a dark theme.

## Installation and configuration

1. Open the project root in Android Studio. Select an installed JDK 17 for Gradle and install Android SDK 35. Keep the IDE's own runtime configuration.
2. Register the Android package `com.ecodala` in the new Firebase project. Download its Android client configuration into `app/google-services.json`. Never include a service-account key.
3. Enable Email/Password under Authentication → Sign-in method. Enable Analytics in project settings. Rebuild after adding the file. The configured Android client is required for screens using Firestore.
4. Select the app run configuration and an emulator with Google Play services. The minimum Android API level is 24.

## Data and permissions

The public Overpass endpoint supplies recycling locations from OpenStreetMap within a fixed Almaty bounding box. Requests use HTTPS and run through Retrofit and Moshi. No account or Maps SDK key is required for that query. The camera records a local image. The user selects the material. The app stores the category, quantity, unit, optional comment and server timestamp in the signed-in user's Firestore submission history. Photos remain local. Challenges and earned rewards derive from the user's recycling entries. Facility reports are private device notes. Contact information can be shared only through a recipient the user selects. The progress log and course matrix track verification separately.

The map and scanner use location and camera permissions. Internet access supports map tiles, recycling data and Firebase. Use Settings to select the app language, units and theme.

## Firebase

Select the default Firestore database in project `ecodala-70d79`. In Firestore Database → Rules, publish the complete [rules file](firestore.rules). A signed-in user can read or change their own submissions under `users/{uid}/submissions`. Editing a submission changes its comment. `users/{uid}.fcmToken` is private. The app reads a single administrator-managed document, `rankings/published`, for the leaderboard. It is optional. Its `students` array contains maps with `alias` and integer `points`. Its `faculties` array contains `name`, `shortName`, `points`, `members`, optional `topContributor` (public alias) and `weeklyGrowthPercent`. Use only verified figures and approved public aliases. Leave it absent until such data exists.

For FCM delivery, sign in on a test device, enable notifications in Settings and allow Android permission. In the Firebase console choose Messaging → Create campaign → Firebase Notification messages → Send test message. Obtain the current installation token privately from the same user's document. Test while EcoDala is visible and again after pressing Home. For Analytics, run `adb shell setprop debug.firebase.analytics.app com.ecodala`, open the application, then inspect Analytics → DebugView. Disable debug mode afterward with `adb shell setprop debug.firebase.analytics.app .none.`. Keep credentials and identifiers out of screenshots and logs.

## Build and test

```powershell
.\gradlew.bat clean assembleDebug testDebugUnitTest lintDebug
```

Install with Android Studio or run `installDebug`. On a fresh installation test login, reset, public map search, point detail and back navigation. Test offline retry, rotate during a request, deny permissions and test again after granting them. Compare each supported theme and language with the original app.

## Repository

- `app/src/main/java/com/ecodala/core` contains data access, models, navigation, settings, localization and shared UI.
- `feature` contains screens, routes and ViewModels. `di` and `EcoDalaApplication.kt` assemble the dependency graph.
- `design/` holds the existing sketches and historical architecture notes. `screens/` holds archived light and dark screenshots.
- [Architecture](ARCHITECTURE.md), [course evidence](COURSE_COMPLIANCE.md), [AI disclosure](AI_USAGE.md), [defense guide](PROJECT_GUIDE_A2.md) and [verification log](REFACTOR_PROGRESS.md).

The route service is FOSSGIS OSRM. The app asks before sharing an approximate starting point. It supports foot, bike and car. Taxi uses the car route without a fare. Bus, motorcycle and scooter have no verified profile in the app. An OSRM duration is an estimate. The public Overpass query still uses a fixed Almaty area.

The preferred unit is the default for new submissions. History shows each entry in the stored unit.
