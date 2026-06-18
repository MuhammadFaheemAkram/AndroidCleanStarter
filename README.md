# AndroidCleanStarter

A reusable, learning-friendly starter for modern Android apps. AndroidCleanStarter demonstrates Clean Architecture-inspired MVVM with Jetpack Compose, Hilt, Coroutines, Flow, Room, DataStore, Navigation Compose, tests, and CI through a deliberately small Tasks sample.

## Why this template exists

New Android projects repeatedly need the same foundations: state management, dependency injection, persistence, navigation, testing, theming, and repository documentation. This template makes those decisions visible and reusable without hiding them behind a feature-heavy sample.

It serves two purposes:

1. A practical starting point that can be renamed for a new app.
2. A learning repository whose phase summaries explain what each layer does and why.

## Features

- View, refresh, create, complete, reopen, and delete tasks.
- Loading, empty, error, content, and pull-to-refresh states.
- Room as the observable task source of truth.
- Retrofit-style fake API with latency and optional failure simulation.
- Persisted dark-mode and dynamic-color preferences.
- Clear-local-data and About settings.
- Material 3 light, dark, and Android 12+ dynamic-color themes.
- Tasks and Settings bottom navigation plus a child Add Task destination.
- Reusable buttons, fields, top bars, task cards, dialogs, and state components.
- Local unit, Flow, DataStore, Room, isolated Compose, and end-to-end UI tests.

## Tech stack

| Area | Technology |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM, use cases, repository pattern |
| Dependency injection | Hilt, KSP |
| Async/state | Coroutines, Flow, StateFlow |
| Local database | Room |
| Preferences | DataStore Preferences |
| Navigation | Navigation Compose |
| Remote sample | Fake Retrofit-style service |
| Testing | JUnit, Coroutines Test, Room instrumentation, Compose UI tests |
| Build | Gradle Kotlin DSL, Version Catalog |
| Automation | GitHub Actions |

## Architecture overview

```text
Compose Screen
      ↓ events                  ↑ immutable UI state
ViewModel ──────────────────────┘
      ↓
Use Case
      ↓
Repository interface (domain)
      ↓
Repository implementation (data)
      ├── Room / DAO
      ├── DataStore
      └── Fake API
```

The domain layer has no Android framework dependency. Repositories hide persistence and network details. ViewModels expose immutable StateFlow, and route composables collect it with `collectAsStateWithLifecycle`. One-time navigation and snackbar effects use separate effect Flows.

Read the full [architecture guide](docs/ARCHITECTURE.md).

## Package structure

```text
com.example.androidcleanstarter/
├── AndroidCleanStarterApp.kt
├── MainActivity.kt
├── MainViewModel.kt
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
├── domain/
│   ├── model/
│   ├── repository/
│   └── usecase/
├── feature/
│   ├── tasks/
│   ├── addtask/
│   └── settings/
└── di/
```

## How data flows

Task refresh uses a local-source-of-truth pattern:

1. The UI asks `TasksViewModel` to refresh.
2. `RefreshTasksUseCase` calls `TaskRepository`.
3. The fake API returns DTOs.
4. Mappers convert DTOs into domain models and Room entities.
5. The repository writes entities to Room.
6. Room emits a new Flow value.
7. The ViewModel maps domain tasks to `TaskUiModel` and updates StateFlow.
8. Compose recomposes from the new immutable state.

Theme settings follow the same reactive idea: DataStore emits preferences, the repository maps them to `AppSettings`, and `MainViewModel` updates the root Material theme.

## Requirements

- Android Studio with Android SDK 36.1 installed.
- JDK 21 (or let Gradle’s daemon toolchain resolver provision it).
- An Android emulator/device running API 24 or newer for instrumentation tests.

## Run the project

1. Clone the repository and open it in Android Studio.
2. Allow Gradle sync to finish.
3. Select the `app` run configuration.
4. Choose an emulator or connected device.
5. Run the app.

Command-line build:

```bash
./gradlew :app:assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Use it for a new app

1. Create a repository from this template or clone it.
2. Change `rootProject.name` in `settings.gradle.kts`.
3. Change `namespace` and `applicationId` in `app/build.gradle.kts`.
4. Refactor `com.example.androidcleanstarter` from Android Studio so packages and imports move safely.
5. Rename `AndroidCleanStarterApp`, theme symbols, resources, and visible app strings.
6. Replace the sample task feature or use it as the pattern for your first feature.

See [Template Usage](docs/TEMPLATE_USAGE.md) for detailed rename, feature, repository, use-case, screen, and Retrofit migration steps.

## Testing

Run local unit and persistence tests:

```bash
./gradlew :app:testDebugUnitTest
```

Run Android Room and Compose tests on a connected emulator/device:

```bash
./gradlew :app:connectedDebugAndroidTest
```

Run the same build, unit-test, and lint gate used by CI:

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

See the [testing guide](docs/TESTING.md) for test types, locations, patterns, and troubleshooting.

## Screenshots

Screenshots are intentionally left as replaceable placeholders so downstream apps do not inherit product-specific artwork. See [Screenshots](docs/SCREENSHOTS.md) for the capture checklist and recommended layout.

## Learning journey

Each implementation phase has a beginner-to-intermediate summary:

- [Phase 1 — Project Foundation](docs/PHASE_1_SUMMARY.md)
- [Phase 2 — Core Data Layer](docs/PHASE_2_SUMMARY.md)
- [Phase 3 — Tasks Feature](docs/PHASE_3_SUMMARY.md)
- [Phase 4 — Add Task Feature](docs/PHASE_4_SUMMARY.md)
- [Phase 5 — Settings and DataStore](docs/PHASE_5_SUMMARY.md)
- [Phase 6 — Open Source Polish](docs/PHASE_6_SUMMARY.md)

## Roadmap

The six-phase starter implementation is complete. Future ideas include modularization, real Retrofit networking, offline sync, baseline profiles, screenshot tests, and a convention-plugin build. See the [roadmap](docs/ROADMAP.md).

## Contributing

Issues and pull requests are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md), follow the [Code of Conduct](CODE_OF_CONDUCT.md), and use the provided GitHub templates.

Security concerns should follow [SECURITY.md](SECURITY.md), not a public issue.

## License

Licensed under the [Apache License 2.0](LICENSE).
