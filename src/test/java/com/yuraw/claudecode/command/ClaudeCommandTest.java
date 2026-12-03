package com.yuraw.claudecode.command;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ClaudeCommandTest {

    @Test
    void normalize_stripsAndReplacesLookalikes_whenCommandHasText() {
        String result = ClaudeCommand.normalize("  сlaude -с \t");

        assertThat(result).isEqualTo("claude -c");
    }

    @Test
    void normalize_stripsNoBreakSpaces_whenCommandIsPastedWithThem() {
        String result = ClaudeCommand.normalize(" claude -c ");

        assertThat(result).isEqualTo("claude -c");
    }

    @Test
    void normalize_keepsCommand_whenCommandIsOneChar() {
        String result = ClaudeCommand.normalize("x");

        assertThat(result).isEqualTo("x");
    }

    @ParameterizedTest
    @EmptySource
    @ValueSource(strings = {" \t ", " "})
    void normalize_returnsDefaultCommand_whenCommandIsBlank(String command) {
        String result = ClaudeCommand.normalize(command);

        assertThat(result).isEqualTo(ClaudeCommand.DEFAULT_COMMAND);
    }
}
