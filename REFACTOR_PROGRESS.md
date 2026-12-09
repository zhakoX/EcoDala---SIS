# EcoDala refactoring progress

## Resume checkpoint

The baseline APK built and the Home screen was captured on API 37 before the interrupted migration. On resumption the working tree contained 93 tracked file changes relative to HEAD and untracked summer app sources. The resumed worktree included staged deletions; the index was left untouched. Five Compose screens had already switched to Koin, but the catalog, dependencies, modules and Application were missing. The resumed baseline failed at compileDebugKotlin with unresolved Koin references. Course materials were inspected in the prior session. SIS1 and SIS2 briefs are unavailable. Do not stage task/. No backend or old Firebase project should be used for the final implementation.

## Koin checkpoint

Koin 4.0.0 BOM; 17 ViewModel registrations, constructor injection, Application startup, lifecycle-aware collection, and version catalog. Removed unused Google Maps SDK; osmdroid and location remain. Fixed the leaderboard Preview. Verified assembleDebug and testDebugUnitTest on Temurin 17 (BUILD SUCCESSFUL, 1m 11s). Overpass public query returned 46 recycling features in Almaty from ovp.dresel.systems. No user location was sent. Next: verify the public map path on-device, replace legacy private data paths, configure the new Firebase project, run lint and full UI checks.

## Firebase and camera checkpoint

Verified the local Android config matches ecodala-70d79 / com.ecodala. The owner confirmed Standard Edition, (default), production mode. The resumed baseline built with all 47 tasks up to date. Added private submissions, live history, note editing and deletion, rule validation and manual category selection after capture. The next debug build and JVM tests succeeded in 54 seconds. Rules publication is user-controlled. No cloud acceptance-test result has been claimed. The working tree already had staged deletions at resume; do not unstage them.

## Map and Firebase acceptance checkpoint

Fixed the missing IconButton import after extracting MapFilters. assembleDebug, assembleDebugAndroidTest and testDebugUnitTest passed in 3 minutes on Temurin 17 (77 tasks). Owner confirmed rules publication and three passing Playground checks. The previous local emulator run verified owner CRUD, denied a different UID read/delete, denied anonymous reads and rejected immutable field edits. The opt-in Android acceptance test isolates Firebase sessions and checks live updates on a second client. Live execution is pending.

## Cloud verification and public rankings

The owner published the private rules and reported three passing Playground cases. On the API 37 AVD the first Android test process timed out during system startup (BIND APPLICATION ANR). After a normal MainActivity launch succeeded, the opt-in test passed in 34.202 s against ecodala-70d79. Two newly created accounts and one document were the only cloud test data. The owner signed out and signed in, created and read the server document, and edited it. A separately authenticated client received the edit through SubmissionRepository.observe(). Firestore denied read, edit and delete to the other UID. The test confirmed server deletion and awaited deletion of both temporary accounts. Mail delivery, notification delivery and the Analytics dashboard were outside this test. No passwords, tokens or personal addresses are recorded in this repository.

Removed fictional support contacts. Android shares a draft with a recipient chosen by the user. The leaderboard reads only rankings/published and handles loading, empty, error and retry. The administrator publishes aliases and aggregates voluntarily supplied for display. The client cannot write rankings. The owner must publish the updated rules for the new document path. A separate backend is not required. The private inbox now contains real app-handled FCM deliveries. The support/rankings build passed assembleDebug, assembleDebugAndroidTest, lintDebug and testDebugUnitTest (3m 12s, 86 tasks).

## Cleanup checkpoint

Removed 12 unused Kotlin files after the remaining references were removed from the network module, Application, auth repository and map imports. Deleted legacy API and DTOs, obsolete cache and session storage, demo repositories and unused scanner contracts. DummyEcoData remains for previews and JVM fixtures. The email screen now describes the real link in all three languages. The camera route returns its saved local photo and manually selected category. Challenge progress uses actual submissions and facility notes are stored privately on-device. Final verification is recorded below as checks complete.

### Removed files

- `app/src/main/java/com/ecodala/core/data/local/EcoLocalCache.kt`
- `app/src/main/java/com/ecodala/core/data/remote/EcoDalaApi.kt`
- `app/src/main/java/com/ecodala/core/data/remote/dto/DtoMappers.kt`
- `app/src/main/java/com/ecodala/core/data/remote/dto/EcoDalaDtos.kt`
- `app/src/main/java/com/ecodala/core/data/repository/ApiAuthRepository.kt`
- `app/src/main/java/com/ecodala/core/data/repository/ApiEcoRepository.kt`
- `app/src/main/java/com/ecodala/core/data/repository/DemoAuthRepository.kt`
- `app/src/main/java/com/ecodala/core/data/repository/DemoPointsEconomyRepository.kt`
- `app/src/main/java/com/ecodala/core/data/repository/FakeWasteScannerRepository.kt`
- `app/src/main/java/com/ecodala/core/domain/repository/WasteScannerRepository.kt`
- `app/src/main/java/com/ecodala/core/domain/usecase/ScanWastePhotoUseCase.kt`
- `app/src/main/java/com/ecodala/core/session/SessionManager.kt`

## Tooling and dependencies

The checked-in HEAD is the earlier course implementation. The starting summer copy already reported Gradle 8.13, AGP 8.13.2, Kotlin 2.0.20 and Temurin 17. The verified build uses that same toolchain.

