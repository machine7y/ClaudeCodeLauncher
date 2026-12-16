# launch-directory Specification

## Purpose

Defines the directory in which the plugin launches Claude Code and the user setting that switches between the project folder and its parent folder.

## Requirements

### Requirement: Run in Parent Folder setting
The Claude Code dropdown SHALL show a check box named "Run in Parent Folder" directly below "Open Terminal Maximized". The check box MUST be off until the user turns it on.

#### Scenario: Default state
- **WHEN** the user opens the dropdown in a project where the setting was never changed
- **THEN** "Run in Parent Folder" is shown unchecked, directly below "Open Terminal Maximized"

#### Scenario: Toggling the setting
- **WHEN** the user clicks "Run in Parent Folder"
- **THEN** its checked state is inverted and no terminal is opened

### Requirement: Setting is stored per project
The plugin SHALL remember the state of "Run in Parent Folder" separately for each project and MUST preserve it across IDE restarts.

#### Scenario: Restart
- **WHEN** the user turns the setting on, restarts the IDE and reopens the same project
- **THEN** the setting is still on

#### Scenario: Another project
- **WHEN** the setting is on in project A and the user opens project B where it was never changed
- **THEN** the setting is off in project B

### Requirement: Launch directory
The plugin SHALL launch Claude Code in the project folder while "Run in Parent Folder" is off, and in the folder one level above the project folder while it is on. This applies to both "Run Claude Code" and "Run with Options...".

#### Scenario: Setting off
- **WHEN** the project folder is `/work/app`, the setting is off and the user launches Claude Code
- **THEN** the terminal starts in `/work/app`

#### Scenario: Setting on, plain run
- **WHEN** the project folder is `/work/app`, the setting is on and the user clicks "Run Claude Code"
- **THEN** the terminal starts in `/work`

#### Scenario: Setting on, run with options
- **WHEN** the project folder is `/work/app`, the setting is on and the user runs a command from "Run with Options..."
- **THEN** that command runs in `/work`

### Requirement: Project folder without a parent
When "Run in Parent Folder" is on and the project folder has no parent directory, the plugin MUST NOT launch Claude Code and SHALL show an error that explains why.

#### Scenario: Project at a filesystem root
- **WHEN** the project folder is `D:\` or `/`, the setting is on and the user launches Claude Code
- **THEN** no terminal is opened and an error says that the project folder has no parent folder

### Requirement: Create .claude is unaffected
"Create .claude" SHALL create the folder in the project folder regardless of the "Run in Parent Folder" setting.

#### Scenario: Create .claude with the setting on
- **WHEN** the project folder is `/work/app`, the setting is on and the user clicks "Create .claude"
- **THEN** the folder `/work/app/.claude` is created
