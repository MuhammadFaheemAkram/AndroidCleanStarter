# AndroidCleanStarter

AndroidCleanStarter is a reusable, learning-friendly foundation for modern Android applications. It is intentionally small: a sample Tasks app will demonstrate production patterns without letting product complexity obscure the architecture.

> **Current status:** Phase 1 of 6 is complete. The app launches into stateless Tasks and Settings placeholders with bottom navigation. Data and feature behavior arrive in later phases.

## Why this template exists

Starting a new Android app often means repeating the same decisions around architecture, dependency injection, UI state, persistence, testing, and automation. This repository records those decisions in a clean reference project that can be renamed and extended instead of rebuilt from scratch.

## Tech stack

- Kotlin and Kotlin Coroutines (feature phases)
- Jetpack Compose and Material 3
- Navigation Compose
- Hilt dependency injection
- Gradle Version Catalog
- Room, DataStore, Flow, and StateFlow (planned phases)
- JUnit, Flow testing, Room tests, and Compose UI tests (planned phases)

## Phase 1 features

- Application-level Hilt setup
- Edge-to-edge single-activity Compose app
- Light, dark, and Android 12+ dynamic-color theme support
- Central Tasks, Add Task, and Settings route definitions
- Material 3 top app bar and bottom navigation
- Stateless Tasks and Settings placeholder screens

## Architecture overview

The finished template follows a Clean Architecture-inspired MVVM flow:

```text
Compose UI -> ViewModel -> Use Case -> Repository -> Room / DataStore / Fake API
```

Phase 1 establishes the UI and navigation edge of that flow. Each later phase adds one vertical slice while keeping Android framework details out of the domain layer.

## Current package structure

```text
com.example.androidcleanstarter/
├── AndroidCleanStarterApp.kt
├── MainActivity.kt
├── core/
│   ├── designsystem/theme/
│   └── navigation/
└── feature/
    ├── tasks/
    └── settings/
```

The `data`, `domain`, database, network, DataStore, use-case, and testing packages are introduced by the phases that implement them, avoiding empty placeholder packages.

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
2. Core data layer
3. Tasks feature
4. Add Task feature
5. Settings and DataStore
6. Open-source polish and CI

See [`docs/PHASE_1_SUMMARY.md`](docs/PHASE_1_SUMMARY.md) for the concepts, important files, and design decisions introduced in this phase. Full architecture, testing, template-renaming, contribution, roadmap, screenshot, and license documentation will be completed in Phase 6.

## License

An open-source license will be added during Phase 6 before the template is published.
