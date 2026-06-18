# Contributing to AndroidCleanStarter

Thanks for helping improve the starter. Contributions should keep the project small, reusable, and educational.

## Before opening an issue

- Search existing issues and documentation.
- Use the bug template for reproducible defects.
- Use the feature template for additions or architectural changes.
- Do not report security vulnerabilities publicly; follow `SECURITY.md`.

## Development setup

1. Fork and clone the repository.
2. Open it in Android Studio.
3. Use JDK 21 and install Android SDK 36.1.
4. Create a branch from `main`:

```bash
git switch -c feat/short-description
```

## Project expectations

- Keep composables mostly stateless.
- Expose immutable state from ViewModels.
- Put business rules in use cases, not composables.
- Keep domain models free of Android dependencies.
- Hide Room, DataStore, and API implementations behind repositories.
- Use explicit DTO, entity, domain, and UI mappings.
- Add or update tests for behavior changes.
- Update documentation when architecture or template usage changes.

## Verify changes

Run the local gate:

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

With an emulator/device connected, also run:

```bash
./gradlew :app:connectedDebugAndroidTest
```

## Commits

Use Conventional Commit messages:

```text
feat(tasks): add task filtering
fix(settings): preserve theme selection
test(data): cover task migration
docs(template): clarify package rename steps
```

Prefer focused commits that keep the project buildable.

## Pull requests

- Complete the pull request template.
- Explain the problem and the chosen approach.
- Link related issues.
- Include screenshots for visible UI changes.
- Confirm build, tests, and lint pass.
- Keep unrelated formatting or dependency updates out of the change.

By contributing, you agree that your contribution is licensed under Apache License 2.0.
