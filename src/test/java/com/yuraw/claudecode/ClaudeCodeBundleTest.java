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

    @Test
    void message_includesProjectFolder_whenProjectFolderHasNoParent() {
        String result = ClaudeCodeBundle.message("launch.error.noParentFolder", "D:/");

        assertThat(result).isEqualTo("Run in Parent Folder is on, but the project folder D:/ has no parent folder. "
                + "Turn the option off and try again.");
    }
}
