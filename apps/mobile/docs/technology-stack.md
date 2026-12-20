# Mobile technology stack

Android owner app, version 0.1.0. Reviewed 2026-10-23.
This table describes `apps/mobile`; the web, API and simulation have separate stacks.

| Layer | Technology | Current usage and rationale |
| --- | --- | --- |
| Language | Kotlin | Application and tests use Kotlin 2.2.21, targeting JVM 17; standalone Android document-provider test fixtures use Java. |
| UI | Jetpack Compose | Compose Material 3 screens and forms, with Compose Canvas artwork. |
| Architecture | Lightweight MVVM | Compose observes `CareViewModel`, which coordinates `CareStore` and domain rules. No additional repository/use-case layers are needed by the current scope. |
| Async | Coroutines + StateFlow | ViewModel-scoped coroutines move database/export work to `Dispatchers.IO`. Immutable snapshots and saved navigation/drafts are collected with lifecycle awareness. |
| Networking | Neither Retrofit nor Ktor | Intentionally absent: core Android workflows are entirely local, with no internet permission, account, server dependency or cloud sync. Revisit the client choice if network scope is authorized. |
| Dependency injection | Manual constructor injection | `MainActivity` supplies `CareStore` through a ViewModel factory. The factory uses `createSavedStateHandle()` to retain saved-state restoration. The ViewModel owns and closes its store when cleared. Hilt is unnecessary for the current small dependency graph. |
| Build | Gradle Kotlin DSL | Root, settings and app scripts use `.gradle.kts`. Builds use Gradle 8.13, AGP 8.11.1 and JDK 21. Release builds use R8 and resource shrinking. |
| Backup scheduling | Android JobScheduler + DocumentFile | User-selected document-tree access, approximate daily persisted jobs, seven-copy retention and confirmed transactional restore. Android device backup remains disabled. |
| Testing | JUnit + Compose UI tests | JUnit 4 JVM tests cover domain rules; Android instrumentation covers SQLite, reminders and Compose interactions/restoration. |

The store remains a concrete SQLite dependency; constructor injection does not
introduce a storage abstraction or a mocking framework. Additional boundaries
can be introduced when a second implementation or isolated ViewModel tests need them.

See [ADR 0002](../../../docs/adr/0002-offline-owner-android.md) for the offline
boundary and [ADR 0003](../../../docs/adr/0003-kotlin-compose-android.md) for the
Kotlin/Compose decision. Dependency versions are declared in
[the app build](../app/build.gradle.kts) and [root build](../build.gradle.kts).

See [ADR 0004](../../../docs/adr/0004-mobile-navigation-and-backups.md) for
navigation, local date display and backup/restore decisions.

## Google Play performance constraints

Evaluate the impact of new dependencies on release DEX size and the impact of
image-heavy screens and background work on memory. Keep R8 and resource
shrinking enabled for Play releases. Verify DEX size in App Bundle Explorer
and monitor P90 anonymous RSS plus swap and bitmap memory in Android vitals
for phones and tablets. Use the published limits for the applicable device
and app state when investigating memory usage.

Beginning February 15, 2027, Play requires apps above 10 MB of DEX to meet
25% coverage for the applicable optimization, shrinking, and obfuscation
metrics. The optimized Cat Care 0.1.6 internal bundle measured 2.42 MB of
uncompressed DEX. [Google Play product requirements](https://support.google.com/googleplay/android-developer/answer/18852573?hl=en)
· [Cat Care release evidence](../../../runs/google-play-internal-2026-11-26/evidence.md)
