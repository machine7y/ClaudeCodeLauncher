package com.yuraw.claudecode.launch.terminal;

import java.nio.file.Path;
import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Stream;

// A terminal emulator and how to ask it to run a command in a directory.
// maximizeOptions open the window maximized (empty if the terminal has no
// such option); they go right after the executable. argumentFactory gets the
// project directory and the shell command to run (as argv) and returns the
// rest of the terminal's arguments.
record LinuxTerminal(
        String executable,
        List<String> maximizeOptions,
        BiFunction<Path, List<String>, List<String>> argumentFactory) {

    List<String> commandLine(Path dir, List<String> shellArgv, boolean maximized) {
        return Stream.of(
                        Stream.of(executable),
                        maximized ? maximizeOptions.stream() : Stream.<String>empty(),
                        argumentFactory.apply(dir, shellArgv).stream())
                .flatMap(stream -> stream)
                .toList();
    }
}
