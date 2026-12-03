package com.yuraw.claudecode.launch.terminal;

import com.intellij.openapi.project.Project;
import com.yuraw.claudecode.ClaudeCodeBundle;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class LinuxTerminalLauncher implements TerminalLauncher {

    private static final String DEFAULT_SHELL = "/bin/bash";
    private static final String ENV_SHELL = "SHELL";
    private static final String ENV_PATH = "PATH";
    private static final String ENV_CURRENT_DESKTOP = "XDG_CURRENT_DESKTOP";

    private static final String GNOME_TERMINAL = "gnome-terminal";
    private static final String KONSOLE = "konsole";
    private static final String XFCE4_TERMINAL = "xfce4-terminal";

    private static final List<LinuxTerminal> TERMINAL_LIST = List.of(
            new LinuxTerminal(GNOME_TERMINAL, List.of("--maximize"), (dir, cmd) -> withCommand(cmd,
                    "--working-directory=" + dir.toAbsolutePath(), "--")),
            new LinuxTerminal(KONSOLE, List.of(), (dir, cmd) -> withCommand(cmd,
                    "--workdir", dir.toAbsolutePath().toString(), "-e")),
            new LinuxTerminal(XFCE4_TERMINAL, List.of("--maximize"), (dir, cmd) -> withCommand(cmd,
                    "--working-directory=" + dir.toAbsolutePath(), "-x")),
            // Debian policy: `x-terminal-emulator -e <command> <args...>`.
            new LinuxTerminal("x-terminal-emulator", List.of(), (dir, cmd) -> withCommand(cmd, "-e")),
            // tilix -e takes the whole command as one string.
            new LinuxTerminal("tilix", List.of("--maximize"), (dir, cmd) -> List.of(
                    "--working-directory=" + dir.toAbsolutePath(), "-e", quoteAll(cmd))),
            new LinuxTerminal("kitty", List.of("--start-as=maximized"), (dir, cmd) -> withCommand(cmd,
                    "--directory", dir.toAbsolutePath().toString())),
            new LinuxTerminal("alacritty", List.of("-o", "window.startup_mode=\"Maximized\""),
                    (dir, cmd) -> withCommand(cmd, "--working-directory", dir.toAbsolutePath().toString(), "-e")),
            new LinuxTerminal("xterm", List.of("-maximized"), (dir, cmd) -> withCommand(cmd, "-e")));

    private final Function<String, String> environment;
    private final Predicate<Path> executableFileCheck;
    private final ProcessStarter processStarter;

    LinuxTerminalLauncher() {
        this(System::getenv, LinuxTerminalLauncher::isExecutableFile, LinuxTerminalLauncher::startProcess);
    }

    // environment looks up an environment variable (null when unset);
    // executableFileCheck tells whether a path is an executable file.
    LinuxTerminalLauncher(
            Function<String, String> environment,
            Predicate<Path> executableFileCheck,
            ProcessStarter processStarter) {
        this.environment = environment;
        this.executableFileCheck = executableFileCheck;
        this.processStarter = processStarter;
    }

    @Override
    public void launch(Project project, Path projectDir, String command, boolean maximized) throws IOException {
        // Run through the user's interactive shell so PATH entries added in
        // ~/.bashrc / ~/.zshrc (where `claude` is often installed) are picked
        // up, then keep the window open with a fresh shell.
        String shell = Objects.requireNonNullElse(environment.apply(ENV_SHELL), "");
        if (shell.isBlank()) {
            shell = DEFAULT_SHELL;
        }
        String script = "cd " + PosixShellUtils.quote(projectDir.toAbsolutePath().toString())
                + " && " + command + "; exec " + PosixShellUtils.quote(shell);
        List<String> shellArgv = List.of(shell, "-i", "-c", script);

        LinuxTerminal terminal = terminalCandidates().stream()
                .filter(candidate -> isInPath(candidate.executable()))
                .findFirst()
                .orElseThrow(() -> new IOException(ClaudeCodeBundle.message(
                        "launch.error.linux.noTerminal",
                        TERMINAL_LIST.stream().map(LinuxTerminal::executable).collect(Collectors.joining(", ")))));

        processStarter.start(terminal.commandLine(projectDir, shellArgv, maximized), projectDir);
    }

    private static Process startProcess(List<String> commandLine, Path directory) throws IOException {
        return new ProcessBuilder(commandLine).directory(directory.toFile()).start();
    }

    private static boolean isExecutableFile(Path file) {
        return Files.isRegularFile(file) && Files.isExecutable(file);
    }

    private static List<String> withCommand(List<String> cmd, String... options) {
        return Stream.concat(Arrays.stream(options), cmd.stream()).toList();
    }

    private static String quoteAll(List<String> cmd) {
        return cmd.stream().map(PosixShellUtils::quote).collect(Collectors.joining(" "));
    }

    // The terminal that matches the current desktop goes first, so KDE users
    // get Konsole even when GNOME Terminal is also installed, and so on.
    private List<LinuxTerminal> terminalCandidates() {
        String preferred = preferredTerminal();
        return TERMINAL_LIST.stream()
                .sorted(Comparator.comparing(terminal -> !terminal.executable().equals(preferred)))
                .toList();
    }

    private String preferredTerminal() {
        String desktop = Objects.requireNonNullElse(environment.apply(ENV_CURRENT_DESKTOP), "")
                .toUpperCase(Locale.ROOT);
        String preferred = "";
        if (desktop.contains("KDE")) {
            preferred = KONSOLE;
        } else if (desktop.contains("XFCE")) {
            preferred = XFCE4_TERMINAL;
        } else if (Stream.of("GNOME", "UNITY", "CINNAMON", "BUDGIE").anyMatch(desktop::contains)) {
            preferred = GNOME_TERMINAL;
        }
        return preferred;
    }

    private boolean isInPath(String executable) {
        return Arrays.stream(Objects.requireNonNullElse(environment.apply(ENV_PATH), "").split(File.pathSeparator))
                .filter(dir -> !dir.isEmpty())
                .map(dir -> Path.of(dir, executable))
                .anyMatch(executableFileCheck);
    }
}
