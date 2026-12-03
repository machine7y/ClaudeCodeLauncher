package com.yuraw.claudecode;

import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import java.nio.file.Path;
import org.jetbrains.annotations.NotNull;

public final class ClaudeCodeLauncher {

    public static final String DEFAULT_COMMAND = "claude";

    private static final Logger LOG = Logger.getInstance(ClaudeCodeLauncher.class);

    private ClaudeCodeLauncher() {
    }

    // The single place that turns typed text into the command line to run, so
    // the command the dialog saves and the one launched always match.
    public static String normalizeCommand(@NotNull String command) {
        String normalized = CyrillicHomoglyphNormalizer.normalize(Whitespace.strip(command));
        return normalized.isEmpty() ? DEFAULT_COMMAND : normalized;
    }

    public static void launch(@NotNull Project project, @NotNull String command) {
        String basePath = project.getBasePath();
        if (basePath == null) {
            return;
        }

        try {
            TerminalLauncher.forCurrentOs().launch(project, Path.of(basePath), normalizeCommand(command));
        } catch (Exception e) {
            // Top-level boundary of a user action: any failure is shown to the user.
            LOG.warn("Failed to launch Claude Code", e);
            ClaudeCodeErrorDialog.showLater(project, ClaudeCodeBundle.message("launch.error", e.getMessage()));
        }
    }
}
