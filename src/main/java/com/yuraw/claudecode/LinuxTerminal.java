package com.yuraw.claudecode;

import java.nio.file.Path;
import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Stream;

// A terminal emulator and how to ask it to run a command in a directory.
// argumentFactory gets the project directory and the shell command to run
// (as argv) and returns the terminal's arguments, without the executable.
record LinuxTerminal(String executable, BiFunction<Path, List<String>, List<String>> argumentFactory) {

    List<String> commandLine(Path dir, List<String> shellArgv) {
        return Stream.concat(Stream.of(executable), argumentFactory.apply(dir, shellArgv).stream()).toList();
    }
}
