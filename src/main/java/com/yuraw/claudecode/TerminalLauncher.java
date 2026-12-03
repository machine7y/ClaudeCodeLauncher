package com.yuraw.claudecode;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.SystemInfo;
import java.io.IOException;
import java.nio.file.Path;

// Opens a terminal window in the project directory and runs the command line
// there. One implementation per OS, picked by forCurrentOs().
interface TerminalLauncher {

    // Must match ShellSyntax.forCurrentOs(): the command line is normalized
    // for the shell the chosen launcher runs it in.
    static TerminalLauncher forCurrentOs() {
        if (SystemInfo.isWindows) {
            return new WindowsTerminalLauncher();
        }
        return SystemInfo.isMac ? new MacTerminalLauncher() : new LinuxTerminalLauncher();
    }

    void launch(Project project, Path projectDir, String command) throws IOException;
}
