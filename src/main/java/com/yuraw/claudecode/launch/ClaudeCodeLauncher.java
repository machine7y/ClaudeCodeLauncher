package com.yuraw.claudecode.launch;

import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.yuraw.claudecode.ClaudeCodeBundle;
import com.yuraw.claudecode.command.ClaudeCommand;
import com.yuraw.claudecode.launch.terminal.TerminalLauncher;
import com.yuraw.claudecode.settings.ClaudeCodeAppSettingsState;
import com.yuraw.claudecode.settings.ClaudeCodeSettingsState;
import com.yuraw.claudecode.ui.ClaudeCodeErrorDialog;
import java.nio.file.Path;
import java.util.Optional;
import org.jetbrains.annotations.NotNull;

public final class ClaudeCodeLauncher {

    private static final Logger LOG = Logger.getInstance(ClaudeCodeLauncher.class);

    private ClaudeCodeLauncher() {
    }

    public static void launch(@NotNull Project project, @NotNull String command) {
        String basePath = project.getBasePath();
        if (basePath == null) {
            return;
        }

        try {
            boolean runInParentFolder = ClaudeCodeSettingsState.getInstance(project).isRunInParentFolder();
            Optional<Path> launchDirOptional = LaunchDirectoryResolver.resolve(Path.of(basePath), runInParentFolder);
            if (launchDirOptional.isEmpty()) {
                ClaudeCodeErrorDialog.showLater(project, ClaudeCodeBundle.message("launch.error.noParentFolder", basePath));
                return;
            }

            boolean maximized = ClaudeCodeAppSettingsState.getInstance().isMaximizeTerminal();
            TerminalLauncher.forCurrentOs()
                    .launch(project, launchDirOptional.get(), ClaudeCommand.normalize(command), maximized);
        } catch (Exception e) {
            // Top-level boundary of a user action: any failure is shown to the user.
            LOG.warn("Failed to launch Claude Code", e);
            ClaudeCodeErrorDialog.showLater(project, ClaudeCodeBundle.message("launch.error", e.getMessage()));
        }
    }
}
