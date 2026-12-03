package com.yuraw.claudecode.command;

// The Claude Code command line: the default one and how typed text is
// turned into the command line to run.
public final class ClaudeCommand {

    public static final String DEFAULT_COMMAND = "claude";

    private ClaudeCommand() {
    }

    // The single place that turns typed text into the command line to run, so
    // the command the dialog saves and the one launched always match.
    public static String normalize(String command) {
        String normalized = CyrillicHomoglyphNormalizer.normalize(Whitespace.strip(command));
        return normalized.isEmpty() ? DEFAULT_COMMAND : normalized;
    }
}
