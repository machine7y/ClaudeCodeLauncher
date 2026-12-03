package com.yuraw.claudecode;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CyrillicHomoglyphNormalizerTest {

    @Test
    public void replacesWordsThatTurnFullyLatin() {
        assertBoth("claude -с", "claude -c");
        assertBoth("сlaude --mоdel sonnet", "claude --model sonnet");
    }

    @Test
    public void keepsDoubleQuotedText() {
        assertBoth("claude \"добавь флаг -с в скрипт\" -с", "claude \"добавь флаг -с в скрипт\" -c");
        assertBoth("claude \"привет\"", "claude \"привет\"");
        assertBoth(
                "claude --append-system-prompt=\"текст -с\" -с",
                "claude --append-system-prompt=\"текст -с\" -c");
    }

    @Test
    public void keepsRealCyrillicWords() {
        assertBoth("claude привет -с", "claude привет -c");
    }

    @Test
    public void unclosedQuoteRunsToEndOfLine() {
        assertBoth("claude -p \"не закрыта -с", "claude -p \"не закрыта -с");
    }

    @Test
    public void wordOfOnlyLookalikesTurnsLatin() {
        // Known and accepted limitation.
        assertBoth("claude оса", "claude oca");
    }

    @Test
    public void treatsNoBreakSpaceAsWordSeparator() {
        assertBoth("claude -с", "claude -c");
    }

    @Test
    public void singleQuotesAreQuotesOnlyInPosix() {
        assertEquals("claude 'сухое' -c", normalize("claude 'сухое' -с", ShellSyntax.POSIX));
        // In cmd "'" is an ordinary character, so the word is 'сухое' with apostrophes.
        assertEquals("claude 'cyxoe' -c", normalize("claude 'сухое' -с", ShellSyntax.CMD));
    }

    @Test
    public void posixBackslashEscapes() {
        // Escaped quote outside quotes does not open a quote.
        assertEquals("claude \\\"x -c", normalize("claude \\\"x -с", ShellSyntax.POSIX));
        // Escaped quote inside double quotes does not close it.
        assertEquals("claude \"a \\\" -с\" -c", normalize("claude \"a \\\" -с\" -с", ShellSyntax.POSIX));
        // Backslash is literal inside single quotes, so the quote closes there.
        assertEquals("claude 'a\\' -c", normalize("claude 'a\\' -с", ShellSyntax.POSIX));
    }

    @Test
    public void cmdCaretEscapes() {
        // ^" outside quotes is a literal quote and does not open a quote.
        assertEquals("claude ^\"x -c", normalize("claude ^\"x -с", ShellSyntax.CMD));
        // ^ is literal inside double quotes, so the quote closes at the next ".
        assertEquals("claude \"a^\" -c", normalize("claude \"a^\" -с", ShellSyntax.CMD));
        // Backslash is an ordinary character in cmd.
        assertEquals("claude \"a\\\" -c", normalize("claude \"a\\\" -с", ShellSyntax.CMD));
    }

    @Test
    public void isIdempotent() {
        String input = "сlaude \"привет -с\" привет --mоdel оса 'x -с";
        for (ShellSyntax syntax : ShellSyntax.values()) {
            String once = normalize(input, syntax);
            assertEquals(once, normalize(once, syntax));
        }
    }

    private static void assertBoth(String input, String expected) {
        assertEquals("cmd: " + input, expected, normalize(input, ShellSyntax.CMD));
        assertEquals("posix: " + input, expected, normalize(input, ShellSyntax.POSIX));
    }

    private static String normalize(String input, ShellSyntax syntax) {
        return CyrillicHomoglyphNormalizer.normalize(input, syntax);
    }
}
