# Design

## Context

Both run actions go through `ClaudeCodeLauncher.launch(project, command)`, which passes `Path.of(project.getBasePath())` to the OS-specific `TerminalLauncher`. Each launcher uses that path for both `cd` and the process working directory, so changing the path in that one place covers Windows, macOS and Linux.

There are two existing settings components: `ClaudeCodeAppSettingsState` (IDE-wide, holds `maximizeTerminal`) and `ClaudeCodeSettingsState` (per project, holds `command`).

## Goals / Non-Goals

**Goals:**
- Resolve the launch directory in one place, in code that is unit-testable without the IntelliJ Platform.

**Non-Goals:**
- Choosing an arbitrary folder or going up more than one level.
- Changes to the terminal launchers.

## Decisions

- **Store the flag in `ClaudeCodeSettingsState`** as `runInParentFolder`, default `false`. Whether the parent folder is the right place depends on the layout of a particular project. Alternative: IDE-wide, like `maximizeTerminal`; rejected because enabling it for one project would silently move every other project's launches.
- **Extract resolution into a small pure class in `launch/`** that takes the project path and the flag and returns the directory. `ClaudeCodeLauncher` reads the setting and calls it. Alternative: inline in `launch()`; rejected because that method depends on IDE services and has no tests.
- **Compute the parent from the absolute, normalized path** with `Path.getParent()`, not by appending `..`, so terminals receive a clean path and a missing parent is detectable (`null`). Symlinks are not resolved.
- **Fail when there is no parent** and show a dedicated message through the existing `ClaudeCodeErrorDialog`. Alternative: fall back to the project folder; rejected because Claude Code would run somewhere other than what the check box says.
- **New `DumbAwareToggleAction`** modeled on `MaximizeTerminalAction`, registered right after it in `ClaudeCode.MainGroup`. It reads the project from the event and is disabled when there is none.

## Risks / Trade-offs

- [Claude Code gets access to sibling folders of the project] → Intended by the feature; it is opt-in and off by default, and the README states it.
- [The project's own `.claude` settings and `CLAUDE.md` may not be picked up at startup when running from the parent] → Document that Claude Code treats the parent folder as its working directory.
