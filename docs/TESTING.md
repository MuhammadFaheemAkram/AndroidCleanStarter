# Testing Guide

AndroidCleanStarter combines fast local tests with targeted Android instrumentation tests. Each test type covers the narrowest useful boundary.

## Test layers

### Local unit tests

Location: `app/src/test/`

These run on the JVM and cover:

- Use-case rules and repository delegation.
- ViewModel state transitions and effects.
- Flow emissions through fake repositories/data sources.
- Settings repository mapping.
- Real Preferences DataStore using a temporary file.

Run them with:

```bash
./gradlew :app:testDebugUnitTest
```

### Room instrumentation tests

`TaskDaoTest` uses an in-memory database on Android to verify:

- Insert and observe.
- Completion updates.
- Delete by ID.
- Clear all tasks.

Room tests run on Android because they exercise the real platform SQLite stack.

### Isolated Compose tests

Stateless screens are rendered with explicit state through `createComposeRule`:

- Tasks empty state and Add action.
- Add Task validation presentation.
- Settings dark-mode toggle semantics and callback.

These tests avoid production data and focus on visible behavior.

### End-to-end activity tests

`createAndroidComposeRule<MainActivity>` exercises production Hilt and navigation:

- Add Task saves through the repository and Room, navigates back, and appears in the list.
- Dark-mode selection survives activity recreation through DataStore.

Use end-to-end tests sparingly; they provide confidence across boundaries but are slower and more sensitive to asynchronous UI behavior.

## Run Android tests

Start an emulator or connect a device, then run:

```bash
./gradlew :app:connectedDebugAndroidTest
```

To only compile the test APK:

```bash
./gradlew :app:assembleDebugAndroidTest
```

## Full verification

Local CI-equivalent gate:

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Full local gate with a device:

```bash
./gradlew :app:assembleDebug \
  :app:testDebugUnitTest \
  :app:lintDebug \
  :app:connectedDebugAndroidTest
```

## Test utilities

### `FakeTaskRepository`

Uses MutableStateFlow and records mutations. It lets use-case and ViewModel tests assert both commands and resulting observable state.

### `FakeSettingsPreferencesDataSource`

Replaces DataStore for repository/ViewModel tests while preserving Flow behavior.

### `MainDispatcherRule`

Replaces `Dispatchers.Main` with a test dispatcher so `viewModelScope` code runs in local tests.

## Testing Flow

For a single expected value, use `first()` or `first { predicate }`. For longer emission sequences, Turbine can be added later. Prefer asserting meaningful states rather than internal timing.

## Testing ViewModels

1. Replace Main with `MainDispatcherRule`.
2. Construct real use cases with fake repositories.
3. Trigger a public ViewModel function.
4. Assert the exposed immutable state or consume one effect.
5. Avoid testing private methods.

## Testing Compose

- Prefer stateless screen functions with state and callbacks.
- Match user-visible text or accessibility semantics.
- Use unique data in end-to-end tests to avoid persisted-state collisions.
- Wait for observable conditions instead of fixed sleeps.
- Disable dynamic color in isolated screenshot-like tests for deterministic appearance.

## DataStore test isolation

The DataStore test creates a new file under JUnit’s temporary folder and passes the test background scope to the factory. Never create two active DataStore instances for the same file.

## Room schema changes

When the database version changes:

1. Keep the exported JSON schema.
2. Add an explicit migration.
3. Add a migration test.
4. Verify old data remains readable.

## CI behavior

GitHub Actions builds the debug APK, runs local unit tests, and runs lint. Connected Android tests remain a local/device or future managed-device job because hosted emulator setup is slower and more resource intensive.

## Troubleshooting

### No connected devices

Check:

```bash
adb devices
```

The device must show `device`, not `offline` or `unauthorized`.

### Stale generated code

Re-run the relevant Gradle task. KSP regenerates Room and Hilt sources automatically.

### DataStore test hangs

Ensure each test uses a unique file and passes a cancellable test scope to `PreferenceDataStoreFactory`.

### Compose node not found

Inspect whether a parent merges semantics. Match the merged control by visible label and click action, or deliberately inspect the unmerged tree when testing a child semantic.
