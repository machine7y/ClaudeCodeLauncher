# Proposal

## Why

The plugin always launches Claude Code in the project folder. When the folder opened in the IDE is a subfolder of a larger workspace, users need Claude Code to start one level up (`..`) so it works with the whole workspace.

## What Changes

- Add a **Run in Parent Folder** check box to the Claude Code dropdown, directly below **Open Terminal Maximized**.
- The check box is off by default, so existing behavior does not change until the user turns it on.
- While it is on, **Run Claude Code** and **Run with Options...** start the terminal in the parent of the project folder.
- The choice is remembered per project: turning it on in one project does not affect other projects.
- **Create .claude** is unaffected and keeps using the project folder.

## Capabilities

### New Capabilities
- `launch-directory`: which directory Claude Code is launched in, and the user setting that controls it.

### Modified Capabilities

None.

## Impact

- Code: `launch/ClaudeCodeLauncher`, `settings/ClaudeCodeSettingsState`, a new toggle action in `action/`, `plugin.xml`, `ClaudeCodeBundle.properties`.
- Persistence: one new boolean in the existing per-project `.idea/claudeCodeLauncher.xml`.
- Docs and release: `README.md`, plugin description and change notes, version bump 1.0.8 -> 1.0.9.
- No new dependencies.
