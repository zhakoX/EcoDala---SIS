# AI assistance

Codex inventoried the 24 supplied course materials, compared the working Kotlin sources with the SIS rubrics and helped migrate dependency construction to Koin. The archived implementation and the summer working copy differ.

Requests included locating all materials under `task`, verifying their actual contents after the ignore rule changed, and resuming the interrupted Koin integration. During verification, the compiler exposed a preview that still constructed a ViewModel after its constructor changed. Preview content now receives static values.

Student-authored work and defense outcomes must be recorded by the student from actual experience. Do not attribute generated changes or historical commits to personal work. The instructor requires an individual explanation and a live change without AI.

Codex also implemented the Firestore repository and rules, replaced simulated recognition with manual selection, removed unverified support contacts, and wrote and ran a two-account acceptance test. The project owner published the rules. The Android test proved server CRUD, a live update on a second client, and denial for another UID. It removed its record and both accounts. The notification and Analytics dashboards require separate verification.
