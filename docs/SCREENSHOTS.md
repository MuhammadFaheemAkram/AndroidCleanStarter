# Screenshots

This repository intentionally ships without product-specific screenshots. Add current captures before publishing a derived app or showcasing a release.

## Recommended captures

| Placeholder | Screen/state | Suggested filename |
| --- | --- | --- |
| Screenshot 1 | Tasks list in light mode | `tasks-light.png` |
| Screenshot 2 | Tasks list in dark mode | `tasks-dark.png` |
| Screenshot 3 | Add Task form with validation | `add-task.png` |
| Screenshot 4 | Settings with theme toggles | `settings.png` |
| Screenshot 5 | Empty or error state | `tasks-state.png` |

## Capture checklist

- Use one consistent emulator model and resolution.
- Use deterministic sample data.
- Hide personal notifications, account names, and host-machine details.
- Capture both light and dark themes.
- Verify text scaling and clipping.
- Use lossless PNG for UI screenshots.
- Add descriptive alt text when embedding images in the README.
- Keep image dimensions consistent across a comparison row.

## Suggested location

Store captures under `docs/images/` and embed them from the README:

```markdown
| Tasks | Add Task | Settings |
| --- | --- | --- |
| ![Tasks screen](docs/images/tasks-light.png) | ![Add Task screen](docs/images/add-task.png) | ![Settings screen](docs/images/settings.png) |
```

Do not commit empty binary placeholders. This Markdown guide is the placeholder until real captures exist.
