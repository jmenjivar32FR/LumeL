# AGENTS.md — LumeL

## Project purpose and product constraints

LumeL is a personal offline reading companion for one intended user. The user registers books and chapters, tracks reading sessions, and reviews reading progress and history.

- Keep the app functional offline using local SQLite through Room.
- Do not add a backend, accounts, cloud synchronization, advertisements, remote APIs, or the `INTERNET` permission.
- User-facing interface and messages are in Spanish. Source code, identifiers, comments, and technical exceptions are in English.
- Do not add product features outside the agreed scope. Ask the owner before expanding scope, changing core behavior, deleting working functionality, or making a substantial architectural change.
- Do not add a foreground service or wakelock without explicit approval. The timer uses a monotonic clock and does not require a permanent background UI timer.
- Delivery target is a directly installable signed APK; Google Play distribution is not required.

## Technology and build configuration

- One Android application module: `app`.
- Kotlin, Jetpack Compose, Material 3, MVVM, Repository Pattern, Room/SQLite, Kotlin Coroutines and Flow.
- KSP generates Room code.
- Package and namespace: `com.lumel.app`.
- Minimum SDK: 31. The current Gradle configuration sets compile and target SDK to 37; inspect Gradle files before changing these values.
- Use the Gradle wrapper from the repository root.

## Architecture and actual source locations

- `app/src/main/java/com/lumel/app/ui/`: Compose screens, ViewModels, navigation and presentation state.
- `domain/model/`: business models and domain rules. Domain code should not depend on Android, Room, or Compose.
- `domain/repository/BookRepository.kt` and `domain/repository/ReadingSessionRepository.kt`: repository contracts.
- `domain/repository/OfflineBookRepository.kt`: actual current location of the `OfflineBookRepository` class. It implements the book repository and architecturally belongs to Data, despite its current package and path. Do not move it during feature work; relocation is a separately approved, nonessential architecture change.
- `data/repository/OfflineReadingSessionRepository.kt`: reading-session repository implementation.
- `data/local/entity/`: Room entities; `data/local/dao/`: DAOs and SQL queries; `data/local/relation/`: Room relations.
- `data/mapper/`: conversions between Room entities and domain models.
- `data/local/LumeLDatabase.kt`: Room database; `data/AppContainer.kt`: manual dependency container.
- `LumeLApplication.kt`: application-level initialization of `AppContainer`.
- `MainActivity.kt` and `BooksScreen.kt` currently host the active app flow. `ui/navigation/AppNavigation.kt` exists but is empty.

Keep existing package structure and naming unless the owner approves a change. Before adding a class, repository, mapper, DAO method, or other method, search the project for an existing responsibility and inspect its actual signature. Do not create duplicates.

## Domain rules

### Books and chapters

- A new book starts at `currentPage = 0`.
- Chapter page ranges are inclusive. The first chapter starts at page 1; chapter ranges have no gaps or overlaps; positions are consecutive from 1.
- A chapter is `NOT_STARTED` when `currentPage < startPage`, `IN_PROGRESS` while current page is within its range and below its end, and `COMPLETED` when `currentPage >= endPage`.
- A book's total page count is the last chapter's end page, or 0 if there are no chapters.
- Do not change the meaning of `currentPage` without reviewing chapter and session calculations.

### Reading sessions

- Statuses are `RUNNING`, `PAUSED`, `COMPLETED`, and `INTERRUPTED`.
- `startPage` is the page recorded before a session; `endPage` is the page reached at completion. Pages newly read in a session are `endPage - startPage`.
- Measure active duration with `SystemClock.elapsedRealtime()`. Use wall-clock epoch milliseconds for human-readable start and finish dates.
- Pausing adds the elapsed monotonic interval to accumulated duration; resuming establishes a new monotonic anchor.
- Completing a session must save the completed session and update the book's `currentPage` atomically in one Room transaction.
- Only one current session is allowed at a time unless the owner changes this rule.
- A device reboot resets the monotonic clock. Never infer elapsed reading time across a reboot from an old anchor. Restart recovery is pending and unvalidated; an invalid anchor must not produce invented duration.
- `ReadingSession` and the repository currently permit resuming an `INTERRUPTED` session. The active detail panel and disconnected `ReadingScreen` expose different controls. Do not describe interruption recovery as complete or resume interrupted sessions automatically; design and validate recovery deliberately.
- If history shows chapters completed in a session, count chapters whose end page is greater than the session's `startPage` and less than or equal to its `endPage`.

## Active product experience and approved scope

The active flow is **Library → Book detail → Timer**. The library is the entry point. A book detail displays its chapters and statuses and contains the timer. A session belonging to another book must not be controlled accidentally from the open detail.

`ui/reading/ReadingScreen.kt` and its ViewModel exist but are not connected to active navigation. `AppNavigation.kt` is empty. Do not treat a separate global Reading tab as part of the active design.

Approved product scope:

- **Reading history and monthly calendar (Level 2):** mark dates with completed sessions. For a selected date, show the books read, duration, and chapters completed during each session. Reuse existing session data where possible; inspect schema and DAO before proposing a migration. No streaks or gamification.
- **Reading statistics:** pages per minute, estimated remaining reading time, and a configurable daily reading goal, initially 30 minutes.
- **Visual identity:** final personalized styling, supplied image assets, animations, and personalized dedication/messages. Integrate owner-provided assets and do not invent or replace the agreed visual direction.

## Implementation, test, and manual validation status

