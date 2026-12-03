---
name: java-style
description: Code style, formatting and naming conventions for plain Java projects — 120-char line limit, file size limits per file type and how to split large files, alphabetical imports without wildcards, 8-space continuation indent, mandatory braces, blank-line rules, collection type suffixes, reactive-type suffixes (Observable/Completable/Single, not "Stream"), role suffixes (UseCase/Repository/DataSource/Mapper/Factory), no I-prefix and no bare Impl, final fields instead of uninitialized ones, records over hand-written POJOs, null-free state with Optional only as a return type, no empty catch blocks, parameterized logging, and no hardcoded strings, keys, timeouts or magic numbers. Use this skill whenever writing, generating, refactoring, splitting or reviewing Java code — apply it even when the user does not explicitly ask about code style.
---

# Java Style

Code formatting conventions for Java projects (not Android).

Base language version — **Java 17+**. Rules about `record`, `switch` expressions, `sealed` and text blocks don't apply to Java 8/11 projects — there, plain classes and `switch` statements remain in their place; everything else still applies unchanged.

## How to apply

- **When writing new code** — follow silently, don't comment on every rule.
- **During review/refactoring** — name the specific rule that was broken and give the fixed fragment right away, not a general "this could be improved".
- **On conflict with existing code in a file** — consistency within the project wins. If the file already uses a different style, say so first and ask: bring the file to the convention, or continue in its current style.
- The rules below are about formatting. They don't excuse worse architecture: if a rule and common sense disagree, pick common sense and explain why.

---

## Formatting

### Base parameters

- Maximum line length — **120** characters. This is also the decision point: if a call doesn't fit in 120, it breaks into a column per the rule below.
- Body indent — 4 spaces, continuation indent — **8 spaces**. The different size keeps a wrapped argument from visually blending into the block body.
- No tabs.
- Imports are sorted **alphabetically as one list**, without splitting into `java`/`javax`/`org`/`com` groups and without blank lines inside the list. `import static` is pulled out as a separate block **after** regular imports, separated by one blank line.
- Wildcard imports (`import java.util.*`) are fully forbidden, including static ones. The IDE's "collapse into a star after N classes" threshold is set to a deliberately unreachable value (999).

```java
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.example.user.User;
import org.example.user.UserRepository;

import static java.util.stream.Collectors.toList;
```

### Call arguments and declaration parameters

A call or declaration is written on one line as long as it fits within 120 characters. Wrapping is a last resort, not a stylistic device: wrap only once the limit is exceeded, with an 8-space indent.

A trailing comma is **invalid** in Java argument and parameter lists (allowed only in array initializers and enum constant lists) — don't add one.

#### There are no named arguments — and that changes the rule

In Kotlin, a long call is fixed with named arguments. Java has no such mechanism, so **the signature gets fixed, not the formatting**. Signs a method/constructor is due for a rework:

- more than 3–4 parameters in a row;
- two or more parameters of the same type next to each other (`String, String` — they'll get swapped by mistake and the compiler won't notice);
- a boolean literal in an argument at the call site.

A signature with many fields is restructured through a builder or a record parameter, wrapped with an 8-space continuation indent:

```java
Report report = Report.builder()
        .userId(userId)
        .visibility(Visibility.PUBLIC)
        .retention(Duration.ofDays(30))
        .build();
```

A parameter that's genuinely boolean and can't be reworked (foreign API) — an inline comment naming the parameter is acceptable; it's visible in a GitHub diff, where IDE hints aren't:

```java
scheduler.schedule(task, /* runImmediately = */ true);
```

### Braces

Braces are used **always**, even for a single-statement body. Java has no `if` as an expression, and a brace-less single-line `if` breaks on the very first edit and produces classic bugs.

```java
if (!state.isReady()) {
    return Result.skipped();
}
```

### Blank lines

A blank line goes as the first line of a class body and as the first line of a nested/static constants block body.

Order of class members: constants → fields → constructors → public methods → private methods → nested types. A helper method lives below the method that calls it.

