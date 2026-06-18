# Architecture

AndroidCleanStarter uses a pragmatic Clean Architecture-inspired MVVM structure in one application module. Package boundaries teach dependency direction without introducing multi-module build complexity too early.

## Principles

- UI renders immutable state and sends events upward.
- ViewModels coordinate presentation behavior and expose read-only StateFlow.
- Use cases hold individual business actions.
- Domain contracts do not depend on Android, Room, DataStore, or Compose.
- Repositories hide data-source selection and implementation details.
- Each layer owns its model shape and maps at boundaries.
- Room is the observable task source of truth.
- One-time effects are separate from persistent screen state.

## Layers

### Presentation

`feature/` contains route composables, stateless screens, UI models, UI state, effects, and ViewModels.

Route composables perform framework integration:

- Obtain Hilt ViewModels.
- Collect StateFlow with lifecycle awareness.
- Consume effect Flows.
- Invoke navigation callbacks.
- Hold small transient UI state such as a pending confirmation dialog.

Screen composables receive plain state and callbacks. They do not access Room, DataStore, repositories, or navigation controllers.

### Domain

`domain/` contains:

- Framework-free models such as `Task` and `AppSettings`.
- Repository interfaces.
- Use cases for one business action each.

Dependencies point toward this layer. The domain layer does not import Android or data libraries.

### Data

`data/` implements domain repository contracts and owns external model shapes:

- Task DTOs and fake API service.
- Room task entity and DAO.
- Settings preference values and DataStore source.
- Model mappers.
- Repository implementations.

### Core

`core/` contains reusable cross-feature infrastructure:

- Coroutine dispatcher qualifiers.
- Room database entry point.
- DataStore qualifier and filename.
- Material design system.
- Navigation shell and route definitions.

### Dependency injection

`di/` contains Hilt modules grouped by concern:

| Module | Responsibility |
| --- | --- |
| `DatabaseModule` | Room database and task DAO |
| `DataStoreModule` | Qualified preferences store and data source |
| `NetworkModule` | Fake API implementation binding |
| `RepositoryModule` | Domain repository bindings |
| `DispatcherModule` | Qualified I/O dispatcher |

## Dependency direction

```text
Presentation ──depends on──> Domain <──implemented by── Data
      │                                            │
      └──────── uses reusable Core UI              └── uses Core storage setup

Android/Compose/Room/DataStore/Hilt never become domain dependencies.
```

## End-to-end task flow

```text
UI event
  ↓
TasksViewModel
  ↓
Use Case
  ↓
TaskRepository (domain interface)
  ↓
TaskRepositoryImpl
  ├── TaskApiService → TaskDto
  └── TaskDao → TaskEntity
                     ↓ Room Flow
                  Domain Task
                     ↓ mapper
                  TaskUiModel
                     ↓
                TasksUiState
                     ↓
                 Compose UI
```

Refresh writes fake remote results to Room. The UI never observes the API response directly; it observes Room through the repository.

## Models and mappings

| Model | Layer | Purpose |
| --- | --- | --- |
| `TaskDto` | Data/remote | API transport shape |
| `TaskEntity` | Data/local | SQLite table shape and Room annotations |
| `Task` | Domain | Business representation |
| `TaskUiModel` | Presentation | Display-ready task, including formatted date |
| `SettingsPreferences` | Data/local | Stored settings, including first launch |
| `AppSettings` | Domain | Theme choices used by the app |

Separate types prevent a server response or database migration from silently changing business and UI contracts.

## MVVM and UI state

ViewModels own a private `MutableStateFlow` and expose `asStateFlow()` or an explicitly typed `StateFlow`. UI state is an immutable data class updated with `copy`.

Examples:

- `TasksUiState` represents loading, refreshing, tasks, and error.
- `AddTaskUiState` represents form values, validation, and save progress.
- `SettingsUiState` represents loading, preferences, and clear-data progress.

Composable functions call ViewModel methods through callbacks. Business rules stay outside the composable tree.

## StateFlow and lifecycle

StateFlow always has a current value and replays it to a new collector. Route composables use `collectAsStateWithLifecycle()` so collection pauses when the screen lifecycle is not active enough to display updates.

`MainViewModel` converts the settings Flow to StateFlow with `stateIn`. Its state wraps the entire app theme, so every destination responds to persisted preference updates.

## One-time effects

Navigation and snackbars are events, not durable state. Add Task and Settings ViewModels send sealed effects through buffered Channels exposed as Flow:

```text
ViewModel sends effect → Route collects in LaunchedEffect → Route performs UI action
```

Keeping effects outside StateFlow avoids replaying navigation after recomposition or activity recreation.

## Repository pattern

Presentation and use cases depend on repository interfaces declared in `domain/repository`. Implementations in `data/` decide how to use Room, DataStore, or the API.

Benefits:

- Data libraries do not leak into features.
- Fakes replace implementations in unit tests.
- A real Retrofit service can replace the fake API behind the same boundary.
- Data-source coordination has one home.

## Room

Room stores tasks and emits a Flow from `TaskDao.observeTasks()`. The schema is exported under `app/schemas` for migration history and future migration tests.

The database version must increase whenever the schema changes. Production changes should add explicit migrations instead of destructive fallback.

## DataStore

Preferences DataStore stores dark mode, dynamic color, and first-launch values. The DataStore instance is a qualified singleton provided by Hilt. The data source catches recoverable IO read failures, emits defaults, and rethrows unexpected failures.

Room and DataStore have distinct jobs: Room stores structured task collections; DataStore stores a small preference set.

## Navigation

`AppRoute` centralizes route strings. Tasks and Settings are top-level destinations with bottom navigation. Add Task is a child destination with a back arrow and no bottom bar.

Feature screens receive navigation callbacks. They do not own a `NavController`, which keeps them reusable and testable.

## Adding a feature

Follow the dependency direction:

1. Add or reuse domain models and repository contracts.
2. Add use cases.
3. Implement data sources, mappers, and repositories if needed.
4. Bind implementations in Hilt.
5. Add feature UI state, ViewModel, route, and stateless screen.
6. Register the route at the app navigation boundary.
7. Add unit and UI tests.

See `TEMPLATE_USAGE.md` for a detailed walkthrough.
