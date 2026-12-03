package com.yuraw.claudecode.launch.terminal;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.SystemInfo;
import java.io.IOException;
import java.nio.file.Path;

// Opens a terminal window in the project directory and runs the command line
// there. One implementation per OS, picked by forCurrentOs().
public interface TerminalLauncher {

    // Must match ShellSyntax.forCurrentOs(): the command line is normalized
    // for the shell the chosen launcher runs it in.
    static TerminalLauncher forCurrentOs() {
        if (SystemInfo.isWindows) {
            return new WindowsTerminalLauncher();
        }
        return SystemInfo.isMac ? new MacTerminalLauncher() : new LinuxTerminalLauncher();
    }

    // maximized asks for a maximized window (full screen on macOS) where the
    // terminal supports it.
    void launch(Project project, Path projectDir, String command, boolean maximized) throws IOException;
}
