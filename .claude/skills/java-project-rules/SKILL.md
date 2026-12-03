---
name: java-project-rules
description: Universal safety rules for working on any project — never terminate other processes, never store app data in the Windows registry, never delete files outside the project folder without asking. Load before stopping/killing processes, deleting files outside the repository, and when choosing how to store app settings/data.
---

# Rules

## Processes

Never terminate processes by a generic name match (`Stop-Process` / `taskkill` on
`java`, `javaw`, `node`, etc.) — that match also catches the user's unrelated
programs running separately. Only stop the specific PID of the process you
yourself started in this session for a test (get it, for example, via
`Start-Process -PassThru`, or via `timeout`/a foreground run if the process
should exit on its own). Never kill processes by name "just in case".

## App data storage

Store app data and settings in files on disk, not in the Windows registry.
Do not use `java.util.prefs.Preferences` (on Windows it writes to the
registry) and do not access the registry directly as storage — neither for
new data, nor when adding a new storage repository/service. If the project
already has a data storage layer (repository, settings service, etc.), add
new data following the same file-based pattern as the existing one.

