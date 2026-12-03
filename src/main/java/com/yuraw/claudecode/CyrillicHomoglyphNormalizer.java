package com.yuraw.claudecode;

import java.util.Map;

import static java.util.Map.entry;

// Fixes a common typo on Russian keyboard layouts: letters like Cyrillic
// 'с' (U+0441) are visually identical to Latin 'c' (U+0063) but are a
// different character, so a CLI parses "-с" as an unknown flag instead of
// "-c".
//
// Only unquoted words that turn fully Latin are changed ("-с", "сlaude",
// "--mоdel"). Quoted text (a prompt, as a rule) is kept exactly as typed, and
// so is an unquoted word with any Cyrillic letter that has no Latin twin
// ("привет"): that is real Russian text, not a wrong-layout typo. A Cyrillic
// word made only of look-alikes ("оса") is still turned Latin; such words are
// rare unquoted in a command line.
public final class CyrillicHomoglyphNormalizer {

    private static final Map<Character, Character> LOOKALIKE_MAP = Map.ofEntries(
            entry('А', 'A'), entry('В', 'B'), entry('Е', 'E'), entry('К', 'K'), entry('М', 'M'),
            entry('Н', 'H'), entry('О', 'O'), entry('Р', 'P'), entry('С', 'C'), entry('Т', 'T'),
            entry('У', 'Y'), entry('Х', 'X'),
            entry('а', 'a'), entry('е', 'e'), entry('о', 'o'), entry('р', 'p'), entry('с', 'c'),
            entry('у', 'y'), entry('х', 'x'));

    private static final int ESCAPE_PAIR_LENGTH = 2;

    private CyrillicHomoglyphNormalizer() {
    }

    public static String normalize(String input) {
        return normalize(input, ShellSyntax.forCurrentOs());
    }

    // Words are split by whitespace and quote boundaries; an unclosed quote
    // runs to the end of the line. Escape pairs are copied as they are and
    // never open or close a quote.
    public static String normalize(String input, ShellSyntax syntax) {
        StringBuilder result = new StringBuilder(input.length());
        StringBuilder word = new StringBuilder();
        char openQuote = ShellSyntax.NO_QUOTE;
        int index = 0;
        while (index < input.length()) {
            char ch = input.charAt(index);
            boolean isEscapePair = syntax.isEscape(ch)
                    && syntax.isEscapeActive(openQuote)
                    && index + 1 < input.length();
            int consumedLength = isEscapePair ? ESCAPE_PAIR_LENGTH : 1;
            String consumed = input.substring(index, index + consumedLength);
            if (openQuote != ShellSyntax.NO_QUOTE) {
                result.append(consumed);
                if (!isEscapePair && ch == openQuote) {
                    openQuote = ShellSyntax.NO_QUOTE;
                }
            } else if (isEscapePair) {
                word.append(consumed);
            } else if (syntax.isQuote(ch) || isWhitespace(ch)) {
                result.append(replaceInWord(word.toString())).append(ch);
                word.setLength(0);
                if (!isWhitespace(ch)) {
                    openQuote = ch;
                }
            } else {
                word.append(ch);
            }
            index += consumedLength;
        }
        return result.append(replaceInWord(word.toString())).toString();
    }

    // Same set as Kotlin's Char.isWhitespace(), which the plugin used before:
    // it also counts no-break spaces as word separators.
    private static boolean isWhitespace(char ch) {
        return Character.isWhitespace(ch) || Character.isSpaceChar(ch);
    }

    private static String replaceInWord(String word) {
        StringBuilder replaced = new StringBuilder(word.length());
        for (char ch : word.toCharArray()) {
            replaced.append(LOOKALIKE_MAP.getOrDefault(ch, ch));
        }
        boolean hasCyrillicLeft = replaced.chars()
                .anyMatch(ch -> Character.UnicodeBlock.of(ch) == Character.UnicodeBlock.CYRILLIC);
        return hasCyrillicLeft ? word : replaced.toString();
    }
}
