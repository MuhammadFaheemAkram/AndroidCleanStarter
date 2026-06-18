# Template Usage

This guide turns AndroidCleanStarter into a new application while preserving its architectural boundaries.

## Clone or create from the template

If the repository is configured as a GitHub template, select **Use this template**. Otherwise:

```bash
git clone <repository-url> MyNewApp
cd MyNewApp
git remote remove origin
```

Create a new remote when ready and make an initial product-specific commit.

## Rename the project

### Project and application names

1. Change `rootProject.name` in `settings.gradle.kts`.
2. Change `app_name` in `app/src/main/res/values/strings.xml`.
3. Rename `AndroidCleanStarterApp`, `AndroidCleanStarterTheme`, and related visible symbols with IDE refactoring.
4. Replace launcher icons and project documentation.

### Package and application ID

Suppose the new package is `com.yourcompany.yourapp`.

1. Change `namespace` in `app/build.gradle.kts`.
2. Change `applicationId` in `app/build.gradle.kts`.
3. In Android Studio, disable **Compact Middle Packages** in the Project pane.
4. Use **Refactor → Rename** on each package segment rather than moving files manually.
5. Update package declarations in both `src/test` and `src/androidTest` if the IDE does not include them.
6. Search for the old identifier:

```bash
rg "com\.example\.androidcleanstarter|AndroidCleanStarter"
```

7. Rebuild and run all tests.

Do not edit generated `build/` sources. Room schema JSON paths include the database class name; a renamed database will generate a new schema directory. Review whether to preserve or replace the starter schema history.

## Remove or adapt the sample feature

The Tasks feature is a working reference slice. You can:

- Keep it and rename its domain language.
- Copy its structure for a new feature, then remove it.
- Leave it temporarily as an architecture example while building product features.

Remove a feature from the outside inward: navigation, UI, use cases, repository API, data implementation, Hilt bindings, then tests. Compile after each boundary change.

## Add a new feature

Example: a Notes feature.

### 1. Define domain behavior

Add:

```text
domain/model/Note.kt
domain/repository/NoteRepository.kt
domain/usecase/ObserveNotesUseCase.kt
domain/usecase/AddNoteUseCase.kt
```

Domain code should not import Android, Room, Retrofit, or Compose.

### 2. Add data models and sources

Create only the sources the feature needs:

```text
data/note/local/NoteEntity.kt
data/note/local/NoteDao.kt
data/note/remote/NoteDto.kt
data/note/mapper/NoteMappers.kt
data/note/repository/NoteRepositoryImpl.kt
```

Register new Room entities and DAOs in `AppDatabase`. Increase the database version and add a migration for any released schema.

### 3. Bind dependencies

- Provide the DAO in `DatabaseModule`.
- Bind the repository in `RepositoryModule`.
- Bind/provide remote services in `NetworkModule`.

### 4. Add presentation

```text
feature/notes/NotesUiState.kt
feature/notes/NoteUiModel.kt
feature/notes/NotesViewModel.kt
feature/notes/NotesScreen.kt
```

Keep the screen stateless. Let the route obtain the ViewModel, collect StateFlow, and handle effects/navigation callbacks.

### 5. Register navigation

Add a route to `AppRoute`, register it in `StarterApp`, and decide whether it is top-level or a child destination.

### 6. Test the slice

- Use-case rules.
- Repository mapping/coordination.
- ViewModel state and effects.
- Stateless screen behavior.
- One end-to-end path only when it adds meaningful confidence.

## Add a repository

1. Declare the interface in `domain/repository`.
2. Express domain models and return types only.
3. Implement it under `data/<area>/repository`.
4. Inject data sources and dispatchers into the implementation.
5. Map external models before returning.
6. Bind implementation to interface in `RepositoryModule`.
7. Test the implementation with fake data sources.

Avoid making repository interfaces mirror a specific library API. The interface should describe app capabilities.

## Add a use case

Use a small injectable class:

```kotlin
class ArchiveNoteUseCase @Inject constructor(
    private val repository: NoteRepository,
) {
    suspend operator fun invoke(noteId: String) {
        repository.archiveNote(noteId)
    }
}
```

Use cases are appropriate for business rules, cross-repository coordination, and stable presentation-to-domain boundaries. Test rules here rather than through Compose.

## Add a screen

Separate route integration from rendering:

```kotlin
@Composable
fun NotesRoute(
    onOpenNote: (String) -> Unit,
    viewModel: NotesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    NotesScreen(
        state = state,
        onNoteClick = onOpenNote,
    )
}

@Composable
fun NotesScreen(
    state: NotesUiState,
    onNoteClick: (String) -> Unit,
) {
    // Render state only.
}
```

Route functions may collect effects and own tiny transient UI state. Screen functions should remain previewable and easy to render in Compose tests.

## Replace the fake API with Retrofit

Retrofit is intentionally not included because the starter has no real endpoint.

1. Add Retrofit, a converter, and optionally an OkHttp logging interceptor to the Version Catalog.
2. Keep `TaskDto` as the transport model, adding serialization annotations if required.
3. Convert `TaskApiService` to Retrofit annotations, for example:

```kotlin
interface TaskApiService {
    @GET("tasks")
    suspend fun getTasks(): List<TaskDto>
}
```

4. Provide `OkHttpClient`, `Retrofit`, and `TaskApiService` in `NetworkModule`.
5. Remove the binding to `FakeTaskApiService` or keep it in a demo build variant.
6. Add base-URL configuration outside source control when environment-specific.
7. Map HTTP/network failures into app-level error types if the product needs differentiated UI.
8. Add service and repository tests using a mock web server.

The ViewModel, use cases, and repository interface should not change simply because Retrofit replaces the fake implementation.

## Add a preference

1. Add a key and default in `DataStoreSettingsPreferencesDataSource`.
2. Add the value to `SettingsPreferences`.
3. Decide whether it belongs in domain `AppSettings`.
4. Add repository methods and use cases.
5. Add ViewModel state and UI.
6. Test defaults, update, Flow emission, and recreation behavior when relevant.

If settings grow substantially, consider Proto DataStore for a typed schema.

## Final rename checklist

- [ ] Project name changed.
- [ ] Namespace and application ID changed.
- [ ] Kotlin packages refactored.
- [ ] App class and theme renamed.
- [ ] Visible strings and About content updated.
- [ ] Launcher icons replaced.
- [ ] README, license attribution, security contact, and templates updated.
- [ ] Fake/demo data replaced or intentionally retained.
- [ ] Room schema strategy reviewed.
- [ ] CI passes.
- [ ] App launches and local/device tests pass.
