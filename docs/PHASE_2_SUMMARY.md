# Phase 2 Summary — Core Data Layer

## Phase Goal

Phase 2 builds the data foundation behind the Tasks sample feature. It solves two common application problems: persisting data locally and isolating the rest of the app from the details of where that data comes from.

This phase spans the domain and data layers. The domain layer defines what a task is and what operations the app supports. The data layer implements those operations with Room and a fake remote API. Hilt connects interfaces to implementations without making callers construct the object graph themselves.

The Tasks UI is still a placeholder. Connecting this data stream to a ViewModel belongs to Phase 3, where StateFlow and screen state can be learned as one focused topic.

## What Was Implemented

### Features added

- A deterministic fake API returns three demo tasks after a simulated network delay.
- Room stores, observes, inserts, updates, deletes, and clears tasks.
- A repository refreshes remote tasks into Room and exposes local tasks as domain models.
- Repository operations support adding a task, changing completion, deleting one task, and clearing all tasks.
- An exported Room version-1 schema records the database contract for future migrations.

### Architecture layers added

- **Domain model:** the framework-free `Task` used by business and presentation code.
- **Domain repository contract:** the operations available to future use cases.
- **Remote data source:** DTOs, demo data, service contract, and fake implementation.
- **Local data source:** Room entity and DAO.
- **Mapper layer:** explicit conversions between DTO, domain, and entity models.
- **Repository implementation:** coordination of remote and local sources.
- **Dependency injection modules:** construction and binding of data-layer dependencies.

### Dependencies added

- Room Runtime 2.8.4 for database behavior.
- Room KTX 2.8.4 for coroutine and Flow support.
- Room Compiler 2.8.4 through KSP for generated DAO/database code.
- Kotlin Coroutines Android 1.11.0 for suspending operations and Flow.

### Configuration changes

- Configured Room’s KSP schema output at `app/schemas`.
- Replaced generated sample tests with four focused DAO instrumentation tests.
- Updated the README to describe the implemented data architecture.

## Android Concepts Demonstrated

### Clean architecture layers

The domain layer has no Room or Android imports. It defines stable app concepts. The data layer depends inward on the domain contract and supplies its implementation. This keeps future business rules independent from SQLite and network libraries.

### Repository pattern

`TaskRepository` is the boundary seen by use cases. `TaskRepositoryImpl` knows how to coordinate the API and DAO. A future real Retrofit service can replace the fake service without changing the domain interface or presentation layer.

### Room

Room adds compile-time verification over SQLite. `TaskEntity` defines the table, `TaskDao` defines valid database operations, and `AppDatabase` is the database entry point. KSP generates the concrete implementation.

### DTO, Entity, and Domain models

- `TaskDto` represents the shape received from a remote service.
- `TaskEntity` represents the shape stored in SQLite.
- `Task` represents the app’s business concept.

Keeping these types separate prevents a server or database schema change from automatically leaking into business and UI code.

### Coroutines

DAO writes and API calls are suspending functions. The repository uses an injected I/O dispatcher for data work. Injecting the dispatcher instead of directly hard-coding it at every call site creates a clear concurrency policy and will simplify unit testing.

### Flow

`TaskDao.observeTasks()` returns a cold `Flow<List<TaskEntity>>`. Room emits a new list when the table changes. The repository maps every emitted entity list into domain tasks, so callers never receive persistence models.

### Hilt dependency injection

Hilt modules provide the Room database, DAO, API implementation, repository implementation, and dispatcher. `@Binds` connects interfaces to injectable implementations; `@Provides` constructs values that require builder APIs.

### Instrumentation testing

The DAO tests use an in-memory Room database on Android. Each test gets an isolated database and verifies behavior against the real SQLite runtime without touching app data on disk.

## Data Flow

Refreshing tasks follows this path:

```text
Future ViewModel / Use Case
          ↓
    TaskRepository
          ↓
  FakeTaskApiService
          ↓
       TaskDto
          ↓ mapper
     Domain Task
          ↓ mapper
     TaskEntity
          ↓
      Room / DAO
```

Observing tasks flows back from the local source:

```text
Room table change
       ↓
Flow<List<TaskEntity>>
       ↓ mapper
Flow<List<Task>>
       ↓
Future Use Case / ViewModel / UI
```

Room is the observable source of truth. A refresh writes remote results to Room; UI code will observe Room instead of juggling separate local and remote lists.

## Important Files Added

