package com.yuraw.claudecode.command;

import com.intellij.openapi.util.SystemInfo;

// How the shell that runs the command line treats quotes and escapes.
public enum ShellSyntax {

    // cmd.exe: only double quotes; '^' escapes outside quotes and is a plain
    // character inside them; "'" is a plain character.
    CMD("\"", '^', EscapeScope.OUTSIDE_QUOTES),

    // POSIX shells: double and single quotes; '\' escapes outside quotes and
    // inside double quotes, but not inside single quotes.
    POSIX("\"'", '\\', EscapeScope.OUTSIDE_AND_IN_DOUBLE_QUOTES);

    // Marks "no quote is open" in the parser state.
    public static final char NO_QUOTE = '\u0000';

    private static final char DOUBLE_QUOTE = '"';

    private final String quoteChars;
    private final char escapeChar;
    private final EscapeScope escapeScope;

    ShellSyntax(String quoteChars, char escapeChar, EscapeScope escapeScope) {
        this.quoteChars = quoteChars;
        this.escapeChar = escapeChar;
        this.escapeScope = escapeScope;
    }

    // Must match the shell TerminalLauncher.forCurrentOs() runs the command in.
    public static ShellSyntax forCurrentOs() {
        return SystemInfo.isWindows ? CMD : POSIX;
    }

    public boolean isQuote(char ch) {
        return quoteChars.indexOf(ch) >= 0;
    }

    public boolean isEscape(char ch) {
        return ch == escapeChar;
    }

    public boolean isEscapeActive(char openQuote) {
        return openQuote == NO_QUOTE
                || (openQuote == DOUBLE_QUOTE && escapeScope == EscapeScope.OUTSIDE_AND_IN_DOUBLE_QUOTES);
    }

    private enum EscapeScope {
        OUTSIDE_QUOTES,
        OUTSIDE_AND_IN_DOUBLE_QUOTES
    }
}
