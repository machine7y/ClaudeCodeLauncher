package com.yuraw.claudecode.command;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class CyrillicHomoglyphNormalizerTest {

    @ParameterizedTest
    @EnumSource(ShellSyntax.class)
    void normalize_replacesLookalikes_whenWordsTurnFullyLatin(ShellSyntax syntax) {
        String result = CyrillicHomoglyphNormalizer.normalize("сlaude --mоdel sonnet -с", syntax);

        assertThat(result).isEqualTo("claude --model sonnet -c");
    }

    @ParameterizedTest
    @EnumSource(ShellSyntax.class)
    void normalize_keepsQuotedText_whenTextIsInDoubleQuotes(ShellSyntax syntax) {
        String result = CyrillicHomoglyphNormalizer.normalize("claude \"добавь флаг -с в скрипт\" -с", syntax);

        assertThat(result).isEqualTo("claude \"добавь флаг -с в скрипт\" -c");
    }

    @ParameterizedTest
    @EnumSource(ShellSyntax.class)
    void normalize_keepsQuotedPart_whenQuoteStartsMidWord(ShellSyntax syntax) {
        String result = CyrillicHomoglyphNormalizer.normalize(
                "claude --append-system-prompt=\"текст -с\" -с", syntax);

        assertThat(result).isEqualTo("claude --append-system-prompt=\"текст -с\" -c");
    }

    @ParameterizedTest
    @EnumSource(ShellSyntax.class)
    void normalize_keepsWord_whenWordHasCyrillicWithoutLatinTwin(ShellSyntax syntax) {
        String result = CyrillicHomoglyphNormalizer.normalize("claude привет -с", syntax);

        assertThat(result).isEqualTo("claude привет -c");
    }

    @ParameterizedTest
    @EnumSource(ShellSyntax.class)
    void normalize_keepsRestOfLine_whenQuoteIsUnclosed(ShellSyntax syntax) {
        String result = CyrillicHomoglyphNormalizer.normalize("claude -p \"не закрыта -с", syntax);

        assertThat(result).isEqualTo("claude -p \"не закрыта -с");
    }

    // Known and accepted limitation: a real Cyrillic word made only of look-alikes.
    @ParameterizedTest
    @EnumSource(ShellSyntax.class)
    void normalize_turnsWordLatin_whenWordIsOnlyLookalikes(ShellSyntax syntax) {
        String result = CyrillicHomoglyphNormalizer.normalize("claude оса", syntax);

        assertThat(result).isEqualTo("claude oca");
    }

    @ParameterizedTest
    @EnumSource(ShellSyntax.class)
    void normalize_splitsWords_whenSeparatorIsNoBreakSpace(ShellSyntax syntax) {
        String result = CyrillicHomoglyphNormalizer.normalize("привет -с", syntax);

        assertThat(result).isEqualTo("привет -c");
    }

    @Test
    void normalize_keepsSingleQuotedText_whenSyntaxIsPosix() {
        String result = CyrillicHomoglyphNormalizer.normalize("claude 'сухое' -с", ShellSyntax.POSIX);

        assertThat(result).isEqualTo("claude 'сухое' -c");
    }

    // In cmd "'" is an ordinary character, so the word is 'сухое' with apostrophes.
    @Test
    void normalize_treatsSingleQuoteAsWordChar_whenSyntaxIsCmd() {
        String result = CyrillicHomoglyphNormalizer.normalize("claude 'сухое' -с", ShellSyntax.CMD);

        assertThat(result).isEqualTo("claude 'cyxoe' -c");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '`', textBlock = """
            POSIX | claude \\"x -с        | claude \\"x -c
            CMD   | claude ^"x -с         | claude ^"x -c
            """)
    void normalize_doesNotOpenQuote_whenQuoteIsEscapedOutsideQuotes(
            ShellSyntax syntax, String input, String expected) {
        String result = CyrillicHomoglyphNormalizer.normalize(input, syntax);

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void normalize_doesNotCloseQuote_whenPosixQuoteIsEscapedInDoubleQuotes() {
        String result = CyrillicHomoglyphNormalizer.normalize("claude \"a \\\" -с\" -с", ShellSyntax.POSIX);

        assertThat(result).isEqualTo("claude \"a \\\" -с\" -c");
    }

    @Test
    void normalize_closesQuote_whenPosixBackslashIsInSingleQuotes() {
        String result = CyrillicHomoglyphNormalizer.normalize("claude 'a\\' -с", ShellSyntax.POSIX);

        assertThat(result).isEqualTo("claude 'a\\' -c");
    }

    @Test
    void normalize_closesQuote_whenCmdCaretIsInDoubleQuotes() {
        String result = CyrillicHomoglyphNormalizer.normalize("claude \"a^\" -с", ShellSyntax.CMD);

        assertThat(result).isEqualTo("claude \"a^\" -c");
    }

    @Test
    void normalize_closesQuote_whenBackslashIsInCmdDoubleQuotes() {
        String result = CyrillicHomoglyphNormalizer.normalize("claude \"a\\\" -с", ShellSyntax.CMD);

        assertThat(result).isEqualTo("claude \"a\\\" -c");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '`', textBlock = """
            POSIX | -с\\ | -c\\
            CMD   | -с^  | -c^
            """)
    void normalize_keepsEscapeAsPlainChar_whenEscapeIsLastChar(ShellSyntax syntax, String input, String expected) {
        String result = CyrillicHomoglyphNormalizer.normalize(input, syntax);

        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest
    @EnumSource(ShellSyntax.class)
    void normalize_returnsSameText_whenTextIsAlreadyNormalized(ShellSyntax syntax) {
        String once = CyrillicHomoglyphNormalizer.normalize("сlaude \"привет -с\" привет --mоdel оса 'x -с", syntax);

        String twice = CyrillicHomoglyphNormalizer.normalize(once, syntax);

        assertThat(twice).isEqualTo(once);
    }
}
