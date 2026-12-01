# EcoDala: a guide for my demo

## Start the app

Open the app. The home page shows points and progress. Use the bottom bar to open the map, the waste form, the leaderboard, or the profile.

## Find the code

Main code is in `app/src/main/java/com/ecodala`. Tests are in `app/src/test/java/com/ecodala`.

| File or folder | What it does |
| --- | --- |
| `app/build.gradle.kts` | Lists the libraries the app uses. |
| `gradle/libs.versions.toml` | Lists library versions and the short names used in Gradle. |
| `AndroidManifest.xml` | Tells Android how to start EcoDala. It also lists the internet and camera permissions. |
| `EcoDalaApplication.kt` | Starts Koin when the app starts. |
| `MainActivity.kt` | Reads saved data and opens the Compose app. |
| `core/navigation/EcoDalaNavGraph.kt` | Connects the screens. |
| `core/navigation/EcoDalaRoute.kt` | Has the names of the screens. |
| `core/ui` and `core/localization` | Have shared UI parts, colors, and text. |

## Screens

A `Screen` shows the UI. A `ViewModel` holds the screen state. When state changes, Compose updates the screen. A `Route` connects the screen to its ViewModel.

| Folder | What to show |
| --- | --- |
| `presentation/home` | Points and a quick view of progress. |
| `presentation/map` | Search, filters, saved points, and point details. |
| `presentation/submit` and `presentation/waste_photo` | The waste form and its camera preview. |
| `presentation/profile` | Local profile, history, settings, and demo support. |
| `presentation/auth` | Sign Up. Firebase Authentication creates an account and returns a result. |
| `presentation/leaderboard`, `achievements`, `challenges`, and `tree` | Rank, rewards, tasks, and tree progress. |
| `presentation/splash` | The first screen. It opens Home. |

## Where the data comes from

- `OverpassApi.kt` describes the request for recycling points in Almaty.
- `RecyclingPointsRepository.kt` says what the map can ask for.
- `OverpassRecyclingPointsRepository.kt` reads the server reply and makes map points. If the request fails, the map can show saved points and a Retry button.
- `AlmatyOfflineSnapshot.kt` has a small list of real points for use without a server reply.
- `LocalEcoRepository.kt` handles waste records, points, and favourites.
- `EcoLocalCache.kt`, `LocalProfileStore.kt`, and `AppSettingsStore.kt` save local data with DataStore.
- `domain/model` has the data types. `domain/usecase` has the rules for points and progress. `DummyEcoData.kt` has demo data.

The camera photo is only a preview in the waste form. Firebase creates an account. Waste records and the demo profile stay on this device.

## Explain SIS6

Open Map. Then open these files in Android Studio.

1. `EcoDalaApplication.kt`. “This starts Koin and loads my two modules.”
2. `di/NetworkModule.kt`. “This gives the app one OkHttp client, one Retrofit object, and one API.”
3. `di/AppModule.kt`. “Koin gives the map a repository. The repository gets the API.”
4. `MapViewModel.kt`. “The constructor gets the repository. The ViewModel asks it for points.”
5. `MapScreen.kt`. “The screen gets its ViewModel with `koinViewModel()`.”

`get()` asks Koin for an object. `single` means Koin gives back the same object. `factory` makes a new object when asked.

## Show the two bonus tasks

1. Open a point from the map. `RecyclingPointDetailsScreen.kt` passes its ID with `parametersOf(pointId)`. The details ViewModel uses that ID to find the point.
2. Open `KoinGraphTest.kt`. The test calls `verify()` to check the rules in both modules.

## Run the checks

On Windows, run `gradlew.bat :app:assembleDebug :app:testDebugUnitTest`. In Android Studio, use Run to open the app. Check Map, point details, the waste form, and Profile → Sign Up.
