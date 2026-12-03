package com.yuraw.claudecode.launch.terminal;

import com.intellij.openapi.project.Project;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

final class WindowsTerminalLauncher implements TerminalLauncher {

    private static final String WINDOW_TITLE = "Claude Code";

    @Override
    public void launch(Project project, Path projectDir, String command, boolean maximized) throws IOException {
        String dir = projectDir.toAbsolutePath().toString();
        List<String> commandLine = new ArrayList<>(List.of("cmd.exe", "/c", "start", WINDOW_TITLE));
        if (maximized) {
            commandLine.add("/max");
        }
        commandLine.addAll(List.of("cmd.exe", "/k", "cd /d \"" + dir + "\" && " + command));
        new ProcessBuilder(commandLine)
                .directory(projectDir.toFile())
                .start();
    }
}
