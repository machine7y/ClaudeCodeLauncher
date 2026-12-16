# Tasks

## 1. Launch directory

- [x] 1.1 Add a pure launch-directory resolver in `launch/` (project path + flag -> directory, or no result when there is no parent) with JUnit tests for: flag off, flag on, unnormalized path, filesystem root; verify with `gradlew.bat test`
- [x] 1.2 Add `runInParentFolder` (default `false`) to `ClaudeCodeSettingsState` without renaming the existing component, file or `command` property; verify that `gradlew.bat test` compiles and passes
- [x] 1.3 Use the setting and the resolver in `ClaudeCodeLauncher.launch()`, and show a new bundle message without launching when there is no parent; verify with `gradlew.bat test`, including a test that the message key resolves

## 2. Dropdown check box

- [x] 2.1 Add a per-project toggle action in `action/`, modeled on `MaximizeTerminalAction`; verify it compiles and is disabled when the event has no project
- [x] 2.2 Register it in `plugin.xml` directly after `ClaudeCode.MaximizeTerminal` and add its text and description to `ClaudeCodeBundle.properties`; verify in `gradlew.bat runIde` that "Run in Parent Folder" appears unchecked below "Open Terminal Maximized"

## 3. Docs and release

- [x] 3.1 Document the check box in `README.md` and the `plugin.xml` description, including that it is off by default, per project, and makes the parent folder Claude Code's working directory; verify both texts match the spec
- [x] 3.2 Bump the version to 1.0.9 in `build.gradle.kts` and add 1.0.9 change notes to `plugin.xml`; verify `gradlew.bat buildPlugin` produces `claude-code-launcher-1.0.9.zip`

## 4. Integration check

- [x] 4.1 In `gradlew.bat runIde` verify: unchecked launches in the project folder; checked launches in the parent for both "Run Claude Code" and "Run with Options..."; the state survives a restart and does not leak into another project; "Create .claude" still uses the project folder