```java
public final class UserRepository {

    private static final int CACHE_LIMIT = 100;

    private final UserApi api;
    private final Map<String, User> cache = new ConcurrentHashMap<>();

    public UserRepository(UserApi api) {
        this.api = Objects.requireNonNull(api, "api");
    }

    public User getUser(String id) {
        return cache.computeIfAbsent(id, api::loadUser);
    }
}
```

### Comments

Comment what can't be inferred from the code: non-obvious logic, gotchas, bug workarounds, reasons "why this way and not the obvious way". Don't restate in a comment what the code already says (an increment comment above `counter++`, a "gets the user" comment above `getUser()`).

Javadoc — only for public API (a library, a module read from outside). A stub Javadoc that just repeats the method name is clutter — don't write it.

---

## Naming

### Classes and files

The suffix reflects the architectural role and goes at the end of the name: `UseCase`, `Interactor`, `Service`, `Repository`, `DataSource`, `Mapper`, `Factory`, `Builder`, `Provider`, `Handler`, `Listener`, `Configurer`, `Config`, `Exception`. A class named after its role but missing the suffix (`UserProfileGetter` instead of `GetUserProfileUseCase`, `UserRemote` instead of `RemoteUserDataSource`, `UserNotFound` instead of `UserNotFoundException`) is a violation regardless of how descriptive the rest of the name is.

