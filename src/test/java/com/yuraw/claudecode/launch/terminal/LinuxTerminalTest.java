package com.yuraw.claudecode.launch.terminal;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class LinuxTerminalTest {

    private static final Path DIR = Path.of("project");
    private static final List<String> SHELL_ARGV = List.of("/bin/bash", "-i", "-c", "claude");
    private static final LinuxTerminal TERMINAL = new LinuxTerminal(
            "term",
            List.of("--max"),
            (factoryDir, factoryArgv) -> Stream.concat(
                    Stream.of("--dir", factoryDir.toString()), factoryArgv.stream()).toList());

    @Test
    void commandLine_putsMaximizeOptionsBetweenExecutableAndFactoryArguments_whenMaximized() {
        List<String> result = TERMINAL.commandLine(DIR, SHELL_ARGV, true);

        assertThat(result).containsExactly("term", "--max", "--dir", "project", "/bin/bash", "-i", "-c", "claude");
    }

    @Test
    void commandLine_omitsMaximizeOptions_whenNotMaximized() {
        List<String> result = TERMINAL.commandLine(DIR, SHELL_ARGV, false);

        assertThat(result).containsExactly("term", "--dir", "project", "/bin/bash", "-i", "-c", "claude");
    }
}
