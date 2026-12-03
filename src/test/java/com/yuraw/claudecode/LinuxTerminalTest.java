package com.yuraw.claudecode;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class LinuxTerminalTest {

    @Test
    void commandLine_putsExecutableBeforeFactoryArguments_whenFactoryReturnsArguments() {
        Path dir = Path.of("project");
        List<String> shellArgv = List.of("/bin/bash", "-i", "-c", "claude");
        LinuxTerminal terminal = new LinuxTerminal("term", (factoryDir, factoryArgv) -> Stream.concat(
                Stream.of("--dir", factoryDir.toString()), factoryArgv.stream()).toList());

        List<String> result = terminal.commandLine(dir, shellArgv);

        assertThat(result).containsExactly("term", "--dir", "project", "/bin/bash", "-i", "-c", "claude");
    }
}
