# Phase 3 Summary — Tasks Feature

## Phase Goal

Phase 3 connects the data foundation to a real user interface. It solves the presentation-layer problem: turning a continuous domain-data stream and asynchronous user actions into one predictable UI state that Compose can render.

This phase completes the Tasks read/update/delete vertical slice. The UI talks to `TasksViewModel`, the ViewModel calls small use cases, and use cases depend on the repository contract. Room remains the observable source of truth established in Phase 2.

Creating a brand-new task is intentionally reserved for Phase 4 so validation and one-time navigation effects can be introduced without crowding this phase.

## What Was Implemented

### Screen and features added

- Replaced the Tasks placeholder with a real task list.
- Added initial loading, empty, error, and content states.
- Added Material 3 pull-to-refresh.
- Added task completion checkboxes.
- Added delete actions with a reusable confirmation dialog.
- Displayed each task’s title, description, completion status, and formatted creation date.
- Preserved cached tasks while showing a recoverable refresh error.

### Architecture layers added

- Four focused task use cases: observe, refresh, toggle completion, and delete.
- `TasksViewModel` as the presentation-state owner.
- Immutable `TasksUiState` and task-specific `TaskUiModel`.
- A feature mapper from domain `Task` to display-ready `TaskUiModel`.
- A stateful route composable and stateless screen/content composables.
- Reusable design-system components for loading, empty, error, task cards, and confirmation dialogs.

### Dependencies added

- Lifecycle Runtime Compose for `collectAsStateWithLifecycle`.
- Lifecycle ViewModel Compose for Compose/ViewModel integration.
- Hilt Lifecycle ViewModel Compose for `hiltViewModel()`.
- Coroutines Test for deterministic ViewModel and use-case tests.

### Tests added

- Two toggle-use-case tests covering both directions.
- One delete-use-case delegation test.
- One observe-use-case Flow test.
- Three `TasksViewModel` tests covering successful load, completion update, and refresh failure.
- A shared fake repository and Main dispatcher rule for fast local tests.

## Android Concepts Demonstrated

### MVVM

The Compose screen is the View, `TasksViewModel` owns presentation state, and domain/repository models form the data side. The View sends function calls such as `refresh()` and `toggleTask(id)` instead of mutating state itself.

### ViewModel

`TasksViewModel` survives normal configuration changes and owns all task-screen business interactions. It launches asynchronous work in `viewModelScope`, whose jobs are automatically cancelled when the ViewModel is cleared.

### StateFlow

The ViewModel owns a private `MutableStateFlow` and exposes only `asStateFlow()`. Consumers can observe the state but cannot mutate it. Every state update uses immutable `copy`, making transitions explicit and testable.

### Lifecycle-aware collection

`collectAsStateWithLifecycle()` collects the StateFlow only while the UI lifecycle is active enough to display updates. This avoids unnecessary collection while the screen is stopped and is preferred over directly collecting a Flow in a composable.

### Use-case layer

Each use case represents one application action. `ToggleTaskCompletionUseCase`, for example, contains the rule that the new value is the inverse of the current value. ViewModels coordinate use cases but do not know Room or API details.

### UI models

`TaskUiModel` contains display-ready data, including a formatted date. This keeps date formatting and presentation details out of the domain model and composable rendering logic.

### Stateless composables

`TasksScreen` receives state and callbacks. It does not reach into Room, repositories, or the ViewModel. `TasksRoute` performs Android integration by obtaining the Hilt ViewModel and collecting its state. Only the short-lived delete-dialog selection is kept as saveable route UI state.

### Pull to refresh

Pulling invokes `viewModel.refresh()`, which exposes `isRefreshing` while the repository fetches remote data. The repository writes results to Room, Room emits a new Flow value, and the ViewModel updates the task list.

### Error handling

The ViewModel converts exceptions into a stable `errorMessage` value and always clears loading indicators. An error with no tasks displays a full error state; an error with cached tasks displays a retry block without discarding useful content.

### Unit testing coroutines and Flow

The Main dispatcher rule replaces `Dispatchers.Main` during local tests. The fake repository uses `MutableStateFlow` to model source-of-truth updates without Android or Room. This keeps ViewModel tests fast while Phase 2’s instrumentation tests continue to verify the real DAO.

## Data Flow

Initial load and observation follow this path:

```text
TasksScreen
    ↑ immutable TasksUiState
TasksViewModel
    ↓                 ↑ Flow<List<Task>>
RefreshTasksUseCase   ObserveTasksUseCase
    ↓                 ↑
TaskRepository
    ↓ API refresh     ↑ Room observation
Fake API ──write──> Room
```

A completion action follows a shorter mutation loop:

```text
Checkbox tap
    ↓
TasksViewModel.toggleTask(id)
    ↓
ToggleTaskCompletionUseCase
    ↓
TaskRepository → Room update
                    ↓
              Room Flow emits
                    ↓
        ViewModel maps new UI state
                    ↓
              Compose recomposes
```

