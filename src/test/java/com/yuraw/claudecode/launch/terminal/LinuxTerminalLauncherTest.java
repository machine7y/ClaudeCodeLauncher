package com.yuraw.claudecode.launch.terminal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.yuraw.claudecode.ClaudeCodeBundle;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class LinuxTerminalLauncherTest {

    private static final Path PROJECT_DIR = Path.of("/home/user/my project");
    private static final String BIN_DIR = "/usr/bin";
    private static final String SHELL = "/bin/zsh";
    private static final String DEFAULT_SHELL = "/bin/bash";
    private static final String ALL_TERMINALS =
            "gnome-terminal, konsole, xfce4-terminal, x-terminal-emulator, tilix, kitty, alacritty, xterm";

    private final List<StartedProcess> startedProcesses = new ArrayList<>();

    @Test
    void launch_startsTerminalWithShellScript_whenTerminalIsInPath() throws IOException {
        LinuxTerminalLauncher launcher = createLauncher(
                Map.of("SHELL", SHELL, "PATH", BIN_DIR), Set.of(installed(BIN_DIR, "gnome-terminal")));

        launcher.launch(null, PROJECT_DIR, "claude -c", true);

        String dir = PROJECT_DIR.toAbsolutePath().toString();
        List<String> expectedCommandLine = List.of(
                "gnome-terminal", "--maximize", "--working-directory=" + dir, "--",
                SHELL, "-i", "-c", "cd '" + dir + "' && claude -c; exec '" + SHELL + "'");
        assertThat(startedProcesses).containsExactly(new StartedProcess(expectedCommandLine, PROJECT_DIR));
    }

    @Test
    void launch_passesCommandAsOneQuotedString_whenTerminalIsTilix() throws IOException {
        LinuxTerminalLauncher launcher = createLauncher(
                Map.of("SHELL", SHELL, "PATH", BIN_DIR), Set.of(installed(BIN_DIR, "tilix")));

        launcher.launch(null, PROJECT_DIR, "claude", true);

        String dir = PROJECT_DIR.toAbsolutePath().toString();
        String script = "cd '" + dir + "' && claude; exec '" + SHELL + "'";
        String quotedShellCommand = "'" + SHELL + "' '-i' '-c' " + PosixShellUtils.quote(script);
        assertThat(startedProcesses)
                .singleElement()
                .extracting(StartedProcess::commandLine)
                .isEqualTo(List.of("tilix", "--maximize", "--working-directory=" + dir, "-e", quotedShellCommand));
    }

    @Test
    void launch_omitsMaximizeOptions_whenNotMaximized() throws IOException {
        LinuxTerminalLauncher launcher = createLauncher(
                Map.of("SHELL", SHELL, "PATH", BIN_DIR), Set.of(installed(BIN_DIR, "gnome-terminal")));

        launcher.launch(null, PROJECT_DIR, "claude", false);

        String dir = PROJECT_DIR.toAbsolutePath().toString();
        assertThat(startedProcesses)
                .singleElement()
                .extracting(StartedProcess::commandLine)
                .isEqualTo(List.of("gnome-terminal", "--working-directory=" + dir, "--",
                        SHELL, "-i", "-c", "cd '" + dir + "' && claude; exec '" + SHELL + "'"));
    }

    @Test
    void launch_putsMaximizeOptionsBeforeCommand_whenTerminalIsAlacritty() throws IOException {
        LinuxTerminalLauncher launcher = createLauncher(
                Map.of("SHELL", SHELL, "PATH", BIN_DIR), Set.of(installed(BIN_DIR, "alacritty")));

        launcher.launch(null, PROJECT_DIR, "claude", true);

        assertThat(startedProcesses)
                .singleElement()
                .extracting(process -> process.commandLine().subList(0, 6))
                .isEqualTo(List.of("alacritty", "-o", "window.startup_mode=\"Maximized\"",
                        "--working-directory", PROJECT_DIR.toAbsolutePath().toString(), "-e"));
    }

    @Test
    void launch_runsDefaultShell_whenShellIsNotSet() throws IOException {
        LinuxTerminalLauncher launcher = createLauncher(
                Map.of("PATH", BIN_DIR), Set.of(installed(BIN_DIR, "xterm")));

        launcher.launch(null, PROJECT_DIR, "claude", true);

        assertThat(startedProcesses)
                .singleElement()
                .extracting(StartedProcess::commandLine)
                .isEqualTo(List.of("xterm", "-maximized", "-e", DEFAULT_SHELL, "-i", "-c",
                        "cd '" + PROJECT_DIR.toAbsolutePath() + "' && claude; exec '" + DEFAULT_SHELL + "'"));
    }

    @Test
    void launch_runsDefaultShell_whenShellIsBlank() throws IOException {
        LinuxTerminalLauncher launcher = createLauncher(
                Map.of("SHELL", " ", "PATH", BIN_DIR), Set.of(installed(BIN_DIR, "xterm")));

        launcher.launch(null, PROJECT_DIR, "claude", true);

        assertThat(startedProcesses)
                .singleElement()
                .extracting(process -> process.commandLine().get(3))
                .isEqualTo(DEFAULT_SHELL);
    }

    @Test
    void launch_prefersKonsole_whenDesktopIsKde() throws IOException {
        LinuxTerminalLauncher launcher = createLauncher(
                Map.of("SHELL", SHELL, "PATH", BIN_DIR, "XDG_CURRENT_DESKTOP", "plasma:kde"),
                Set.of(installed(BIN_DIR, "gnome-terminal"), installed(BIN_DIR, "konsole")));

        launcher.launch(null, PROJECT_DIR, "claude", true);

        assertThat(startedProcesses).singleElement().extracting(this::executable).isEqualTo("konsole");
    }

    @Test
    void launch_prefersXfce4Terminal_whenDesktopIsXfce() throws IOException {
        LinuxTerminalLauncher launcher = createLauncher(
                Map.of("SHELL", SHELL, "PATH", BIN_DIR, "XDG_CURRENT_DESKTOP", "XFCE"),
                Set.of(installed(BIN_DIR, "gnome-terminal"), installed(BIN_DIR, "xfce4-terminal")));

        launcher.launch(null, PROJECT_DIR, "claude", true);

        assertThat(startedProcesses).singleElement().extracting(this::executable).isEqualTo("xfce4-terminal");
    }

    @Test
    void launch_startsFirstListedTerminal_whenDesktopIsNotSet() throws IOException {
        LinuxTerminalLauncher launcher = createLauncher(
                Map.of("SHELL", SHELL, "PATH", BIN_DIR),
                Set.of(installed(BIN_DIR, "xterm"), installed(BIN_DIR, "konsole")));

        launcher.launch(null, PROJECT_DIR, "claude", true);

        assertThat(startedProcesses).singleElement().extracting(this::executable).isEqualTo("konsole");
    }

    @Test
    void launch_findsTerminal_whenItIsInLaterPathEntry() throws IOException {
        LinuxTerminalLauncher launcher = createLauncher(
                Map.of("SHELL", SHELL, "PATH", path("/opt/empty", BIN_DIR)), Set.of(installed(BIN_DIR, "xterm")));

        launcher.launch(null, PROJECT_DIR, "claude", true);

        assertThat(startedProcesses).singleElement().extracting(this::executable).isEqualTo("xterm");
    }

    @Test
    void launch_ignoresEmptyPathEntry_whenTerminalIsOnlyInCurrentDirectory() {
        LinuxTerminalLauncher launcher = createLauncher(
                Map.of("SHELL", SHELL, "PATH", path("", "/opt/empty")), Set.of(Path.of("xterm")));

        assertThatThrownBy(() -> launcher.launch(null, PROJECT_DIR, "claude", true))
                .isInstanceOf(IOException.class)
                .hasMessage(ClaudeCodeBundle.message("launch.error.linux.noTerminal", ALL_TERMINALS));
        assertThat(startedProcesses).isEmpty();
    }

    @Test
    void launch_throwsAndStartsNothing_whenNoTerminalIsInstalled() {
        LinuxTerminalLauncher launcher = createLauncher(Map.of("SHELL", SHELL, "PATH", BIN_DIR), Set.of());

        assertThatThrownBy(() -> launcher.launch(null, PROJECT_DIR, "claude", true))
                .isInstanceOf(IOException.class)
                .hasMessage(ClaudeCodeBundle.message("launch.error.linux.noTerminal", ALL_TERMINALS));
        assertThat(startedProcesses).isEmpty();
    }

    @Test
    void launch_throwsAndStartsNothing_whenPathIsNotSet() {
        LinuxTerminalLauncher launcher = createLauncher(
                Map.of("SHELL", SHELL), Set.of(installed(BIN_DIR, "xterm")));

        assertThatThrownBy(() -> launcher.launch(null, PROJECT_DIR, "claude", true))
                .isInstanceOf(IOException.class)
                .hasMessage(ClaudeCodeBundle.message("launch.error.linux.noTerminal", ALL_TERMINALS));
        assertThat(startedProcesses).isEmpty();
    }

    private LinuxTerminalLauncher createLauncher(Map<String, String> environment, Set<Path> executableFiles) {
        return new LinuxTerminalLauncher(
                environment::get,
                executableFiles::contains,
                (commandLine, directory) -> {
                    startedProcesses.add(new StartedProcess(commandLine, directory));
                    return FakeProcess.finished(0, "");
                });
    }

    private String executable(StartedProcess process) {
        return process.commandLine().get(0);
    }

    private static Path installed(String dir, String executable) {
        return Path.of(dir, executable);
    }

    private static String path(String... dirs) {
        return Arrays.stream(dirs).collect(Collectors.joining(File.pathSeparator));
    }

    private record StartedProcess(List<String> commandLine, Path directory) {
    }
}
