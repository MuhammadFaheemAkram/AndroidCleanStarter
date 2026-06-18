# Phase 5 Summary — Settings and DataStore

## Phase Goal

Phase 5 adds persistent application preferences and completes the Settings feature. It solves the problem of storing small user choices that are not relational app data, then applying those choices at the root of the Compose UI.

This phase introduces DataStore alongside Room, not as a replacement for it. Room remains responsible for structured task records. DataStore owns lightweight preferences: dark mode, dynamic color, and a reusable first-launch flag.

## What Was Implemented

### Settings features added

- Replaced the Settings placeholder with a real screen.
- Added a persisted dark-mode toggle.
- Added a persisted dynamic-color toggle.
- Added clear-local-task-data with confirmation, progress protection, and snackbar feedback.
- Added an About section with project and version information.
- Added accessible whole-row switch interactions.

### Persistence added

- Added a qualified singleton `DataStore<Preferences>`.
- Added keys for dark mode, dynamic color, and first launch.
- Added defaults of light mode, dynamic color enabled, and first launch true.
- Added update functions for both theme preferences.
- Added `completeFirstLaunch()` for future onboarding flows.
- Added IOException recovery that emits default empty preferences while rethrowing unexpected failures.

### Architecture layers added

- Domain `AppSettings` model.
- Domain `SettingsRepository` contract.
- DataStore preferences model and data-source interface.
- DataStore-backed data-source implementation.
- Settings repository implementation mapping data preferences to the domain model.
- Observe, dark-mode update, and dynamic-color update use cases.
- `ClearTasksUseCase` for the Settings data action.
- `SettingsViewModel`, immutable state, and snackbar effects.
- Root `MainViewModel` that exposes settings for app-level theming.

### Dependency injection added

- `DataStoreModule` provides one qualified preferences store and binds its data source.
- `RepositoryModule` now binds `SettingsRepositoryImpl` to `SettingsRepository`.
- Hilt constructs Settings and root ViewModels from their use cases.

### Tests added

- A real DataStore test for defaults, updates, Flow emissions, and first-launch completion.
- Two repository tests for dark-mode and dynamic-color mapping.
- Two Settings ViewModel tests for theme updates and clearing task data.
- A Compose screen test proving the dark-mode toggle exists and sends its new value.
- An activity-level persistence test that toggles dark mode, recreates the activity, and verifies the choice survives.

## Android Concepts Demonstrated

### DataStore Preferences

DataStore is an asynchronous, coroutine-based replacement for `SharedPreferences`. Updates are transactional through `edit`, and reads arrive as a Flow. It avoids blocking disk reads on the main thread and provides explicit error handling.

### DataStore vs Room

DataStore suits a small set of key/value preferences. Room suits collections of structured records, relationships, queries, and migrations. This app uses DataStore for theme choices and Room for tasks, giving each tool a clear responsibility.

### Preference data-source abstraction

`SettingsPreferencesDataSource` separates the repository from the DataStore library. The real implementation works with `Preferences`; tests use a MutableStateFlow fake. This keeps repository and ViewModel tests fast and focused.

### Qualified dependency injection

`@SettingsDataStore` identifies which `DataStore<Preferences>` Hilt should inject. The qualifier matters because future applications may add multiple DataStore files with the same generic Kotlin type.

### Settings repository mapping

The data layer includes `isFirstLaunch`, but the domain `AppSettings` contains only theme choices currently needed by business and UI code. The repository maps between those shapes instead of leaking preferences keys or data-layer models.

### Root-level theme state

`MainViewModel` observes settings and converts the Flow to StateFlow. `MainActivity` collects it with lifecycle awareness before applying `AndroidCleanStarterTheme`. Every destination therefore shares the persisted light/dark and dynamic-color configuration.

### Reactive persistence

The Settings ViewModel does not manually force a switch state after an update. It writes through a use case, DataStore emits the changed preferences, the repository maps them, and both Settings and Main ViewModels receive the new values.

### Accessible switch rows

Each labeled row uses `Modifier.toggleable` with `Role.Switch`. The whole row is one interactive semantic control, improving touch target size and making the relationship between label, description, and switch clear to accessibility services.

### Cross-feature use cases

`ClearTasksUseCase` belongs in the domain layer even though Settings invokes it. The Settings feature knows the user action, while the use case keeps Room details and repository calls out of the composable and ViewModel.

### Persistence testing

The local DataStore test uses a temporary on-disk file and a test coroutine scope. The activity-level Compose test verifies the complete production path by recreating the activity after a toggle and reading the persisted semantic state.

## Data Flow

Changing dark mode follows this path:

```text
Settings switch
      ↓
SettingsViewModel
      ↓
UpdateDarkModeUseCase
      ↓
SettingsRepository
      ↓
SettingsPreferencesDataSource
      ↓
DataStore Preferences file
      ↓ Flow emits
SettingsRepository maps AppSettings
      ├────────→ SettingsViewModel updates switch
      └────────→ MainViewModel updates root theme
```

Clearing task data uses the existing Room path:

