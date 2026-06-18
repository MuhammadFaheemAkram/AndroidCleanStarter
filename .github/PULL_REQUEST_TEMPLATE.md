## Summary

Describe what changed and why.

## Related issue

Closes #

## Architecture impact

List affected layers/packages and any important dependency-direction decisions.

## Screenshots

Add before/after captures for visible UI changes, or write “Not applicable.”

## Verification

- [ ] `./gradlew :app:assembleDebug` passes.
- [ ] `./gradlew :app:testDebugUnitTest` passes.
- [ ] `./gradlew :app:lintDebug` passes.
- [ ] `./gradlew :app:connectedDebugAndroidTest` passes when Android behavior changed.
- [ ] Tests cover new or changed behavior.
- [ ] Documentation is updated.
- [ ] No secrets, local paths, or generated build outputs are committed.

## Notes for reviewers

Call out tradeoffs, follow-up work, or areas that deserve extra attention.
