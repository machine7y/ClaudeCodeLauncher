package com.yuraw.claudecode.launch.terminal;

import static org.assertj.core.api.Assertions.assertThat;

import com.yuraw.claudecode.ClaudeCodeBundle;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MacTerminalLauncherTest {

    private static final Path PROJECT_DIR = Path.of("/Users/user/my project");

    private final List<StartedProcess> startedProcesses = new ArrayList<>();
    private final List<String> reportedErrors = new ArrayList<>();

    @Test
    void launch_startsOsascriptWithEscapedScript_whenCommandHasQuotesAndBackslashes() throws IOException {
        MacTerminalLauncher launcher = createLauncher(FakeProcess.finished(0, ""));

        launcher.launch(null, PROJECT_DIR, "claude -p \"a\\b\"", true);

        String escapedDir = PROJECT_DIR.toAbsolutePath().toString().replace("\\", "\\\\");
        List<String> expectedCommandLine = List.of(
                "osascript",
                "-e", "tell application \"Terminal\"",
                "-e", "do script \"cd '" + escapedDir + "' && claude -p \\\"a\\\\b\\\"\"",
                "-e", "activate",
                "-e", "end tell",
                "-e", "try",
                "-e", "tell application \"System Events\" to tell process \"Terminal\" "
                        + "to set value of attribute \"AXFullScreen\" of window 1 to true",
                "-e", "end try");
        assertThat(startedProcesses).containsExactly(new StartedProcess(expectedCommandLine, PROJECT_DIR));
    }

    @Test
    void launch_skipsFullScreen_whenNotMaximized() throws IOException {
        MacTerminalLauncher launcher = createLauncher(FakeProcess.finished(0, ""));

        launcher.launch(null, PROJECT_DIR, "claude", false);

        String escapedDir = PROJECT_DIR.toAbsolutePath().toString().replace("\\", "\\\\");
        List<String> expectedCommandLine = List.of(
                "osascript",
                "-e", "tell application \"Terminal\"",
                "-e", "do script \"cd '" + escapedDir + "' && claude\"",
                "-e", "activate",
                "-e", "end tell");
        assertThat(startedProcesses).containsExactly(new StartedProcess(expectedCommandLine, PROJECT_DIR));
    }

    @Test
    void launch_reportsNothing_whenOsascriptSucceeds() throws IOException {
        MacTerminalLauncher launcher = createLauncher(FakeProcess.finished(0, "some output"));

        launcher.launch(null, PROJECT_DIR, "claude", true);

        assertThat(reportedErrors).isEmpty();
    }

    @Test
    void launch_reportsTerminalError_whenOsascriptFailsForOtherReason() throws IOException {
        MacTerminalLauncher launcher = createLauncher(FakeProcess.finished(1, "  syntax error \n"));

        launcher.launch(null, PROJECT_DIR, "claude", true);

        assertThat(reportedErrors)
                .containsExactly(ClaudeCodeBundle.message("launch.error.mac.terminal", "syntax error"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"execution error (-1743)", "Not authorized to send Apple events to Terminal."})
    void launch_reportsAutomationDenied_whenOutputHasDeniedCodeOrText(String output) throws IOException {
        MacTerminalLauncher launcher = createLauncher(FakeProcess.finished(1, output));

        launcher.launch(null, PROJECT_DIR, "claude", true);

        assertThat(reportedErrors)
                .containsExactly(ClaudeCodeBundle.message("launch.error.mac.automationDenied", output));
    }

    @Test
    void launch_destroysProcessAndReportsNothing_whenOsascriptTimesOut() throws IOException {
        FakeProcess process = FakeProcess.neverFinishing();
        MacTerminalLauncher launcher = createLauncher(process);

        launcher.launch(null, PROJECT_DIR, "claude", true);

        assertThat(process.isDestroyed()).isTrue();
        assertThat(reportedErrors).isEmpty();
    }

    @Test
    void launch_restoresInterruptFlagAndReportsNothing_whenWaitIsInterrupted() throws IOException {
        MacTerminalLauncher launcher = createLauncher(FakeProcess.interruptedWhileWaiting());

        launcher.launch(null, PROJECT_DIR, "claude", true);

        assertThat(Thread.interrupted()).isTrue();
        assertThat(reportedErrors).isEmpty();
    }

    @Test
    void launch_reportsNothing_whenFailedOsascriptOutputCannotBeRead() throws IOException {
        MacTerminalLauncher launcher = createLauncher(FakeProcess.finishedWithUnreadableOutput(1));

        launcher.launch(null, PROJECT_DIR, "claude", true);

        assertThat(reportedErrors).isEmpty();
    }

    // The executor runs the wait inline, so launch() returns after the report.
    private MacTerminalLauncher createLauncher(FakeProcess process) {
        return new MacTerminalLauncher(
                (commandLine, directory) -> {
                    startedProcesses.add(new StartedProcess(commandLine, directory));
                    return process;
                },
                Runnable::run,
                (project, message) -> reportedErrors.add(message));
    }

    private record StartedProcess(List<String> commandLine, Path directory) {
    }
}
