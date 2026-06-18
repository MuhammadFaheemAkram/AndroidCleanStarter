# Phase 4 Summary — Add Task Feature

## Phase Goal

Phase 4 completes the task-creation workflow. It solves a different presentation problem from Phase 3: collecting mutable form input, validating it, saving asynchronously, reporting recoverable failures, and navigating exactly once after success.

This phase adds a second feature screen while preserving the same dependency direction. The Add Task UI talks to `AddTaskViewModel`, the ViewModel calls `AddTaskUseCase`, and the use case depends on `TaskRepository`. Successful persistence updates Room, so the existing Tasks Flow displays the new task without manual list synchronization.

## What Was Implemented

### Screen and features added

- Added a floating action button to the Tasks screen.
- Added a real Add Task destination outside bottom navigation.
- Added title and multiline description fields.
- Added title-required validation.
- Added save progress and duplicate-submit protection.
- Added automatic navigation back after a successful save.
- Added snackbar feedback when persistence fails.
- Added a contextual top app bar with a back button.

### Architecture layers added

- `AddTaskUseCase` and typed `AddTaskResult` domain validation.
- `AddTaskViewModel` for form state, save coordination, and transient effects.
- Immutable `AddTaskUiState` for persistent screen state.
- Sealed `AddTaskEffect` for navigation and snackbar events.
- `AddTaskRoute` for ViewModel/effect integration.
- Stateless `AddTaskScreen` for form rendering.

### Reusable components added

- `StarterButton` with disabled/loading behavior.
- `StarterTextField` with reusable supporting error text.
- `StarterTopBar` with optional back navigation.

### Navigation changes

- Registered `AppRoute.AddTask` in the Navigation Compose graph.
- Connected the Tasks FAB to the Add Task destination.
- Hid bottom navigation while Add Task is active.
- Changed the top bar title to “Add task” and exposed a back action.
- Consumed `NavigateBack` only at the route/navigation boundary.

### Tests added

- Two `AddTaskUseCase` tests for blank-title rejection and normalized saving.
- Three `AddTaskViewModel` tests for validation, success navigation, and failure snackbar effects.
- A Compose test for Add Task validation rendering.
- A Compose test for the Tasks empty state and Add Task action.
- An end-to-end activity test that opens Add Task, enters a unique title, saves it through the real repository and Room database, navigates back, and observes the new card.

## Android Concepts Demonstrated

### Form state in MVVM

The ViewModel owns title, description, validation error, and saving status. Text fields emit value changes upward; they do not contain validation or persistence logic. This makes form behavior testable without rendering Compose.

### Validation in a use case

`AddTaskUseCase` trims input and rejects a blank normalized title before calling the repository. It returns `AddTaskResult.EmptyTitle` instead of an Android resource string, keeping the domain layer independent from presentation and localization details.

### Persistent state vs one-time effects

`AddTaskUiState` describes values that should still be true after recomposition, such as the current title or validation error. `AddTaskEffect.NavigateBack` and `ShowSnackbar` represent events that should be consumed once. Keeping navigation out of StateFlow prevents it from replaying after lifecycle recreation.

### Channel-backed effects

The ViewModel sends effects through a buffered `Channel`, exposed as a read-only Flow. Buffering prevents a fast save completion from losing an event before the route collector is ready. `LaunchedEffect` collects those events while the route is composed.

### Navigation Compose

Add Task is a child destination, not a top-level bottom-navigation item. The app shell derives its title, back arrow, and bottom-bar visibility from the current destination. Feature screens receive callbacks instead of holding a `NavController`.

### Repository as source-of-truth boundary

Saving calls `TaskRepository.addTask`, which inserts a new Room entity. No navigation result or manual list mutation is passed back. The Tasks observer receives Room’s new emission and naturally updates its StateFlow.

### Save progress and re-entry protection

`isSaving` disables the shared button and displays progress. `saveTask()` returns immediately if a save is already active, preventing rapid taps from creating duplicate writes.

### Compose UI testing

Isolated screen tests render stateless composables with explicit state, making loading and validation presentation deterministic. The activity-level test verifies the production Hilt, navigation, ViewModel, repository, Room, and Compose integration path together.

## Data Flow

Submitting valid input follows this path:

```text
User taps Save
      ↓
AddTaskScreen callback
      ↓
AddTaskViewModel.saveTask()
      ↓
AddTaskUseCase validates and normalizes
      ↓
TaskRepository.addTask()
      ↓
Room inserts TaskEntity
      ├──────────────→ Room Flow emits to TasksViewModel
      ↓
NavigateBack effect
      ↓
AddTaskRoute pops navigation
      ↓
Tasks screen shows newly emitted task
```

Invalid input stops before persistence:

```text
Blank title
    ↓
AddTaskUseCase
    ↓ EmptyTitle
AddTaskViewModel updates titleError
    ↓
Compose displays supporting error text
```

## Important Files Added

| File | Why it exists |
| --- | --- |
| `domain/usecase/AddTaskUseCase.kt` | Validates, normalizes, and delegates task creation. |
| `feature/addtask/AddTaskUiState.kt` | Holds persistent form and save state. |
| `feature/addtask/AddTaskEffect.kt` | Defines navigation and snackbar events. |
| `feature/addtask/AddTaskViewModel.kt` | Coordinates input, validation, persistence, and effects. |
| `feature/addtask/AddTaskScreen.kt` | Contains the route integration and stateless form UI. |
| `core/designsystem/component/StarterButton.kt` | Standardizes button/loading behavior. |
| `core/designsystem/component/StarterTextField.kt` | Standardizes text fields and error presentation. |
| `core/designsystem/component/StarterTopBar.kt` | Standardizes titles and optional back navigation. |
| `AddTaskUseCaseTest.kt` | Verifies domain validation and normalization. |
| `AddTaskViewModelTest.kt` | Verifies form state and one-time effects. |
| `AddTaskScreenTest.kt` | Verifies validation rendering. |
| `AddTaskNavigationTest.kt` | Verifies the production save/navigation/data workflow. |
| `TasksScreenTest.kt` | Verifies the empty state and FAB. |

## Important Classes Added

### `AddTaskUseCase`

The business action for creating a task. It belongs in the domain layer because title validity and normalized input are business rules that should remain consistent across possible presentation surfaces.

### `AddTaskViewModel`

The form state owner. It belongs in the Add Task feature because its state and effects are specific to this screen, while repository access remains behind the use case.

### `AddTaskUiState`

An immutable form snapshot. Keeping values together makes transitions—editing, validation failure, saving, and completion—explicit.

### `AddTaskEffect`

A sealed effect hierarchy. The compiler requires consumers to handle both navigation and snackbar cases, and future effect types can be added without magic strings or booleans.

### `AddTaskRoute`

The Android integration boundary. It obtains the Hilt ViewModel, collects StateFlow with lifecycle awareness, consumes effects, and delegates rendering to `AddTaskScreen`.

## Folder Structure Changes

```text
com.example.androidcleanstarter/
├── core/designsystem/component/
│   ├── StarterButton.kt
│   ├── StarterTextField.kt
│   └── StarterTopBar.kt
├── domain/usecase/
│   └── AddTaskUseCase.kt
└── feature/addtask/
    ├── AddTaskEffect.kt
    ├── AddTaskScreen.kt
    ├── AddTaskUiState.kt
    └── AddTaskViewModel.kt

app/src/test/.../
├── domain/usecase/AddTaskUseCaseTest.kt
└── feature/addtask/AddTaskViewModelTest.kt

app/src/androidTest/.../
├── feature/addtask/
└── feature/tasks/
```

## Interview Notes

Questions related to this phase commonly include:

- Where should form validation live?
- Why return a typed validation result instead of a user-facing string from the domain layer?
- What is the difference between UI state and a UI effect?
- Why can navigation stored in StateFlow execute twice?
- When would you use Channel, SharedFlow, or StateFlow?
- Why should a feature composable receive navigation callbacks instead of a NavController?
- How do you prevent duplicate save operations?
- How does the Tasks screen update without a navigation result?
- What is the difference between an isolated Compose test and an activity-level test?
- What does `createAndroidComposeRule` add over `createComposeRule`?
- How do you test a one-time Flow effect?
- Why should input normalization happen before the repository call?

## Learning Checklist

- ✅ Understand form state ownership
- ✅ Understand use-case validation
- ✅ Understand typed domain results
- ✅ Understand StateFlow state vs one-time effects
- ✅ Understand Channel-backed event delivery
- ✅ Understand `LaunchedEffect` event collection
- ✅ Understand navigation callbacks and route boundaries
- ✅ Understand non-top-level destinations
- ✅ Understand save progress and duplicate-submit prevention
- ✅ Understand reusable Material 3 form components
- ✅ Understand isolated Compose UI tests
- ✅ Understand end-to-end Compose activity tests
- ✅ Understand Room-driven list updates after creation

## Future Improvements

- Phase 5 adds DataStore-backed dark-mode and dynamic-color settings.
- Phase 5 adds Settings use cases, ViewModel, screen state, and tests.
- Phase 5 lets persisted settings drive the app-level Material 3 theme.
- Additional validation rules could cap title/description lengths or reject duplicate titles.
- A future effect abstraction could standardize snackbar messages across features.
- Accessibility tests can expand coverage for text-field errors, button progress, and focus movement.