| Component | Earlier HEAD | Current |
|---|---|---|
| Android Gradle Plugin | 9.4.0 | 8.13.2 |
| Compose compiler plugin | 2.4.10 | 2.0.20 |
| Compile and target SDK | 37 | 35 |
| Koin BOM | 4.2.2 | 4.0.0 |
| Firebase BOM | 35.2.0 | 33.7.0 |
| Google Services plugin | 4.6.0 | 4.4.2 |
| Compose BOM | 2026.09.00 | 2024.10.00 |
| Lifecycle | 2.11.1 | 2.8.6 |
| Navigation Compose | 2.10.2 | 2.8.3 |
| DataStore | 1.3.0 | 1.1.1 |
| Coroutines | 1.11.0 | 1.9.0 |
| Retrofit and JSON | 3.0.0 with Gson | 2.11.0 with Moshi 1.15.1 |
| osmdroid | 6.1.20 | 6.1.20 |

Google Maps SDK was removed during the Koin stage. Map tiles still use osmdroid and location uses Play Services 21.3.0. CameraX 1.4.0 is the device capture dependency. Exact versions live in the version catalog.

Clean build, lint, JVM tests and the Android test APK passed on JDK 17 (3m 12s, 87 tasks). Lint reported zero errors and 86 warnings on that run. MainActivity launched successfully on API 37. A temporary System UI ANR was dismissed, after which the Home language switch showed Kazakh, Russian and English. The map rendered a live list and opened the KatAlmaty details. The camera captured a frame. Manual QA found that the original navigation result did not update the submitting ViewModel. The route was corrected to consume the result from the same navigation entry that stores it.

## Final verification on this workspace

After correcting photo navigation and making the locale explicit in seven map number formatters, assembleDebug, lintDebug, testDebugUnitTest and installDebug passed in 1m 13s (58 tasks). Unit reports show 17 tests and zero failures. Lint shows zero errors and 79 warnings, principally library update recommendations, unused resources, Kotlin extension suggestions and Compose parameter style. The installed build starts on API 37. CameraX captured a photo, the user selected Paper, and Save returned both the photo and category to the form. Both survived rotating to landscape and back. The form was not submitted during manual camera QA. The live Firebase acceptance test was a separate verified run. End-to-end FCM delivery, Analytics DebugView, the rapid double-tap stress check and a full screenshot comparison remain open.

The Git index still contains eight pre-existing staged deletions. Source and documentation replacements exist in the working tree. git diff --check HEAD passed. git ls-files -- task returned no tracked paths. Keep course assets out of Git.

Further API 37 checks passed. Denying the camera permission left the scanner open with feedback. Granting permission on the next request made capture work. Airplane mode produced a map connection error and Retry. After restoring connectivity and tapping Retry, the live list loaded again. A query without matches showed the list empty state. The original device rotation and network modes were restored.

## Follow-up audit

Removed the unused Google demo and multipart request factory. Removed the scanner result model and unused fake report, result and ledger fixtures. Preview and JVM sample data remain. Removed the unused Settings XML duplicates after checking resource lookup paths. Android now uses the app-name resource. The preferred unit applies to new submissions and a manual change stays with that form. The inactive AI and public profile switches were removed.

MapScreen was reduced from 2512 to about 1160 lines. MapCards handles detail cards and OpenStreetMapLayer handles rendering. StreetRouteRepository uses Retrofit and separates the OSRM foot, bike and car profiles. A confirmation is required before sharing an approximate origin. Unsupported travel modes show their availability without substitute figures. The service returned Ok for all three profiles between the two public Almaty test points. Distances were 1560.1 m for foot, 1608.1 m for bike and 1332.5 m for car. Two JVM tests check endpoint selection, origin rounding, decoding order and unavailable routes.

The theme contains the screen color and font-size values. The list has four state previews and an additional dark content preview. Retrofit and the Moshi converter moved to one catalog version. The later manifest revision keeps older-platform backup disabled. There is no SDK 36 platform installed on this workstation. AGP 8.13.2, Kotlin 2.0.20, Gradle 8.13 and JDK 17 remain the validated build stack.

Firebase account creation now survives a recoverable profile or verification email failure. The verification screen can resend the link with the current authenticated account. Token cleanup waits for token deletion with a timeout, and account generation guards discard stale registrations. The verified live Firestore CRUD was not repeated.

### Follow-up verification

Final Temurin 17 run completed assembleDebug, lintDebug, testDebugUnitTest and installDebug in 3m 24s. The 19 JVM tests passed. Android API 37 installed the APK. Lint reported 0 errors and 30 warnings (1 OldTargetApi, 2 AndroidGradlePluginVersion, 17 GradleDependency and 10 NewerVersionAvailable). The two Compose autoboxing hints were corrected. Retrofit 3.0 was tried separately and interrupted during D8. The final configuration uses Retrofit and converter-moshi 2.11.0 from one catalog version. No lint checks were disabled.

The emulator showed pcs in a new waste form after setting it as the preferred unit, then the test setting was restored. The map retained KatAlmaty through rotation. Settings were checked in light and dark themes and English, Russian and Kazakh. The local Firebase Analytics log recorded splash, home, profile and settings screen views. Console DebugView, live FCM delivery, verification email delivery, a complete screen comparison and a full accessibility pass remain unverified. The published rankings rule deployment is operator-controlled.