The UI never changes a task optimistically. It renders the authoritative value emitted after Room is updated.

## Important Files Added

| File | Why it exists |
| --- | --- |
| `domain/usecase/ObserveTasksUseCase.kt` | Exposes the task stream to presentation code. |
| `domain/usecase/RefreshTasksUseCase.kt` | Expresses the remote-refresh action. |
| `domain/usecase/ToggleTaskCompletionUseCase.kt` | Owns the completion inversion rule. |
| `domain/usecase/DeleteTaskUseCase.kt` | Expresses deletion without exposing repository details. |
| `feature/tasks/TasksUiState.kt` | Defines every value needed to render the screen. |
| `feature/tasks/TaskUiModel.kt` | Defines display-ready task data and mapping. |
| `feature/tasks/TasksViewModel.kt` | Coordinates observation, refresh, mutation, and UI state. |
| `feature/tasks/TasksScreen.kt` | Renders task states and sends callbacks upward. |
| `core/designsystem/component/TaskCard.kt` | Provides reusable task presentation and actions. |
| `core/designsystem/component/StarterLoadingState.kt` | Provides a consistent loading state. |
| `core/designsystem/component/StarterEmptyState.kt` | Provides a consistent empty state. |
| `core/designsystem/component/StarterErrorState.kt` | Provides retryable error presentation. |
| `core/designsystem/component/ConfirmationDialog.kt` | Provides reusable destructive-action confirmation. |
| `core/testing/FakeTaskRepository.kt` | Simulates repository behavior in local tests. |
| `core/testing/MainDispatcherRule.kt` | Replaces the Android Main dispatcher during tests. |
| `TasksViewModelTest.kt` | Verifies presentation-state transitions. |

## Important Classes Added

### `TasksViewModel`

The screen-level state owner. It belongs in the feature presentation layer because its state shape and events are specific to the Tasks UI. It depends only on use cases.

### `TasksUiState`

An immutable snapshot containing loading flags, task UI models, and an optional error. A single state object prevents separate observable values from drifting into contradictory combinations.

### `TaskUiModel`

The presentation representation of a task. It keeps display formatting separate from the domain model and makes `TaskCard` inputs straightforward.

### Task use cases

These small classes form an explicit boundary between presentation and repository operations. Even when a use case is currently a thin delegate, it provides a stable home for future business rules and is independently testable.

### Design-system state components

Loading, empty, error, task-card, and confirmation components belong in `core/designsystem` because they express reusable visual patterns and do not depend on a ViewModel or feature model.

## Folder Structure Changes

```text
com.example.androidcleanstarter/
├── core/designsystem/component/
├── domain/usecase/
└── feature/tasks/
    ├── TaskUiModel.kt
    ├── TasksScreen.kt
    ├── TasksUiState.kt
    └── TasksViewModel.kt

app/src/test/java/com/example/androidcleanstarter/
├── core/testing/
├── domain/usecase/
└── feature/tasks/
```

## Interview Notes

Questions related to this phase commonly include:

- What responsibilities belong in a ViewModel?
- Why expose `StateFlow` instead of `MutableStateFlow`?
- Why use StateFlow instead of LiveData?
- What is the difference between state and a one-time effect?
- Why use `collectAsStateWithLifecycle()`?
- What does `viewModelScope` do?
- Why keep composables stateless?
- When is a use case worthwhile if it only delegates?
- Why have a UI model in addition to a domain model?
- How should cached data and refresh errors be displayed together?
- Why use stable keys in a `LazyColumn`?
- How do you test a ViewModel that uses `Dispatchers.Main`?
- What is the difference between a fake and a mock?
- How does Room Flow cause Compose recomposition?

## Learning Checklist

- ✅ Understand MVVM responsibilities
- ✅ Understand ViewModel lifecycle and `viewModelScope`
- ✅ Understand mutable vs immutable StateFlow
- ✅ Understand lifecycle-aware state collection
- ✅ Understand immutable UI state classes
- ✅ Understand domain-to-UI model mapping
- ✅ Understand stateless screen composables
- ✅ Understand route vs screen composables
- ✅ Understand pull-to-refresh state
- ✅ Understand loading, empty, content, and error states
- ✅ Understand use-case isolation
- ✅ Understand coroutine ViewModel testing
- ✅ Understand fake repositories in unit tests
- ✅ Understand Flow emission testing

## Future Improvements

- Phase 4 adds `AddTaskUseCase`, input validation, `AddTaskViewModel`, and one-time navigation/snackbar effects.
- Phase 4 registers the Add Task destination and adds a floating action button to this Tasks screen.
- Phase 4 adds Compose UI tests for form validation and can extend coverage of Tasks empty-state semantics.
- Phase 5 replaces the Settings placeholder and lets persisted preferences drive the root theme.
- Mutation failures can later use one-time snackbar effects while the current inline error remains useful for refresh failures.
- Date formatting can later be injected behind a formatter abstraction if locale-specific output needs deterministic testing.
