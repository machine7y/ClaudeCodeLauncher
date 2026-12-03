package com.yuraw.claudecode;

import com.intellij.openapi.project.Project;
import java.io.IOException;
import java.nio.file.Path;

final class WindowsTerminalLauncher implements TerminalLauncher {

    private static final String WINDOW_TITLE = "Claude Code";

    @Override
    public void launch(Project project, Path projectDir, String command) throws IOException {
        String dir = projectDir.toAbsolutePath().toString();
        new ProcessBuilder(
                "cmd.exe", "/c", "start",
                WINDOW_TITLE, "/max",
                "cmd.exe", "/k", "cd /d \"" + dir + "\" && " + command)
                .directory(projectDir.toFile())
                .start();
    }
}
