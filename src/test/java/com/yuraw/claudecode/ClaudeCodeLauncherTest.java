package com.yuraw.claudecode;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ClaudeCodeLauncherTest {

    @Test
    void normalizeCommand_stripsAndReplacesLookalikes_whenCommandHasText() {
        String result = ClaudeCodeLauncher.normalizeCommand("  сlaude -с \t");

        assertThat(result).isEqualTo("claude -c");
    }

    @Test
    void normalizeCommand_stripsNoBreakSpaces_whenCommandIsPastedWithThem() {
        String result = ClaudeCodeLauncher.normalizeCommand(" claude -c ");

        assertThat(result).isEqualTo("claude -c");
    }

    @Test
    void normalizeCommand_keepsCommand_whenCommandIsOneChar() {
        String result = ClaudeCodeLauncher.normalizeCommand("x");

        assertThat(result).isEqualTo("x");
    }

    @ParameterizedTest
    @EmptySource
    @ValueSource(strings = {" \t ", " "})
    void normalizeCommand_returnsDefaultCommand_whenCommandIsBlank(String command) {
        String result = ClaudeCodeLauncher.normalizeCommand(command);

        assertThat(result).isEqualTo(ClaudeCodeLauncher.DEFAULT_COMMAND);
    }
}
