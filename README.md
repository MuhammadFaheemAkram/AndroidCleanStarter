# AndroidCleanStarter

AndroidCleanStarter is a reusable, learning-friendly foundation for modern Android applications. It is intentionally small: a sample Tasks app will demonstrate production patterns without letting product complexity obscure the architecture.

> **Current status:** Phase 5 of 6 is complete. The sample app now has its complete task workflow plus persisted dark-mode and dynamic-color settings, clear-local-data, and an about section. Phase 6 adds the final open-source documentation and CI polish.

## Why this template exists

Starting a new Android app often means repeating the same decisions around architecture, dependency injection, UI state, persistence, testing, and automation. This repository records those decisions in a clean reference project that can be renamed and extended instead of rebuilt from scratch.

## Tech stack

- Kotlin and Kotlin Coroutines
- Jetpack Compose and Material 3
- Navigation Compose
- Hilt dependency injection
- Gradle Version Catalog
- Room and Flow
- StateFlow and lifecycle-aware Compose state
- DataStore Preferences
- JUnit, Flow testing, Room tests, and Compose UI tests

## Implemented features

- Application-level Hilt setup
- Edge-to-edge single-activity Compose app
- Light, dark, and Android 12+ dynamic-color theme support
- Central Tasks, Add Task, and Settings route definitions
- Material 3 top app bar and bottom navigation
- Real stateless Tasks screen and a Settings placeholder
- Separate task DTO, Room entity, and domain model
- Retrofit-style fake task API with deterministic demo data
- Room DAO, database, and exported version-1 schema
- Repository implementation coordinating local and remote task data
- Qualified coroutine dispatcher and Hilt data bindings
- In-memory Room instrumentation tests
- Task use cases and Hilt ViewModel
- Loading, empty, error, and pull-to-refresh states
- Completion toggles and confirmed deletion
- Reusable task card and state components
- Local unit tests for use cases, Flow, and ViewModel state
- Validated Add Task form with save progress
- One-time navigation and snackbar effects
- Add Task navigation with contextual top bar and back action
- End-to-end Compose test covering save, navigation, Room, and list update
- Persisted dark-mode and dynamic-color controls
- Root-level theme updates driven by DataStore Flow
- First-launch preference support
- Clear-local-task-data confirmation and feedback
- Settings persistence test across activity recreation

## Architecture overview

The finished template follows a Clean Architecture-inspired MVVM flow:

```text
Compose UI -> ViewModel -> Use Case -> Repository -> Room / DataStore / Fake API
```

Repositories expose Room task data and DataStore preferences as domain `Flow` values. Use cases express each user action, ViewModels convert state and validation results into immutable UI state, and Compose collects it with lifecycle awareness. The root ViewModel applies persisted theme preferences, while one-time effects handle transient navigation and snackbar commands.

## Current package structure

```text
com.example.androidcleanstarter/
├── AndroidCleanStarterApp.kt
├── MainActivity.kt
├── core/
│   ├── common/dispatcher/
│   ├── database/
│   ├── datastore/
│   ├── designsystem/
│   │   ├── component/
│   │   └── theme/
│   └── navigation/
├── data/
│   ├── settings/
│   │   ├── local/
│   │   └── repository/
│   └── task/
│       ├── local/
│       ├── mapper/
│       ├── remote/
│       └── repository/
├── di/
├── domain/
│   ├── model/
│   ├── repository/
│   └── usecase/
└── feature/
    ├── addtask/
    ├── tasks/
    └── settings/
```

Community files, long-form architecture/testing/template guides, roadmap, and CI are introduced by Phase 6.

## Run the app

1. Open the project in a current stable Android Studio.
2. Use JDK 17 or the Android Studio bundled JDK.
3. Let Gradle sync and select an emulator or Android device running API 24+.
4. Run the `app` configuration.

From the command line:

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

## Development phases

1. Project foundation — complete
2. Core data layer — complete
3. Tasks feature — complete
4. Add Task feature — complete
5. Settings and DataStore — complete
6. Open-source polish and CI

See the summaries for [Phase 1](docs/PHASE_1_SUMMARY.md), [Phase 2](docs/PHASE_2_SUMMARY.md), [Phase 3](docs/PHASE_3_SUMMARY.md), [Phase 4](docs/PHASE_4_SUMMARY.md), and [Phase 5](docs/PHASE_5_SUMMARY.md) for the concepts, important files, and design decisions introduced so far. Full architecture, testing, template-renaming, contribution, roadmap, screenshot, and license documentation will be completed in Phase 6.

## License

An open-source license will be added during Phase 6 before the template is published.