```text
Clear confirmation
      ↓
SettingsViewModel
      ↓
ClearTasksUseCase
      ↓
TaskRepository
      ↓
Room clears tasks
      ↓
Tasks Flow emits empty list
```

## Important Files Added

| File | Why it exists |
| --- | --- |
| `domain/model/AppSettings.kt` | Defines theme preferences without DataStore details. |
| `domain/repository/SettingsRepository.kt` | Defines the settings operations available to use cases. |
| `core/datastore/SettingsDataStore.kt` | Names and qualifies the preferences store. |
| `data/settings/local/SettingsPreferences.kt` | Represents stored preference values, including first launch. |
| `data/settings/local/SettingsPreferencesDataSource.kt` | Defines and implements the DataStore boundary. |
| `data/settings/repository/SettingsRepositoryImpl.kt` | Maps persistence values to domain settings. |
| `di/DataStoreModule.kt` | Provides and binds singleton DataStore dependencies. |
| `domain/usecase/ObserveSettingsUseCase.kt` | Exposes reactive domain settings. |
| `domain/usecase/UpdateDarkModeUseCase.kt` | Expresses the dark-mode update action. |
| `domain/usecase/UpdateDynamicColorUseCase.kt` | Expresses the dynamic-color update action. |
| `domain/usecase/ClearTasksUseCase.kt` | Expresses clear-local-task-data behavior. |
| `MainViewModel.kt` | Supplies persisted settings to the root theme. |
| `feature/settings/SettingsViewModel.kt` | Owns Settings state and actions. |
| `feature/settings/SettingsScreen.kt` | Renders the stateless settings surface and route integration. |
| `DataStoreSettingsPreferencesDataSourceTest.kt` | Verifies real DataStore persistence behavior. |
| `SettingsPersistenceTest.kt` | Verifies theme selection survives activity recreation. |

## Important Classes Added

### `AppSettings`

The domain representation of app-wide theme choices. It remains independent of preference keys and Android persistence APIs.

### `SettingsPreferencesDataSource`

The data-source contract for stored preference values. It belongs in the data layer because persistence shape and first-launch storage are implementation concerns.

### `DataStoreSettingsPreferencesDataSource`

The real key/value persistence implementation. It owns keys, defaults, update transactions, and read-error recovery.

### `SettingsRepositoryImpl`

The adapter between preferences and the domain contract. It prevents DataStore types from appearing in use cases or ViewModels.

### `SettingsViewModel`

The screen state owner. It observes settings, delegates changes to use cases, coordinates data clearing, and emits snackbar effects without directly accessing DataStore or Room.

### `MainViewModel`

The app-level state owner for theme preferences. Its wider scope is appropriate because the Material theme wraps every navigation destination.

## Folder Structure Changes

```text
com.example.androidcleanstarter/
├── MainViewModel.kt
├── core/datastore/
├── data/settings/
│   ├── local/
│   └── repository/
├── domain/
│   ├── model/AppSettings.kt
│   ├── repository/SettingsRepository.kt
│   └── usecase/
├── feature/settings/
└── di/DataStoreModule.kt

app/src/test/.../
├── data/settings/
└── feature/settings/

app/src/androidTest/.../
└── feature/settings/
```

## Interview Notes

Questions related to this phase commonly include:

- Why prefer DataStore over SharedPreferences?
- When should you choose Room instead of DataStore?
- How are DataStore updates transactional?
- Why catch IOException but rethrow other Flow failures?
- Why inject a DataStore instance instead of creating it in a composable?
- Why qualify `DataStore<Preferences>` in Hilt?
- How does a persisted preference update the root Compose theme?
- Why use a root ViewModel for app-wide state?
- What does `stateIn` do, and why use `SharingStarted.WhileSubscribed`?
- Why should switch rows use `toggleable` and a semantic role?
- How would you test DataStore without an Android device?
- How can an activity-recreation test prove persistence?
- How would Preferences DataStore differ from Proto DataStore?

## Learning Checklist

- ✅ Understand DataStore Preferences
- ✅ Understand DataStore vs Room responsibilities
- ✅ Understand preference keys and defaults
- ✅ Understand transactional `edit` updates
- ✅ Understand DataStore Flow error handling
- ✅ Understand persistence data-source abstraction
- ✅ Understand Hilt qualifiers for generic types
- ✅ Understand settings repository mapping
- ✅ Understand app-level StateFlow and theming
- ✅ Understand reactive switch updates
- ✅ Understand accessible `toggleable` semantics
- ✅ Understand clearing Room data through a use case
- ✅ Understand temporary-file DataStore tests
- ✅ Understand activity-recreation persistence tests

## Future Improvements

- Phase 6 completes the professional README, architecture and testing guides, template-usage guide, roadmap, and screenshot guide.
- Phase 6 adds contribution, conduct, security, changelog, license, GitHub templates, and Android CI files.
- A future onboarding feature can consume and complete the prepared first-launch preference.
- Proto DataStore can replace Preferences DataStore if settings grow into a strongly typed schema.
- Theme options could evolve from a Boolean into System, Light, and Dark modes.
- The About version can later read generated build metadata when release/version automation is introduced.