Keep these evidence levels separate. Source presence does not prove runtime behavior; compilation does not prove tests or manual behavior.

### Implemented in the current source tree

- Android project setup and Gradle configuration.
- Domain models for books, chapters, and reading sessions.
- Room database, entities, relations, and DAOs.
- Offline book registration and listing, with chapter data.
- Active Compose library and book detail flow, chapter status/progress, and timer controls for starting, pausing, resuming, and finishing sessions.
- Reading-session repository operations persist sessions and update book progress in a Room transaction on completion.
- A separate `ReadingScreen` and ViewModel exist but are not connected to active navigation.
- The active app provides library, monthly reading calendar, and statistics destinations. The timer remains inside book detail; no global Reading tab was added.
- The calendar groups completed sessions by their finish date in the device's local time zone and shows the book, duration, and newly completed chapter count per session.
- Statistics show pages per minute, total completed-session time, estimated remaining time when a book has enough reading data, and daily goal progress. The goal is configurable from 5 to 600 minutes and defaults to 30.
- The daily goal is stored in local SharedPreferences; no Room schema change or migration was made.
- Session runtime metadata stores the current Android boot count and an approximate boot epoch in local preferences. A changed boot marker or invalid monotonic anchor marks a running session `INTERRUPTED`, preserving only previously accumulated duration. The user can manually continue it, which starts a fresh monotonic interval.
- The visual theme uses a custom parchment/forest palette, serif headings, decorative Compose elements, and animated destination changes. No personal illustrations or supplied dedication assets were present in the checked-in resources.
- Release signing can read the owner's local, ignored `key.properties`; `SIGNING.md` documents required properties and verification.

### Tested in this branch

- `:app:assembleDebug`, `:app:testDebugUnitTest`, `:app:connectedDebugAndroidTest`, and `:app:assembleRelease` completed successfully with JDK 17.
- Unit tests cover chapter-completion counting, local-zone day grouping, empty/zero-duration rate handling, estimated-time availability, monotonic-anchor safety, and pause/resume/interrupted-session duration behavior.
- Four connected instrumentation tests passed on the Pixel 6 emulator: app context, existing book/chapter persistence, completed-session persistence/progress update, and simulated boot-count-change recovery.
- The debug APK signature was verified with Android `apksigner`. Release compiled to `app-release-unsigned.apk` because this checkout has no `key.properties` or supplied signing credentials.

### Manually validated in this branch

- The owner reported that the timer continued accounting for time while the emulator screen was locked. This is screen-lock behavior while the device remains running; it does not validate behavior after powering off or rebooting the device.
- The owner confirmed that the active Library → Book detail → Chapters + Timer interface works in the emulator. This validates that interface flow; it does not validate session recovery after a complete device restart or power-off.
- The updated app opened in the connected emulator without an Android runtime error. The calendar and statistics destinations rendered and exposed the expected month grid, goal, and empty-data states.
- Manual end-to-end book creation and timer operation were not repeated in this branch; no sample book was created and no user book data was changed during manual validation.

### Pending

- Manual confirmation of restart recovery on a real device/emulator power cycle. Automated coverage simulated a changed boot count; it did not reboot the emulator.
- Owner-provided personal illustrations, cover artwork, and dedication/message copy. The current checked-in resources contain app launcher graphics only; no personal imagery or dedication copy was supplied.
- Final signed release APK. The release build is prepared but remains unsigned until the owner provides a keystore path, store password, key alias, and key password locally.

## Working rules

- Inspect existing implementation before editing. Prefer targeted diffs over replacing whole files.
- Before a substantial change, state the intended files and behavior. Work in small coherent blocks.
- Preserve functional behavior and data. Do not wipe emulator or database data without explicit approval.
- Do not guess method names, parameters, entity fields, DAO signatures, theme names, or package paths. Read the source first and use actual signatures.
- Handle Kotlin nullability deliberately; prefer safe calls, immutable local snapshots, and explicit handling over `!!`.
- Keep Compose composables focused; keep business rules and persistence out of composables.
- Do not add dependencies unless necessary; explain why before adding one.
- Do not change the database schema/version without explaining migration implications and receiving approval.
- Do not claim a feature is complete because the project compiles. State separately what compiled, which tests passed, and what was manually verified.
- Do not create commits, push, delete branches, or rewrite Git history unless explicitly asked.

## Build and verification commands

Run from the repository root (`C:\dev\LuMEl` on the owner's Windows machine):

```powershell
.\gradlew :app:assembleDebug
```

Compiles and packages the debug APK. A successful run confirms compilation, not runtime behavior, test success, or release signing.

Install on a running emulator:

```powershell
.\gradlew :app:installDebug
```

Builds the debug variant if needed and installs it on a connected running emulator/device.

Run instrumented tests only when a device/emulator is connected and ADB reports it as `device`:

```powershell
.\gradlew :app:connectedDebugAndroidTest
```

Builds and runs the connected Android instrumented test suite on the available device/emulator; it requires a working device connection.

A successful `assembleDebug` confirms compilation only. After UI or persistence changes, install and exercise the affected flow when practical.

## Git conventions

Use concise Conventional Commit messages, for example `feat: add monthly reading calendar`, `fix: restore reading timer state`, `test: cover reading session persistence`, or `docs: update project architecture`.

Before committing, review `git status`, `git diff`, and `git diff --cached --check`. Never commit secrets, signing keys, local SDK paths, emulator/device configuration, or generated build outputs.
