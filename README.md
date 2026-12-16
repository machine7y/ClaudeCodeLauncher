# Claude Code Launcher

A plugin for IntelliJ IDEA and Android Studio that adds a Claude Code button
to the Project view toolbar. It launches [Claude Code](https://claude.com/claude-code)
for the current project in a separate terminal window.

![Claude Code button in the Project view toolbar](doc/toolbar-button.png)

## Features

Clicking the button opens a dropdown:

![Claude Code dropdown menu](doc/dropdown-menu.png)

- **Run Claude Code** runs plain `claude` in the project root.
- **Run with Options...** opens a dialog with an editable command line, such
  as `claude -c` or `claude --resume`. **Run** saves the command for this
  project and launches it. **Cancel** closes the dialog without saving.
- **Create .claude** creates a `.claude` folder in the project root.
- **Open Terminal Maximized** is a check box, on by default. When it is off,
  the terminal opens at its normal size instead of maximized (full screen on
  macOS). The choice applies to all projects.
- **Run in Parent Folder** is a check box, off by default. When it is on,
  **Run Claude Code** and **Run with Options...** start in the folder one level
  above the project folder. That folder becomes Claude Code's working
  directory: it can access sibling folders of the project, and the project's
  own `CLAUDE.md` and `.claude` settings may not be picked up at startup.
  **Create .claude** still uses the project folder. The choice is saved per
  project.

![Run with Options dialog](doc/run-with-options-dialog.png)

The saved command is stored per project in `.idea/claudeCodeLauncher.xml`.
Cyrillic letters that look like Latin ones (for example, `с` typed instead of
`c` on a Russian keyboard layout) are replaced automatically, so `-с` still
works as `-c`.

## Requirements

- IntelliJ IDEA or Android Studio based on platform 2023.3 (build 233) or newer.
- The `claude` CLI installed and available on `PATH`.
- Terminal used for the launch:
  - Windows: `cmd.exe`, maximized (unless **Open Terminal Maximized** is off).
  - macOS: Terminal.app, full screen. On the first launch macOS asks whether
    the IDE may control Terminal; allow it (you can change this later in
    **System Settings → Privacy & Security → Automation**). Full screen also
    needs the IDE to be allowed under **Accessibility**; without it the
    window opens at its normal size.
  - Linux: the first terminal found from this list, with the one matching
    your desktop (GNOME, KDE, Xfce) tried first: `gnome-terminal`, `konsole`,
    `xfce4-terminal`, `x-terminal-emulator`, `tilix`, `kitty`, `alacritty`,
    `xterm`. The window is maximized where the terminal supports it. The
    command runs in your `$SHELL` as an interactive shell, so `PATH` entries
    from `~/.bashrc` or `~/.zshrc` apply.

## Installation

The same zip works in both IntelliJ IDEA and Android Studio. The plugin is
built against IntelliJ IDEA Community, which is the platform Android Studio
runs on.

### Option 1: Install the prebuilt zip

1. Open the [Releases](https://github.com/machine7y/ClaudeCodeLauncher/releases)
   page and download `claude-code-launcher-<version>.zip` from the latest release.
   Don't unpack it.
2. In the IDE, open **Settings → Plugins** (on macOS, **Settings** is under the
   **IntelliJ IDEA** or **Android Studio** menu).
3. Click the gear icon at the top and choose **Install Plugin from Disk...**.
4. Select the downloaded zip and click **OK**.
5. Restart the IDE if it asks you to.

### Option 2: Build from source

You need JDK 17 or newer, with `JAVA_HOME` pointing to it, and Git.
You don't need to install Gradle: the wrapper in the repository downloads the
right version.

1. Clone the repository:

   ```sh
   git clone https://github.com/machine7y/ClaudeCodeLauncher.git
   cd ClaudeCodeLauncher
   ```

2. Build the plugin:

   ```sh
   ./gradlew buildPlugin        # macOS / Linux
   gradlew.bat buildPlugin      # Windows
   ```

   The first build downloads Gradle and the IntelliJ Platform SDK, which is
   several hundred MB, so it can take a few minutes. Later builds are fast.

3. The build writes the zip to
   `build/distributions/claude-code-launcher-<version>.zip`.
4. Install that zip as in steps 2–5 of [Option 1](#option-1-install-the-prebuilt-zip).

### Updating

To update, install a newer zip the same way. The IDE replaces the old
version.

To remove the plugin, open **Settings → Plugins → Installed**, select
**Claude Code Launcher** and choose **Uninstall**.

## Releasing

1. Bump `version` in `build.gradle.kts`, for example to `1.0.10`, and add the
   new version to `<change-notes>` in `src/main/resources/META-INF/plugin.xml`.
2. Commit and push to `master`.
3. On GitHub, open **Actions → Release → Run workflow** and run it on `master`.
   To also publish the version to JetBrains Marketplace, turn on
   **Publish to JetBrains Marketplace** before you run it.

The workflow runs the tests, builds the plugin and publishes a release tagged
and titled `v<version>` with the zip attached. It fails without publishing
anything if the tests fail or if that tag already exists.

With **Publish to JetBrains Marketplace** on, the workflow then uploads the zip
from that release to Marketplace. This needs a repository secret named
`PUBLISH_TOKEN` with a token from **My Tokens** in your Marketplace profile. A
successful run means the update was uploaded; users see it after JetBrains
approves it.

If only the upload fails, the GitHub release stays published. Check the
plugin's versions page on Marketplace first, in case the update did arrive.
If it didn't, fix the cause and choose **Re-run failed jobs** on that run.

## License

Licensed under the [MIT License](LICENSE).
