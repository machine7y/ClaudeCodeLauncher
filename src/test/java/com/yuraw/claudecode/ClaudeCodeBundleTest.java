package com.yuraw.claudecode;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ClaudeCodeBundleTest {

    // The platform turns a single '&' in a bundle value into a mnemonic marker.
    @Test
    void message_keepsAmpersand_whenValueHasEscapedAmpersand() {
        String result = ClaudeCodeBundle.message("launch.error.mac.automationDenied", "Not authorized");

        assertThat(result).isEqualTo("Failed to open Terminal: Not authorized\n\nAllow the IDE to control Terminal "
                + "in System Settings → Privacy & Security → Automation.");
    }
}
