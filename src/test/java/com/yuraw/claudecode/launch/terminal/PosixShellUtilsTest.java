package com.yuraw.claudecode.launch.terminal;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PosixShellUtilsTest {

    @Test
    void quote_wrapsInSingleQuotes_whenValueHasNoSingleQuote() {
        String result = PosixShellUtils.quote("/home/user/my project");

        assertThat(result).isEqualTo("'/home/user/my project'");
    }

    @Test
    void quote_escapesSingleQuote_whenValueHasSingleQuote() {
        String result = PosixShellUtils.quote("it's");

        assertThat(result).isEqualTo("'it'\\''s'");
    }
}
