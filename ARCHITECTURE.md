# Architecture

The app has one Android application module. Navigation Compose owns the back stack. A route obtains its ViewModel from Koin and collects state with the Android lifecycle. Screens render the state and pass actions back to their route.

## Follow a map request

1. The map route opens its MapViewModel. The ViewModel enters the loading state.
2. RecyclingPointsRepository defines the operation without a Retrofit dependency.
3. OverpassRecyclingPointsRepository calls OverpassApi, maps tagged nodes and areas to RecyclingPoint, and remembers the last successful list for detail lookup.
4. The ViewModel publishes the result. Search and material filters run on the loaded points. Retry makes a new request.
5. Opening a point passes its OSM identifier through Navigation. RecyclingPointDetailsViewModel reads that identifier from SavedStateHandle. It loads the matching item and exposes a retry if loading fails.

## Accounts and services

FirebaseAuthRepository owns email/password login, registration, profile updates, password reset and sign-out. The SDK owns session persistence. Splash consults the Firebase account. EcoAnalytics records screen route names and account events without sending email or passwords.

EcoDalaApplication starts Koin once per process and initializes app-scoped settings. The network module owns the public HTTP client, JSON parser and Retrofit. The app module registers repositories and screen ViewModels. The Firebase module constructs Firebase dependencies when the new Android client configuration is present.

SubmissionRepository follows the Firebase UID, cancels the previous user's listener on account changes and maps snapshots to WasteSubmission. History handles loading, empty, content and error. Creation uses a server timestamp. Editing changes only the comment. Published rankings use an independent read-only document. NotificationInbox keeps received messages in private device storage, partitioned by account. The course matrix distinguishes compiled features from cloud and device checks.

## Local device data

FacilityNotesRepository stores notes in DataStore by Firebase UID. MapViewModel reads them on the reports layer. The app records the public facility coordinates and the user's selected issue and rating locally. The scanner returns the selected category and local photo path through Navigation Compose. RecyclingChallenges computes daily and weekly progress from submissions. FirestorePointsRepository and the tree use the same challenge reward calculation. Firebase Auth is the session source.

## Trace one click through routing

A tap on the route button opens a dialog. Confirming shares one approximate starting point for the selected mode. The route forwards the event to MapViewModel. The ViewModel emits loading and calls StreetRouteRepository. The repository rounds the origin, selects the profile and calls StreetRouteApi. Retrofit and Moshi map the response to distance, estimated duration and coordinates. The ViewModel emits a result or failure. Compose draws the line after success. Retry repeats the action.

```mermaid
flowchart LR
    S[MapScreen] -->|Confirm route| V[MapViewModel]
    V --> R[StreetRouteRepository]
    R --> A[Retrofit and Moshi]
    A -->|OSRM response| R
    R -->|StreetRoute| V
    V -->|StateFlow| S
```

The map list renders loading, content, empty and error. The IDE previews use fixtures. The real list uses Overpass. The ViewModel owns route requests and filter state. The osmdroid layer renders the map and the cards show the selection.