| File | Why it exists |
| --- | --- |
| `domain/model/Task.kt` | Defines the framework-free business model. |
| `domain/repository/TaskRepository.kt` | Defines task operations without exposing data-source details. |
| `data/task/remote/TaskDto.kt` | Models remote task data. |
| `data/task/remote/TaskApiService.kt` | Defines the Retrofit-style service boundary. |
| `data/task/remote/FakeTaskApiService.kt` | Simulates network latency and optional failure. |
| `data/task/remote/DemoTaskData.kt` | Supplies deterministic sample data. |
| `data/task/local/TaskEntity.kt` | Defines the Room `tasks` table. |
| `data/task/local/TaskDao.kt` | Defines observable CRUD database operations. |
| `core/database/AppDatabase.kt` | Registers entities and exposes DAOs. |
| `data/task/mapper/TaskMappers.kt` | Converts models at layer boundaries. |
| `data/task/repository/TaskRepositoryImpl.kt` | Coordinates API, mapping, and persistence. |
| `di/DatabaseModule.kt` | Provides the singleton database and DAO. |
| `di/NetworkModule.kt` | Binds the fake API to its interface. |
| `di/RepositoryModule.kt` | Binds the repository implementation to the domain contract. |
| `di/DispatcherModule.kt` | Supplies a qualified I/O coroutine dispatcher. |
| `app/schemas/.../1.json` | Records the Room version-1 schema. |
| `TaskDaoTest.kt` | Verifies DAO CRUD operations with in-memory Room. |

## Important Classes Added

### `Task`

The canonical business representation of a task. It belongs in the domain layer because business rules and use cases should operate without knowing how data is transported or stored.

### `TaskDto`

The remote representation. It belongs in `data/task/remote` because API contracts are external details and can evolve independently.

### `TaskEntity`

The persistent representation. Its Room annotations make it a data-layer implementation detail rather than a type that UI or domain code should consume.

### `TaskDao`

The database access boundary. Queries live here so SQL is centralized and verified by Room at compile time.

### `AppDatabase`

The Room database definition. It owns the database version, entity list, schema export, and DAO accessors.

### `TaskRepositoryImpl`

The implementation of the domain contract. It refreshes API data into Room, maps Room emissions to domain models, and delegates task mutations to the DAO.

### Hilt modules

Each module groups bindings by concern. This avoids one oversized dependency module and makes replacements—such as swapping the fake API for Retrofit—easy to locate.

## Folder Structure Changes

```text
com.example.androidcleanstarter/
├── core/
│   ├── common/dispatcher/
│   └── database/
├── data/task/
│   ├── local/
│   ├── mapper/
│   ├── remote/
│   └── repository/
├── domain/
│   ├── model/
│   └── repository/
└── di/

app/
├── schemas/
└── src/androidTest/.../data/task/local/
```

## Interview Notes

Questions related to this phase commonly include:

- Why use the repository pattern?
- Why should the domain layer avoid Android framework dependencies?
- What is the difference between a DTO, entity, and domain model?
- Why not expose a Room entity directly to the UI?
- How does Room turn a table change into a Flow emission?
- What is the difference between `@Insert`, `@Update`, and `@Query`?
- Why export Room schemas, and how are they used for migration testing?
- When should a function be `suspend` instead of returning `Flow`?
- Why inject a coroutine dispatcher?
- What is the difference between Hilt `@Binds` and `@Provides`?
- Why should an Android database usually be a singleton?
- What makes an instrumentation test different from a local JVM test?

## Learning Checklist

- ✅ Understand the repository pattern
- ✅ Understand domain-layer independence
- ✅ Understand DTO vs Entity vs Domain model
- ✅ Understand Room entities, DAOs, and databases
- ✅ Understand observable Room queries with Flow
- ✅ Understand suspending database operations
- ✅ Understand model mapper functions
- ✅ Understand Hilt `@Binds` and `@Provides`
- ✅ Understand qualified coroutine dispatchers
- ✅ Understand in-memory Room testing
- ✅ Understand why Room schemas are versioned

## Future Improvements

- Phase 3 adds task use cases and a ViewModel that turns repository Flow emissions into immutable StateFlow UI state.
- Phase 3 adds refresh, completion, and deletion behavior to the real Tasks screen.
- Phase 4 adds validation before `TaskRepository.addTask` is called and introduces one-time UI effects.
- A real network implementation can later replace `FakeTaskApiService` while preserving `TaskApiService` and the repository contract.
- Future database versions should add explicit Room migrations and migration tests using the exported schema.
- Time and ID generation can be abstracted if tests later need deterministic values for newly created tasks.
