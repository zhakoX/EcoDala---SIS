# Course evidence

The [README matrix](README.md#skills-matrix) maps all 45 final criteria to code and verification steps. An implementation link alone does not prove a device or cloud result.

## Semester work

| Stage | Evidence and limits |
|---|---|
| SIS1 | The README describes the idea and package tree. EcoDalaNavGraph shows the current flow. The original planning submission is separate evidence. |
| SIS2 | Standalone algorithm exercises are outside the Android module. |
| SIS3 | The design folder holds the original sketches. RecyclingPointList uses keyed items, state previews and a dark preview. RecyclingPointDetailsViewModel receives an ID. Check the live list count and original submission history separately. |
| SIS4 | MapViewModel owns filters and request state. Routes collect with lifecycle awareness. MainActivity logs lifecycle events. The early diagram in design describes that stage. |
| Networking | FN-4 and FN-5 correspond to L8. OverpassApi and Moshi feed the repository. PointDatabase and PointDao supply fallback data. No SIS5 brief was available for this review. |
| SIS6 | EcoDalaApplication starts Koin. AppModule.kt, NetworkModule.kt and FirebaseModule.kt are files containing bindings. Check historical PR evidence separately. |
| SIS7 | FirebaseAuthRepository manages sessions. FirestoreSubmissionRepository scopes submissions by UID. EcoMessagingService, PushRegistration and EcoAnalytics are integration points. Earlier backend results are historical and were not repeated here. |

## Final checks

The review used an existing API 37 installation offline. The local suite includes two submission tests added after the 21-test README baseline. They check repeat taps during a pending write and draft retention on rejection. Cached map points, a detail screen, empty history, draft rotation, navigation confirmation and camera permission refusal followed by a one-time grant were exercised. The debug tree selector previews levels. It does not award points.

### Manual checklist for an isolated environment

- FN-1, FN-4, FN-5, FN-6, FN-8. Install the exact release artifact on a clean AVD. Start offline without a cache, reconnect, retry, open a real point, restart offline and compare the cached details.
- FN-2, FN-13, FN-14. Use a test Firebase project. Register A, sign out with confirmation, sign back in and restart. Add an entry, edit a comment and delete with confirmation. Compare Home, Profile, Tree and History after each change. Verify B cannot read or change A’s documents. Check deployed rules separately.
- Interrupt connectivity during a write. Leave, reconnect and verify a single entry. Try cancellation, Back and outside taps while editing. Confirm that a rejected write preserves the draft.
- Exercise push delivery in foreground and background, logout and token refresh. Check screen views, eco_sign_up and eco_sign_in in DebugView. These checks require external evidence.
- DD-5 and DD-6. Verify public access to the two-minute video and download the debug APK from the intended GitHub Release. Confirm slide class names against the final branch.

## Defense rehearsal

Spend about three minutes on the problem, main screens, layers and future improvements. Use two to three minutes for the demo. Trace a map tap through MapViewModel, the repository interface, Retrofit, Room and back to Compose. Explain cancellation, cache freshness and the difference between a local snapshot and server acknowledgement. Review the remaining lecture material separately, including L13 if provided.
