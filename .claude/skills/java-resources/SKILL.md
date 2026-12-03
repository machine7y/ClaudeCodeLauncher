---
name: java-resources
description: Working with resource files in a plain Java project (Maven/Gradle) — location and classpath-only access, .properties + ResourceBundle for UI strings, encoding, ResourceBundle pitfalls, separate files for SQL/templates instead of text in code. Load when adding, reading, or refactoring files in src/main/resources, when extracting UI strings into i18n, when working with ResourceBundle/.properties, or when storing SQL/templates separately from code.
---

# Resources in a Java Project

## Location and access

Standard layout: `src/main/resources` (test resources — `src/test/resources`). All
contents land at the root of the classpath and inside the jar/war — after the build
these files are not sitting on disk next to the class files.

Rule without exceptions: resources are read only through the classpath —
`Class#getResourceAsStream`, `Class#getResource`, `ResourceBundle.getBundle(...)`.
Never through `new File(...)` or an absolute/relative disk path — such code works in
the IDE (where the classpath matches the file layout) and breaks once packaged into a
jar.

The path to a resource is a named constant `private static final String ..._RESOURCE`
next to its use site, not a string literal at the `getResourceAsStream` call itself.

Resource file names — `snake_case` or `kebab-case`, consistent within the project; the
name describes the content, not the consuming feature.

## UI strings: .properties + ResourceBundle

The bundle's base (fallback) file and its localized variants sit together under
`src/main/resources/i18n/`: the base file has no locale suffix, localized ones carry a
`_<ISO 639-1 language code>` suffix (optionally also `_<country code>`). A missing
file for a given locale is the normal case — the base file is used instead.

Keys are hierarchical, dot-separated, from the general area of responsibility down to
the specific one — not alphabetical, not a sequence number. A key must not duplicate
its own value verbatim — once the text changes, such a key starts lying. The same key
is never reused across UI spots with different meaning: the text may coincide in one
language and need different words in another.

A bundle is obtained through `ResourceBundle.getBundle(baseName, locale)`. Variable
substitution happens only through `MessageFormat`/`{0}`, `{1}`, never string
concatenation: word order and grammatical case differ between languages, and
concatenation breaks the moment the text is translated into another language.

## Encoding and escaping

Java 9+: `.properties` bundles are read as UTF-8, so Cyrillic and any other text can
be written directly, unescaped. Java 8 and below: ISO-8859-1 only, non-ASCII
characters must be escaped as `\uXXXX` (`native2ascii`).

Separately from file encoding, a value's own special characters are escaped: `=`,
`:`, `\`, and leading whitespace — with a backslash; a line break inside a value is
`\n`; continuing a value onto the next file line is a trailing backslash.

## ResourceBundle pitfalls

- **Fallback to the JVM's locale, not to the base file.** When a file for the
  requested locale is missing, `ResourceBundle.getBundle` can in some resolution
  chains fall back to the system locale's bundle before the base one — behavior then
  differs between a developer's machine and production. Where this matters, use
  `ResourceBundle.Control.getNoFallbackControl(...)` or pin the locale explicitly
  (`Locale.setDefault`, passing `Locale` as a parameter).
- **Bundles are cached for the process lifetime.** Hot-reloading text without a
  restart needs an explicit `ResourceBundle.clearCache()` or a framework equivalent.
- **No type safety on keys.** A typo in a key string is a runtime
  `MissingResourceException`, not a compile error. An acceptable trade-off for a small
  set of strings; for a larger project, consider generating constants from
  `.properties` with a build tool.
- **Modular project (JPMS, `module-info.java`).** A bundle from another module is not
  visible by default — the owning module must either open the package (`opens`) or
  expose a `ResourceBundleProvider` via `provides ... with ...`.

## Plurals

The JDK's built-in `ChoiceFormat`/`{0, choice, ...}` can technically handle
pluralization, but for languages with several plural forms (1/2/5, plus a separate
form for 21) it is awkward and easily produces the wrong form. Pulling in a library
for this (ICU4J and its plural syntax) is only justified when the project genuinely
has multiple locales with such forms; for a single-language interface it is not
needed.

## Non-UI text: SQL, templates, emails

Long or multiline non-UI text does not belong in `.properties` — escaping line breaks
with backslashes is unreadable. Such text is a separate file with an extension that
reflects its format (`.sql`, `.html`, `.json`), not a text value inside a bundle. It is
read the same way as any other resource — via `getResourceAsStream`, with the content
turned into a string via `readAllBytes()` in `StandardCharsets.UTF_8`.

A short fragment that isn't reused across classes — on Java 15+, keep it as a text
block (`"""`) directly in the code: a separate file for a couple of lines of text adds
an indirection without a benefit.

## Common mistakes

- Hardcoding UI strings "until localization is needed" — moving them into a bundle
  later costs more than writing to it from the start.
- One resource file for the whole project instead of splitting by module/feature.
- Reading a resource through `File`/an absolute path instead of the classpath — works
  in the IDE, breaks after the jar is built.
- A key that duplicates its value verbatim, or one key reused for UI spots with
  different meaning.
