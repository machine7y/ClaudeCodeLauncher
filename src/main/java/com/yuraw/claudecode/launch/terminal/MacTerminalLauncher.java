package com.yuraw.claudecode.launch.terminal;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.yuraw.claudecode.ClaudeCodeBundle;
import com.yuraw.claudecode.ui.ClaudeCodeErrorDialog;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;

// Terminal.app runs the script in a login shell, so the user's PATH (and
// therefore `claude`) is available there.
final class MacTerminalLauncher implements TerminalLauncher {

    private static final Logger LOG = Logger.getInstance(MacTerminalLauncher.class);

    private static final Duration OSASCRIPT_TIMEOUT = Duration.ofSeconds(30);

    // errAEEventNotPermitted: the user denied the IDE the Automation
    // permission for Terminal.
    private static final String AUTOMATION_DENIED_CODE = "-1743";
    private static final String AUTOMATION_DENIED_TEXT = "Not authorized";

    private final ProcessStarter processStarter;
    private final Executor backgroundExecutor;
    private final BiConsumer<Project, String> errorReporter;

    MacTerminalLauncher() {
        this(
                MacTerminalLauncher::startProcess,
                task -> ApplicationManager.getApplication().executeOnPooledThread(task),
                ClaudeCodeErrorDialog::showLater);
    }

    // backgroundExecutor runs the wait for osascript; errorReporter shows a
    // failure message to the user.
    MacTerminalLauncher(
            ProcessStarter processStarter,
            Executor backgroundExecutor,
            BiConsumer<Project, String> errorReporter) {
        this.processStarter = processStarter;
        this.backgroundExecutor = backgroundExecutor;
        this.errorReporter = errorReporter;
    }

    @Override
    public void launch(Project project, Path projectDir, String command, boolean maximized) throws IOException {
        String shellLine = "cd " + PosixShellUtils.quote(projectDir.toAbsolutePath().toString()) + " && " + command;
        List<String> commandLine = new ArrayList<>(List.of(
                "osascript",
                "-e", "tell application \"Terminal\"",
                "-e", "do script \"" + escapeForAppleScript(shellLine) + "\"",
                "-e", "activate",
                "-e", "end tell"));
        if (maximized) {
            // Full screen needs the Accessibility permission for the IDE.
            // Without it the terminal still opens, just not full screen.
            commandLine.addAll(List.of(
                    "-e", "try",
                    "-e", "tell application \"System Events\" to tell process \"Terminal\" "
                            + "to set value of attribute \"AXFullScreen\" of window 1 to true",
                    "-e", "end try"));
        }
        Process process = processStarter.start(commandLine, projectDir);

        // osascript returns as soon as Terminal has the script, so wait for it
        // off the UI thread and report failures such as a denied Automation
        // permission, which would otherwise go unnoticed.
        backgroundExecutor.execute(() -> reportFailure(project, process));
    }

    private static Process startProcess(List<String> commandLine, Path directory) throws IOException {
        return new ProcessBuilder(commandLine).directory(directory.toFile()).redirectErrorStream(true).start();
    }

    private static String escapeForAppleScript(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private void reportFailure(Project project, Process process) {
        try {
            if (!process.waitFor(OSASCRIPT_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS)) {
                process.destroy();
            } else if (process.exitValue() != 0) {
                String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
                LOG.warn("osascript failed (" + process.exitValue() + "): " + output);
                errorReporter.accept(project, failureMessage(output));
            }
        } catch (IOException e) {
            LOG.warn("Failed to read osascript output", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static String failureMessage(String output) {
        boolean isAutomationDenied = output.contains(AUTOMATION_DENIED_CODE) || output.contains(AUTOMATION_DENIED_TEXT);
        String key = isAutomationDenied ? "launch.error.mac.automationDenied" : "launch.error.mac.terminal";
        return ClaudeCodeBundle.message(key, output);
    }
}