`Interactor` is a synonym for `UseCase` from Clean Architecture terminology (Uncle Bob) and is common in Java/Android projects with `domain`/`data`/`presentation` layers; don't treat it as a violation if the project has already adopted this term. `Configurer` is for a class that doesn't hold configuration data but applies it to a passed-in object (an analog of Spring's `WebMvcConfigurer`); don't confuse it with `Config` (a passive settings holder).

A long, clear name beats a short, cryptic one. `GetActiveSubscriptionsUseCase` is better than `GetSubsUC`. Abbreviations are allowed only when generally accepted (`id`, `url`, `api`, `db`, `io`). Acronyms in names are treated as ordinary words: `HttpClient`, `UserId`, not `HTTPClient`, `UserID`.

### Interfaces and implementations

- Don't use the `I` prefix (`IUserRepository`) — that's Hungarian notation from C#, not accepted in Java.
- The `Impl` suffix is a sign the implementation has nothing distinguishing it from the interface. The implementation's name should say **exactly what** distinguishes it: `JdbcUserRepository`/`InMemoryUserRepository` implementing `UserRepository`, not `UserRepositoryImpl`.
- If an interface has exactly one implementation and a second isn't planned, the interface is usually unnecessary altogether. `UserRepository` + `UserRepositoryImpl` as a pair is a typical case of an interface set up "for mocking", even though the class itself can be mocked too. Worth raising this during review.

### Manager, Helper, Utils

`Manager` and `Helper` aren't roles — they're a sign the responsibility isn't defined. Use them only when you genuinely can't name it more specifically, and flag that during review.

`Utils` is more honest in Java than in Kotlin: there are no extension functions, and a class with static methods is the only way to pull out a pure transformation. So `StringUtils`, `CollectionUtils` are legitimate, but with constraints:

- the class is `final`, the constructor `private`, only `static` methods, no state;
- the name describes **the type the methods operate on** (`DurationUtils`), not the project or the layer (`AppUtils`, `CommonUtils`, `Helper` — forbidden);
- a method that operates on a domain type lives on that type itself, not in `Utils`.

### Variables, fields, constants

- Variables and fields — `lowerCamelCase`; methods — a verb in `lowerCamelCase`.
- Constants (`static final` with an immutable value) — `UPPER_SNAKE_CASE`. `static final List<String> names = new ArrayList<>()` is not a constant — the reference is immutable but the content isn't; either make it genuinely immutable (`List.of(...)`) or don't name it in UPPER_SNAKE.
- Booleans — `isActive`, `hasItems`, `canRetry`, no negation in the name (`isNotEmpty` leads to `!isNotEmpty()`).
- Type parameters — `T`, `E`, `K`, `V`, `R`; for several meaningful ones, don't use a short word in UpperCamelCase — better to avoid piling up `T1`, `T2` and reconsider the generic instead.
- Don't use an `m_`/`_` field prefix; to resolve a conflict with a constructor parameter — `this.field = field`.

### Collections and wrappers

The suffix is the container type, not the English plural: `List<User> userList`, `Set<User> userSet`, `Map<String, User> userMap`, `Optional<User> userOptional`, `CompletableFuture<List<User>> userListFuture` — not `users` or `usersList`.

Exception — lambda parameters and local variables inside chains (`user`, `item`), where the type is obvious from context.

For a `Map`, the name should read both type parameters if the key isn't obvious: `userMap` for `Map<String, User>` is enough, but `Map<UserId, List<Order>>` is `ordersByUser` or `userOrderListMap`, not `orderMap`.

### Reactive types (RxJava/Reactor)

A method, field, or parameter that returns/holds a reactive type is named after that type, not the generic word `Stream` (which in Java is already taken by `java.util.stream.Stream` and means something else): `Observable<Long> elapsedSecondsObservable()`, `Observable<Boolean> runningObservable()`, not `elapsedSecondsStream()`/`runningStream()`.

For `Completable`/`Single` the suffix is usually redundant if the name is already an action verb (`saveGroup`, `getGroups`, `logElapsedSeconds`) — the type is visible in the signature, no need to add `...Completable`/`...Single`. The suffix matters specifically for `Observable`/`Flowable`, where without it it's unclear whether it's a one-off value or a stream over time.

---

## Code structure

### final and immutability

- Fields are `final` by default. A non-`final` field should be a deliberate decision (genuinely mutable state), not a consequence of "it just ended up that way".
- A class not designed for inheritance is `final`.
- Local variables and parameters are **not** marked `final`: a lot of noise, almost no benefit.
- A collection handed out or received from outside and stored in a field is copied/wrapped: `List.copyOf(input)`. Otherwise the calling code changes your state behind the API's back.

A separate trap that leaves a field non-`final` through no fault of its own: a base class calls an overridable method (`initXxx()`, `configure()`) from **its own** constructor to give a subclass an extension point. At the time of that call the subclass's own field initializers haven't run yet, so the fields this method fills can't physically be `final` and can't be set any earlier. That's not a reason to write an empty `if (field == null)` check — it's a reason to separately ask during review whether, instead of calling from the constructor, the already-ready values could be passed in through constructor parameters (builder/factory method) instead, and only if that's architecturally more expensive, leave it as a documented exception with a comment explaining why the field isn't `final`.

### Lazy initialization

Java has no `by lazy`, and a manual `if (field == null)` check in multithreaded code is already a bug (even `volatile` doesn't save it without proper double-checked locking).

Order of preference:

1. Ordinary initialization in the constructor — if creation is cheap. In 90% of cases "expensive" turns out to be an unmeasured assumption.
2. Genuinely expensive and not always-needed initialization — the holder idiom (for statics) or a memoized `Supplier` (for instance fields).

```java
private static final class Holder {

    static final HeavyIndex INSTANCE = HeavyIndex.build();
}
```

```java
private final Supplier<UserAdapter> adapter = memoize(() -> new UserAdapter(this::onUserClick));
```

The static holder's initialization is guaranteed by the JVM, no synchronization needed in code. The analog of `lateinit` is an uninitialized non-`final` field, acceptable only where a framework sets the value (field injection in Spring/Guice/CDI, `@BeforeEach` in tests) — in every other case, a constructor.

Even for DI, **constructor injection is preferred** over field injection: the field stays `final`, the object can't be created half-assembled, and the class can be tested without a container.

```java
private final Analytics analytics;

public ReportService(Analytics analytics) {
    this.analytics = Objects.requireNonNull(analytics, "analytics");
}
```

### Reuse

Extract repeated logic: pure transformations go into a static method of a utility class or onto the domain type itself; work with shared state goes into a separate class with a meaningful role.

Extract starting from the second repetition, not "for the future". A method with one call site and no chance of a second one only smears logic across the project.

### return

Don't scatter `return` throughout a method's body. Acceptable shape: guard conditions on top, the main result at the bottom.

```java
Result handle(State state) {
    if (!state.isReady()) {
        return Result.skipped();
    }
    if (state.getItemList().isEmpty()) {
        return Result.empty();
    }

    List<Processed> processedList = state.getItemList().stream()
            .map(this::process)
            .toList();
    return Result.success(processedList);
}
```

If an early exit is needed inside a loop — `anyMatch`/`noneMatch`/`findFirst` and return the result at the bottom, rather than a bare `return` from inside the loop body.

### null

Avoid `null` as a regular state. `null` is justified only when its absence would complicate the code (an external API, a genuinely optional model field).

Instead of nullable fields — default values: an empty collection, an empty string, `false`.

```java
List<User> getUserList();

record ScreenState(List<User> userList, String error, boolean isLoading) {

    static ScreenState empty() {
        return new ScreenState(List.of(), "", false);
    }
}
```

Rules about `Optional`:

- `Optional` is **only a return type**. Not a field, not a method parameter, not a collection element. `Optional` doesn't serialize and adds a second way to express absence (`null` instead of `Optional.empty()`).
- `.get()` and `.orElseThrow()` without justification are Java's equivalent of `!!`. Use `map`/`flatMap`/`orElse`/`orElseGet`/`ifPresent`.
- For collections, `Optional` is never needed: an empty collection already expresses "nothing here".

Check constructor and public method arguments with `Objects.requireNonNull(x, "x")` — the failure happens at the point garbage was passed in, not three layers down.

If the project has nullability annotations (JSpecify, `org.jetbrains.annotations`) — apply them consistently: mark `@Nullable`, treat non-null as the package-level default. Half-applied annotations are worse than none: they give a false sense of having been checked.

### Exceptions

- An empty `catch` is forbidden. If an exception is genuinely ignored — a comment explaining why is mandatory.
- Don't swallow an exception into a log and carry on as if nothing happened: either handle it or rethrow it.
- When wrapping — preserve the cause: `throw new ReportException("...", e)`, not `throw new ReportException(e.getMessage())`.
- Don't catch `Exception`/`Throwable` with a broad gesture, except at top-level boundaries (a request handler, a worker's entry point).
- Don't use exceptions for flow control: `NumberFormatException` instead of upfront validation isn't validation.
- Resources — only via try-with-resources; don't write a manual `finally { close(); }`.

### Records, switch and text blocks

- A data carrier with no behavior — a `record`. There's no need to hand-write a POJO with getters, `equals`, `hashCode`, `toString`.
- If a class isn't a `record` and `equals` is overridden — `hashCode` is mandatory right next to it; order in the file: `equals`, `hashCode`, `toString` in a row.
- If a `record` has **more than 3 fields**, each field is written on its own line with an 8-space continuation indent, regardless of whether the declaration would fit in 120 characters — that way the field list reads as a column instead of blending into one line. At 3 fields or fewer — one line.
- An empty `record` body (no extra methods/compact constructor) — braces `{ }` on one line, not stacked. This holds even when the field list is already broken across lines per the rule above.

```java
record Point(int x, int y) { }

record ScreenState(
        List<User> userList,
        String error,
        boolean isLoading,
        boolean isRefreshing) { }
```

- `switch` over an enumerable set — an arrow expression, no `default` for an `enum` (so the compiler reminds you about a new constant). Don't write the old `switch` with `case:`/`break`: falling through via a missing `break` is a source of bugs.
- Multiline literals (SQL, JSON, templates) — a text block, not concatenation with `\n`.

### var

`var` — only when the type is obvious from the right-hand side and it makes the line shorter (`var userMap = new HashMap<String, User>()`, `var reader = new BufferedReader(new FileReader(path))`). Not when the right-hand side is a method call whose return type isn't already clear to the reader from its name and context.

### Logging

A parameterized call, not concatenation, so the string isn't built if the level is disabled: `log.debug("User {} loaded in {} ms", userId, elapsedMillis)`, not string concatenation with `+`.

Passwords, tokens, and personal data never go into the log. `System.out.println` is absent from production code.

### Hardcoding

Strings, keys, URLs, timings, and limits aren't written inline at the point of use.

| What | Where |
|---|---|
| User-facing strings, i18n | `ResourceBundle` / `*.properties` in `src/main/resources` |
| Hosts, URLs, credentials, pool sizes | external configuration (`application.yml`, env), not in code |
| Map keys, header names, property keys | `private static final String` next to where it's used |
| Timings, limits, "magic numbers" | `private static final` with a descriptive name |
| Time units | `Duration`/`ChronoUnit`, not `long millis` |

There are practical exceptions to the i18n and `Duration` lines:

- A small single-user/single-locale utility (no i18n requirement, none foreseen) doesn't have to set up a `ResourceBundle` for a dozen strings on buttons. Spreading UI strings across properties files makes sense once more than one language is expected, or once there's an order of magnitude more strings. **The exception removes only the `ResourceBundle` requirement, not the requirement to lift the string into a constant** — the literal still isn't written at the point of use, it's raised into a `private static final String` next to the class's other constants. This holds even for strings that appear only once in the file: the constant gives it a name, not protection against duplication.
- `Duration`/`ChronoUnit` can't be applied literally when the receiving API itself takes `long`/`int` milliseconds (e.g. `javax.swing.Timer`, `Thread.sleep`). In that case, keep a named `long` constant with a `_MILLIS` suffix in its name rather than inventing a round-trip conversion.

```java
private static final String HEADER_REQUEST_ID = "X-Request-Id";
private static final Duration SEARCH_DEBOUNCE = Duration.ofMillis(300);
private static final String BUTTON_COPY = "Copy";

copyButton = new Button(BUTTON_COPY);
```

Exception — technical strings that are never shown to the user and are used only once (log tags next to their declaration, values from generated build constants).

---

## Packages and files

- Package name — lowercase, one word, no underscores or camelCase: `org.example.userprofile`, not `org.example.user_profile`.
- Packages are sliced by feature, not by class type. `order/OrderRepository` is better than `repository/OrderRepository`: removing a feature deletes one directory instead of scattered pieces across seven. Exception — a project deliberately built in Clean Architecture layers (`domain`/`data`/`presentation` at the top level, the feature inside each layer): that's also a legitimate, widely accepted variant, not a violation; don't force a move to feature-first just for this rule.
- One public class per file, the file name matches the class name. Package-private companion classes in the same file are acceptable if they're genuinely an implementation detail of their neighbor.
- Files under `src/main/resources` — `snake_case` or `kebab-case`, consistent within the project; the name describes the content, not the consuming feature.

---

## File size

Count physical lines of the file (`wc -l`): package, imports, comments and blank lines included.

### Limits by file type

| File | Check at | Split at |
|---|---|---|
| UseCase, Interactor | 150 | 200 |
| Test class | 700 | 1000 |
| Any other file with logic: Service, Controller, Repository, DataSource, Handler, Listener, Swing/JavaFX panel, window or dialog | 300 | 600 |

- **Check at** — confirm the file has one responsibility. If it has two or more, split it now.
- **Split at** — splitting is required, unless the file is homogeneous or generated.

The limits are tighter than Sonar's S104 (750 lines of code, blanks and comments not counted) and Checkstyle's `FileLength` (2000 lines) on purpose: an agent reads whole files into context, and in a long file an edit more often lands on the wrong one of several similar blocks.

### Homogeneous files

A file is homogeneous when all three hold:

1. It is a sequence of entries of one kind: fields, constants, enum constants, `switch` arms, permitted subtypes of a sealed type, accessors, annotated declarations (`@GET`, `@Query`, `@Bean`, `@Provides`).
2. Each entry is self-contained: changing one doesn't require reading the others.
3. Each entry is a single expression, statement or call — however many lines its column layout takes — or a nested `switch` whose arms meet the same rule (a state × event table). A method entry (accessor, `@Bean`, `@Provides`) has a body of one `return` or one assignment. No `if`, loops, `try` or local variables inside an entry.

A homogeneous file has no line limit while all its entries belong to one scope:

| File | Scope of one file |
|---|---|
| Mapper | one source type to one target type, with their nested types |
| DTO, JPA entity, protobuf or JSON model | one external schema |
| State machine, reducer | one flow |
| Sealed hierarchy: events, commands, errors | one hierarchy |
| Constants class, enum, keys | one domain |
| `switch` lookup table: enum → value | one enum |
| DI configuration: Spring `@Configuration`, Guice or Dagger module | one feature or layer |
| HTTP client interface (Retrofit, Feign, JAX-RS), Spring Data repository, DAO | one backend resource, one table |
| Test fixtures, fake data | one model |

- An entry breaks rule 3 → its body moves into a named private method. Once these methods push the file past 600 lines, they move into a separate class with a role suffix; the table itself stays.
- Entries of different scopes mix → split by scope. Permitted subtypes of a sealed type may move to separate files: the same package if the code is in the unnamed module, the same module if it is in a named one. The sealed type then lists them in `permits`.

A DTO's or entity's field count follows the external schema. Domain models and UI state have no such reason: from 15 fields up, group fields that are read or updated together into nested records. A flat model stays flat only when no such group exists.

Generated code isn't counted and isn't split by hand: build output and any source produced by a tool, even when it is committed to the repo.

### How to split

Split by responsibility: each new file has one role and a name with its role suffix.

| File over the limit | What moves out |
|---|---|
| Service | each business operation → its own UseCase; conversion → Mapper; calls to an external system → DataSource |
| Controller | each group of endpoints → its own Controller; business logic → Service or UseCase; DTO ↔ domain conversion → Mapper |
| Repository | each data source → its own DataSource; conversion → Mapper |
| UseCase | each operation → its own UseCase; the original keeps only the orchestration |
| Swing/JavaFX panel, window, dialog | each independent section → its own component class in the same package; event reactions → a Handler or Listener; business operations → UseCase |
| Test class | each tested behavior → `<Subject><Behavior>Test`; shared setup → static factory methods in a `<Model>Fixtures` class. If the subject is over its own limit, split the subject first |

Forbidden ways to shrink a file:

- cutting by line count into numbered parts;
- moving part of a class into an abstract base class or into `default` methods of an interface only to shorten it;
- moving a class's private methods into a static utility class only to shorten the class;
- dump classes: `*Helper`, and `*Utils` named after a project or layer instead of a type.

### When a limit is hit

- **New code** — lay out the files so that none passes its split threshold.
- **Adding to a file past its split threshold, or pushing it past** — put the new code into a new file by responsibility. Don't restructure the existing code without a request: report the file's line count and propose the split.
- **Review** — name the file, its line count, the threshold and the split by responsibility.

---

## Review checklist

Go through this list before handing off code:

1. No line longer than 120 characters; imports sorted alphabetically as one list, static ones as a separate block after, no wildcard imports.
2. Calls wrap only once they exceed 120 characters, 8-space continuation indent; no trailing commas.
3. No signatures with boolean flags or long lists of same-typed parameters; use an enum or builder where needed.
4. Braces are present everywhere, including single-line `if`.
5. A blank line at the start of a class body; member order — constants → fields → constructors → public → private → nested types.
6. Collections carry a type suffix (`List`/`Set`/`Map`), not an "s".
7. Classes carry the correct role suffix; no `I` prefixes, no bare `Impl`, no unnamed `Manager`/`Helper`/`AppUtils`.
8. Fields are `final`; uninitialized fields exist only under framework field injection, and are better reworked into constructor injection.
9. No manual lazy initialization via `if (field == null)`.
10. `Optional` only as a return type; no unchecked `.get()`; collections are returned empty, not `null`; arguments are checked with `requireNonNull`.
11. No empty or "swallowing" `catch`; exception cause preserved; resources in try-with-resources.
12. `return` only at the top (guard) and at the bottom (result).
13. No hardcoded strings, keys, timeouts, "magic numbers"; time is `Duration`, not `long`. String literals (including UI text without i18n) are raised into `private static final String`, not left at the point of use.
14. Logging is parameterized, no `System.out`, no secrets.
15. Comments explain "why", not restate "what"; no Javadoc stubs.
16. A `record` with more than 3 fields — each field on its own line; empty `record` body — `{ }` on one line.
17. No file past its split threshold, except homogeneous and generated ones; a file past its check threshold has one responsibility.
