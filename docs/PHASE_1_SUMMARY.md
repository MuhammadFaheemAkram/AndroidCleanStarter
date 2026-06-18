# Phase 1 Summary — Project Foundation

## Phase Goal

Phase 1 creates the smallest useful Android application shell on which every later layer can safely build. It solves the initial setup problem: the project now has one application entry point, a Compose design system, dependency injection, and navigation between top-level features.

In the final architecture, this phase sits at the outer UI and application layers. It deliberately does not add task data, repositories, ViewModels, or persistence. Those concepts are easier to understand when introduced by the phase that uses them.

## What Was Implemented

### Screens added

- A stateless **Tasks** placeholder screen.
- A stateless **Settings** placeholder screen.
- A shared application scaffold with a top app bar and Material 3 bottom navigation.

### Architecture added

- A single-activity Compose application.
- Central route definitions for Tasks, Add Task, and Settings.
- Feature packages separated from reusable core code.
- A design-system theme package separated from feature UI.
- An application-level Hilt component ready for future modules and injected classes.

### Dependencies added

- Hilt for dependency injection.
- KSP for Hilt code generation.
- Navigation Compose for the navigation graph.
- Material icons for navigation and placeholder visuals.

All dependency versions are named in `gradle/libs.versions.toml`, making upgrades discoverable and consistent.

### Configuration changes

- Registered `AndroidCleanStarterApp` in the manifest.
- Enabled Hilt and KSP plugins in Gradle.
- Kept the generated compile SDK at Android 36.1 and selected a compatible Core KTX version.
- Added the temporary `android.disallowKotlinSourceSets=false` bridge required by KSP with AGP 9 built-in Kotlin. The nearby comment explains when it can be removed.
- Added a project `.gitignore` so local SDK paths, IDE state, and build outputs are not committed.

## Android Concepts Demonstrated

### Jetpack Compose

Compose describes UI through Kotlin functions. `MainActivity` calls `setContent`, then the theme and navigation shell decide what is displayed. The placeholder screens receive their layout inputs as parameters and do not own mutable state.

### Material 3 and theming

`AndroidCleanStarterTheme` supplies colors and typography to the entire composition. It supports light and dark schemes and uses system-derived dynamic colors on Android 12+ when enabled.

### Navigation Compose

The `NavHost` maps route strings to screen content. A `NavController` tracks the current destination, and the bottom bar reflects that destination. Navigating with `launchSingleTop`, saved state, and restored state avoids duplicate top-level destinations and preserves navigation state.

### Hilt

`@HiltAndroidApp` asks Hilt to generate the application-wide dependency container. `@AndroidEntryPoint` makes `MainActivity` eligible to receive dependencies later. Phase 1 has no feature dependencies to inject yet; the wiring is ready without inventing unused modules.

### Compose state

`currentBackStackEntryAsState()` converts navigation changes into observable Compose state. When the route changes, Compose recalculates the selected bottom item and title. Business state is intentionally absent until ViewModels arrive.

### Gradle Version Catalog

Plugin and library coordinates live in one TOML file. Build scripts refer to typed aliases such as `libs.hilt.android`, reducing repeated strings and simplifying future upgrades.

## Data Flow

This phase has navigation state but no app data yet:

```text
User taps bottom navigation
          ↓
      NavController
          ↓
        NavHost
          ↓
Stateless Tasks or Settings screen
```

Phase 3 will extend the Tasks path into `UI → ViewModel → Use Case → Repository → Room / Fake API`.

## Important Files Added

| File | Why it exists |
| --- | --- |
| `AndroidCleanStarterApp.kt` | Creates the Hilt-enabled application object. |
| `MainActivity.kt` | Hosts the edge-to-edge Compose application. |
| `core/designsystem/theme/Theme.kt` | Applies light, dark, and dynamic Material 3 color schemes. |
| `core/navigation/AppRoute.kt` | Provides one source of truth for route names. |
| `core/navigation/StarterApp.kt` | Owns the app scaffold, navigation graph, top bar, and bottom bar. |
| `feature/tasks/TasksScreen.kt` | Defines the stateless Tasks placeholder. |
| `feature/settings/SettingsScreen.kt` | Defines the stateless Settings placeholder. |
| `gradle/libs.versions.toml` | Centralizes dependency and plugin versions. |
| `README.md` | Introduces the template, architecture direction, and build instructions. |

## Important Classes Added

### `AndroidCleanStarterApp`

The process-level `Application` subclass. It belongs at the app root because its lifetime covers the whole app. Hilt uses it to anchor the dependency graph.

### `MainActivity`

The only activity and the Android entry point for the UI. It configures edge-to-edge display and hands rendering to Compose. Navigation details remain outside the activity.

### `AppRoute`

A sealed route definition. It belongs in `core/navigation` because routes coordinate multiple features and should not be owned by one feature screen.

### `StarterApp`

The root composable and navigation coordinator. It owns app-wide chrome while delegating actual screen content to feature packages.

### `TasksRoute` and `SettingsRoute`

Feature-level entry composables. Today they forward layout padding to stateless screens. In later phases, these route functions become the natural place to obtain ViewModels and collect lifecycle-aware UI state while keeping screen composables previewable and testable.

## Folder Structure Changes

```text
app/src/main/java/com/example/androidcleanstarter/
├── core/
│   ├── designsystem/
│   │   └── theme/
│   └── navigation/
└── feature/
    ├── tasks/
    └── settings/

docs/
└── PHASE_1_SUMMARY.md
```

Packages for `domain`, `data`, Room, DataStore, networking, use cases, reusable components, and testing will be added when they contain real code.

## Interview Notes

Questions related to this phase commonly include:

- What is declarative UI, and how does Compose differ from XML views?
- What causes a composable to recompose?
- Why keep screen composables stateless?
- How does Navigation Compose maintain a back stack?
- Why use a single activity with Compose?
- What is dependency injection, and what problem does Hilt solve?
- What is the difference between an application component and an activity component?
- Why centralize dependencies in a Gradle Version Catalog?
- How do Material 3 dynamic colors differ from a fixed light/dark palette?

## Learning Checklist

- ✅ Understand the role of `Application` and `Activity`
- ✅ Understand the basic Compose rendering flow
- ✅ Understand stateless composables
- ✅ Understand Material 3 light and dark themes
- ✅ Understand dynamic color availability
- ✅ Understand a Navigation Compose graph and back stack
- ✅ Understand why route definitions are centralized
- ✅ Understand the purpose of Hilt application/activity annotations
- ✅ Understand the purpose of a Gradle Version Catalog

## Future Improvements

- Phase 2 adds domain models, DTOs, Room entities, mappers, a fake API, repositories, Hilt modules, and DAO tests.
- Phase 3 replaces the Tasks placeholder with lifecycle-aware StateFlow UI and reusable task components.
- Phase 4 registers the Add Task destination and adds validation plus one-time navigation effects.
- Phase 5 replaces the Settings placeholder, persists theme choices with DataStore, and lets those settings drive the root theme.
- Phase 6 completes open-source documentation, reusable UI polish, testing guidance, CI, and repository community files.
- A future dependency upgrade should remove the temporary KSP/AGP built-in Kotlin compatibility flag once KSP no longer needs it.
