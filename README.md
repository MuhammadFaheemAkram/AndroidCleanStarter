# AndroidCleanStarter

AndroidCleanStarter is a reusable, learning-friendly foundation for modern Android applications. It is intentionally small: a sample Tasks app will demonstrate production patterns without letting product complexity obscure the architecture.

> **Current status:** Phase 2 of 6 is complete. The app has a tested Room database, fake task API, model mappers, repository boundary, and Hilt data modules. The placeholder UI will consume this foundation in Phase 3.

## Why this template exists

Starting a new Android app often means repeating the same decisions around architecture, dependency injection, UI state, persistence, testing, and automation. This repository records those decisions in a clean reference project that can be renamed and extended instead of rebuilt from scratch.

## Tech stack

- Kotlin and Kotlin Coroutines
- Jetpack Compose and Material 3
- Navigation Compose
- Hilt dependency injection
- Gradle Version Catalog
- Room and Flow
- DataStore and StateFlow (planned phases)
- JUnit, Flow testing, Room tests, and Compose UI tests (planned phases)

## Implemented features

- Application-level Hilt setup
- Edge-to-edge single-activity Compose app
- Light, dark, and Android 12+ dynamic-color theme support
- Central Tasks, Add Task, and Settings route definitions
- Material 3 top app bar and bottom navigation
- Stateless Tasks and Settings placeholder screens
- Separate task DTO, Room entity, and domain model
- Retrofit-style fake task API with deterministic demo data
- Room DAO, database, and exported version-1 schema
- Repository implementation coordinating local and remote task data
- Qualified coroutine dispatcher and Hilt data bindings
- In-memory Room instrumentation tests

## Architecture overview

The finished template follows a Clean Architecture-inspired MVVM flow:

```text
Compose UI -> ViewModel -> Use Case -> Repository -> Room / DataStore / Fake API
```

Phases 1 and 2 establish both ends of that flow. The repository now refreshes remote DTOs into Room entities and exposes domain tasks as a `Flow`; Phase 3 will connect that stream to a ViewModel and the Tasks UI.

## Current package structure

```text
com.example.androidcleanstarter/
├── AndroidCleanStarterApp.kt
├── MainActivity.kt
├── core/
│   ├── common/dispatcher/
│   ├── database/
│   ├── designsystem/theme/
│   └── navigation/
├── data/task/
│   ├── local/
│   ├── mapper/
│   ├── remote/
│   └── repository/
├── di/
├── domain/
│   ├── model/
│   └── repository/
└── feature/
    ├── tasks/
    └── settings/
```

DataStore, use-case, ViewModel, reusable component, and feature-test packages are introduced by the phases that implement them, avoiding empty placeholder packages.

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
3. Tasks feature
4. Add Task feature
5. Settings and DataStore
6. Open-source polish and CI

See [`docs/PHASE_1_SUMMARY.md`](docs/PHASE_1_SUMMARY.md) and [`docs/PHASE_2_SUMMARY.md`](docs/PHASE_2_SUMMARY.md) for the concepts, important files, and design decisions introduced so far. Full architecture, testing, template-renaming, contribution, roadmap, screenshot, and license documentation will be completed in Phase 6.

## License

An open-source license will be added during Phase 6 before the template is published.
