# Roadmap

AndroidCleanStarter’s initial six-phase foundation is complete. This roadmap records optional directions without turning the starter into a feature showcase.

## Completed foundation

- [x] Compose and Material 3 application shell.
- [x] Navigation Compose with top-level and child destinations.
- [x] Hilt dependency injection.
- [x] Coroutines, Flow, and immutable StateFlow UI state.
- [x] Room task persistence and schema export.
- [x] DataStore theme preferences and first-launch support.
- [x] Fake API and repository pattern.
- [x] Tasks, Add Task, and Settings sample features.
- [x] Unit, persistence, Room, and Compose tests.
- [x] Open-source community files and CI.

## Near-term ideas

- [ ] Add Room migration examples and migration tests.
- [ ] Add deterministic screenshot or Roborazzi/Paparazzi tests.
- [ ] Add accessibility test coverage.
- [ ] Add dependency update automation.
- [ ] Add a GitHub Actions managed-device job for instrumentation tests.
- [ ] Add release signing and tagged-release documentation.

## Architecture extensions

- [ ] Split core, domain, data, and features into Gradle modules.
- [ ] Introduce convention plugins for repeated Android/Kotlin configuration.
- [ ] Add a real Retrofit/OkHttp implementation in a separate build variant.
- [ ] Add offline synchronization and conflict-resolution guidance.
- [ ] Add structured app error types instead of display strings from exceptions.
- [ ] Add a clock and ID generator abstraction for deterministic creation tests.

## Performance and quality

- [ ] Add baseline profiles and Macrobenchmark startup/scroll tests.
- [ ] Add Compose stability reports and performance guidance.
- [ ] Add strict formatting/static-analysis tools such as ktlint or Detekt.
- [ ] Add dependency vulnerability and secret scanning guidance.

## Deliberately out of scope

The starter does not intend to prescribe analytics, authentication, billing, push notifications, a networking backend, or a specific design brand. Those decisions are product-specific and should be added through the documented boundaries.

Roadmap items are proposals, not promises. Contributions should explain how an addition improves reuse or learning without bloating the sample.
