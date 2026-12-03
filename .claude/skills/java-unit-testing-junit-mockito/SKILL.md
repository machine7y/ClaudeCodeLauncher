---
name: java-unit-testing-junit-mockito
description: Unit tests for Java 17+ code with JUnit 6 (or 5), Mockito and AssertJ — dependencies and the Mockito agent setup for Gradle and Maven, test class templates, which tests to write (positive, negative, equivalence classes, boundary values), mocks vs. fakes vs. lambdas, files, time, threads, global state, RxJava/Reactor streams and ViewModels, and the traps that make tests hang or pass without checking anything. Load when writing, fixing, reviewing or running such tests or adding their dependencies. Not for Kotlin, Android, Spring integration tests, TestNG or JUnit 4 projects.
---

# JUnit + Mockito + AssertJ unit tests

## Stack

| Concern | Library | Coordinates (latest on 2026-12-03) |
|---|---|---|
| Test framework | JUnit 6 (Java 17+) | BOM `org.junit:junit-bom:6.1.3`, `org.junit.jupiter:junit-jupiter`; Gradle only: `testRuntimeOnly` `org.junit.platform:junit-platform-launcher` |
| Mocks | Mockito | `org.mockito:mockito-core:5.25.0`, `org.mockito:mockito-junit-jupiter:5.25.0` |
| Assertions | AssertJ | `org.assertj:assertj-core:3.27.7` |
| RxJava 3 streams | built into RxJava | nothing to add |
| Reactor streams | reactor-test | `io.projectreactor:reactor-test`, same version as `reactor-core` |

- Setup: copy the blocks from `test-setup.gradle.kts`, `test-setup.gradle` or `test-setup-pom.xml` next to this skill,
  without their header comments. Declare dependencies the way the build already does (version catalog or
  coordinates). If the build has a convention plugin (`buildSrc`, `build-logic`) that configures tests, put the setup
  there once instead of into each module.
- JUnit 6 unless the project is already on JUnit 5, a BOM or parent pins JUnit 5, or the user asks for it. Then copy
  only the Mockito, AssertJ and agent parts and keep the project's JUnit. On JUnit 5 the `org.junit.jupiter.api.util`
  annotations (JUnit 6.1+) don't exist.
- A platform BOM or parent (Spring Boot, Micronaut, Quarkus) that already manages JUnit, Mockito or AssertJ keeps its
  versions, and a Surefire version pinned in the parent's `pluginManagement` stays too: add only the missing artifacts,
  without versions. In Gradle a `platform(...)` added to
  `testImplementation` doesn't reach the `mockitoAgent` configuration: add the same `mockitoAgent(platform(...))`.
  In Maven, drop the `mockito.version` property and the Mockito `<version>` tags if a parent defines it.
- `mockito-inline` is obsolete: the inline mock maker is the default in `mockito-core` 5. Remove it if present.
- Always add the `mockitoAgent` / `-javaagent` part, on any JDK: it is harmless on 17, on 21+ every run without it
  warns that Mockito is self-attaching, and future JDKs refuse self-attach. The agent uses the same version as
  `mockito-core`.
- Maven: if Surefire already has an `<argLine>`, append the `-javaagent` part to it instead of replacing it. If an
  `argLine` property already exists, don't add the empty one.
- Gradle: always add `junit-platform-launcher` (Gradle 9 fails without it, Gradle 8 warns). Maven: Surefire 3.0.0 or
  newer provides the launcher; don't add it.
- Existing tests in the module win: follow their conventions. If they contradict this skill, say so and ask.
- No other test libraries unless the project already has them or the user asks.

## Test class

Start from `TestClassTemplate.java` (a service with mocks) or `ViewModelTestTemplate.java` (a class whose constructor
loads data, with an RxJava state stream) next to this skill. Their rules:

- File `<ClassUnderTest>Test.java`, same package as the class under test, under `src/test/java`. Surefire runs only
  classes named `*Test`, `Test*`, `*Tests`, `*TestCase`.
- Class and test methods are package-private; test methods return `void`. JUnit doesn't run `private`, `static`
  or non-`void` test methods; at most it logs a discovery warning.
- `@ExtendWith(MockitoExtension.class)` with `@Mock` fields. Only the extension enforces strict stubs; plain
  `mock(...)` without it reports neither unused stubs nor argument mismatches.
- The class under test is built with `new` in `@BeforeEach`, after the extension has created the mocks. A field
  initializer would get `null` mocks. No `@InjectMocks`: a dependency it can't resolve stays `null` without an
  error. A class whose constructor calls a mock is created inside the test through
  `create<ClassUnderTest>()`, after its stubs.
- JUnit creates a new instance per test: no `static` mutable fields, no shared state between tests.
- Name: `<action>_<expectedResult>_when<Condition>` in lowerCamelCase parts; the action of a constructor is `init`.
  The condition names the class of input,
  not a literal value. No `@DisplayName`, no Javadoc.
- Given / when / then blocks separated by blank lines. One behavior per test. No `if`, loops or `try/catch` in a test;
  try-with-resources for `mockStatic` and a loop that builds given-data are fine.
- Test data: real instances from private static factory methods. A factory takes only the fields tests vary and fills
  the rest. Same-typed fields get different values, so a swapped or dropped field fails the comparison.

## Which tests to write

A test is written only if it catches a defect that no other test catches. Cases come from the contract first
(requirements, the user's task, Javadoc, what a dependency can return or throw), then from the code.

| The code has | Technique | Tests |
|---|---|---|
| Any behavior | Positive | One for the main scenario |
| Branches: `if`, `switch`, sealed / enum, ternary, `Optional.map/orElse`, early `return` | Equivalence classes | One per branch, with a representative value |
| Error handling: `try/catch`, validation that throws, a branch for an empty, `null` or failed dependency result | Negative | One per handling: the result, and that forbidden side effects didn't happen |
| A limit, an emptiness check, indexing, a timeout that the contract fixes | Boundary values | The last value of one class and the first value of the next |
| Only passes a dependency's result through | — | The positive test only, asserting `isSameAs` |

- Boundary pairs: `x > n` and `x <= n` → `n`, `n + 1`; `x >= n` and `x < n` → `n - 1`, `n`; `isEmpty()` → sizes 0
  and 1.
- `a && b`: both true, then each operand false on its own. `a || b`: both false, then each operand true on its own.
- No second test for another value of the same class.
- `null` is a class only where the contract allows it (`@Nullable`, Javadoc) or the code handles it. A constructor
  `Objects.requireNonNull` gets a test only when it is part of a public API contract.
- `@ParameterizedTest` (`@ValueSource`, `@CsvSource`, `@NullAndEmptySource`, `@EnumSource`, `@MethodSource`) when
  several inputs belong to one class or share one expected outcome. Cases with different outcomes are separate tests.
- No tests for interfaces, enums and records without logic, getters, or DI wiring.

## Mocks, fakes and lambdas

- Mock only direct dependencies at a boundary: repositories, gateways, API clients, DAOs. Use real records, value
  objects, mappers, collections and pure functions.
- A single-method query dependency (`Supplier`, `Function`, a one-method interface that returns a value) gets a lambda.
  A single-method callback (`Consumer`, a listener) gets a lambda that adds to a `List` the test asserts on, or a
  `@Mock` checked with `verify` if the module's tests already do that.
- A dependency with state (save, then read back) gets a fake: an in-memory implementation in `src/test`.
- Don't mock types you don't own (`HttpClient`, JDBC, `java.nio.file.Files`, third-party SDKs). Mock the project's
  interface that wraps them; the wrapper itself is tested against a real resource.
- Queries: stub with exact arguments and check the result. A stubbed call whose result the code uses is not verified
  as well: strict stubs already fail if it wasn't made with those arguments.
- Commands: `void` methods on a mock do nothing without a stub; check them with `verify(mock).save(exactArgs)`. A
  command stubbed to throw takes `any()`; its arguments are checked in the positive test.
- A dependency method that returns `Single` / `Maybe` / `Completable` / `Mono` / `Flux` / `CompletableFuture` fails
  through its value: stub `Single.error(e)`, `Mono.error(e)` or `CompletableFuture.failedFuture(e)`, never
  `thenThrow`. Unstubbed, a `Single` / `Mono` / `Flux` method returns `null`, not an empty stream, and the
  resulting `NullPointerException` can be swallowed by an error handler; a `CompletableFuture` method returns a
  future already completed with `null`. Stub every such call the path makes.
- A `void` method that should throw: `doThrow(exception).when(mock).save(args)`; `when(mock.save(...))` doesn't compile
  for `void`. A checked exception in `thenThrow` / `doThrow` only if the method declares it, otherwise Mockito fails
  with "Checked exception is invalid for this method".
- Forbidden side effects: `verify(mock, never()).save(any())`. `verifyNoMoreInteractions` only when the contract
  forbids any other call.
- `ArgumentCaptor` only for an argument the code builds internally and whose fields need separate assertions, or whose
  type has no `equals` (compare the captured value with `usingRecursiveComparison()`); use it in `verify`, never in a
  stub.
- When one argument uses a matcher, all arguments do: `eq(...)` for exact values.
- No `lenient()` and no `Strictness.LENIENT`. On `UnnecessaryStubbingException`, delete the stub, or move it from
  `@BeforeEach` into the tests that use it. `PotentialStubbingProblem` means the code called the stubbed method with
  other arguments: a bug or a wrong stub.
- No spies. If a test needs to stub part of the class under test, the class needs a seam.
- `mockStatic` / `mockConstruction` only for code that can't be injected, always in try-with-resources so the mock
  ends with the block. For other hard-to-test code, propose injecting the dependency and ask.

## Time, randomness, threads, global state

- `now()`, `UUID.randomUUID()`, `Random`: the class takes a `Clock`, `Supplier<UUID>` or `RandomGenerator` in the
  constructor; production wiring passes the real one. Tests pass `Clock.fixed(...)` or a lambda returning fixed
  values.
- Threads: the class takes an `Executor`; tests pass `Runnable::run`, so the work finishes before the call returns.
  Every `*Async` call in the class must pass that executor: one without it runs on `ForkJoinPool.commonPool()`, and the
  test is no longer synchronous. Fix or report such a call. No `Thread.sleep` in tests.
- A class that needs `ExecutorService` / `ScheduledExecutorService` gets a fake in `src/test` that runs tasks inline
  or on demand. If it only calls `execute`, propose narrowing the dependency to `Executor`.
- A test that waits on a real thread, latch or future gets
  `@Timeout(value = 5, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)`. The default thread mode only interrupts the
  test, and `join()` ignores interrupts, so the build hangs. Futures are checked with
  `assertThat(future).succeedsWithin(Duration.ofSeconds(5))` / `failsWithin(...)`, not `join()`.
- System properties: `@SetSystemProperty(key, value)`, `@ClearSystemProperty(key)` or `@RestoreSystemProperties`
  from `org.junit.jupiter.api.util` restore the original values after the test. On JUnit 5: save the value in
  `@BeforeEach`, restore it in `@AfterEach` (`System.clearProperty` when it was `null`).
- Output that depends on locale or time zone (date and number formatting, `String.format`): the class takes a `Locale`
  / `ZoneId`, or the test gets `@DefaultLocale("en-US")` / `@DefaultTimeZone("UTC")` from `org.junit.jupiter.api.util`
  (JUnit 6.1+). On JUnit 5, pass them explicitly.
- Environment variables can't be changed inside the JVM. The class reads them through an injected
  `Function<String, String>` (production passes `System::getenv`); tests pass `Map.of(...)::get`.
- A class that calls an OS facility with no seam (registry, native process): propose a seam and ask. Don't skip the
  class silently.

## Files

- `@TempDir Path tempDir` gives a fresh directory per test, deleted afterwards. Build the class under test against it,
  create preconditions with `Files`, assert on what is on disk. Each fallback branch the code has (missing file,
  malformed content) is an equivalence class.

## Reactive streams

- RxJava 3: `single.test()` / `observable.test()` returns a `TestObserver`, `flowable.test()` a `TestSubscriber` with
  the same methods. Assert `assertValues(...)`, `assertNoErrors()`, `assertComplete()` or `assertError(exception)`.
  If emissions arrive on another thread, call `awaitDone(5, SECONDS)` first. `blockingGet()` is fine for a
  synchronous `Single` whose value is then asserted with AssertJ.
- Reactor: `StepVerifier.create(flux).expectNext(...).expectComplete().verify(Duration.ofSeconds(5))`. Only the
  terminal `verify*()` subscribes; without it the test checks nothing. Without a `Duration` it waits forever on a
  stream that never completes. An endless stream ends with `.thenCancel().verify(Duration.ofSeconds(5))`. The action
  goes inside the chain, `.then(() -> viewModel.onRefreshClicked())` before the `expect*` it causes; an action before
  `verify` subscribes is lost on a hot stream (`Sinks`).
- A class that switches threads takes its `Scheduler` in the constructor. Without time-based operators, tests pass
  `Schedulers.trampoline()` (RxJava) or `Schedulers.immediate()` (Reactor).
- Time-based operators (`delay`, `debounce`, `timeout`, `interval`) get the injected scheduler as an argument. Tests
  pass a `TestScheduler` (RxJava) or `VirtualTimeScheduler.create()` (Reactor) and move time with `advanceTimeBy`.
  `trampoline()` really sleeps on `delay`; `immediate()` rejects delayed tasks.
- Hardcoded schedulers: RxJava `RxJavaPlugins.setIoSchedulerHandler(s -> …)` / `setComputationSchedulerHandler` in
  `@BeforeEach`, `RxJavaPlugins.reset()` in `@AfterEach`. Reactor time operators on default schedulers:
  `StepVerifier.withVirtualTime(() -> …)` with the class created inside the supplier. Propose injecting the scheduler
  in both cases.
- Subscribe before the action. A `BehaviorSubject` / replaying stream first emits its current value; assert it too.
- RxJava sends errors that can't reach a subscriber (`subscribe(...)` without an error consumer, an error after
  dispose or after termination) to `RxJavaPlugins.onError`, which only prints them. In tests of such code, collect them
  with `RxJavaPlugins.setErrorHandler` and assert the list is empty; reset in `@AfterEach`.

## ViewModels and presenters

- Build the ViewModel with mocked use-cases or repositories, drive it through its public event methods, assert the
  resulting state (getter, property value or the stream via `TestObserver`).
- UI-thread hops (`Platform.runLater`, `SwingUtilities.invokeLater`) go through an injected `Executor`; tests pass
  `Runnable::run`. JavaFX properties work without the toolkit; `Platform.runLater` and `Node` don't.
- No View classes (JavaFX `Node`, Swing `JComponent`) in unit tests: they belong to TestFX or AssertJ-Swing tests.

## Assertions (AssertJ)

- `assertThat(actual).isEqualTo(expected)` on whole objects. Classes without `equals`:
  `usingRecursiveComparison().isEqualTo(expected)`, ignoring only fields that really vary (generated ids,
  timestamps). `BigDecimal`: `isEqualByComparingTo`. Floating point: `isCloseTo(expected, within(1e-9))`. Lists:
  `containsExactly` (order matters) or `containsExactlyInAnyOrder`. `Optional`: `contains` / `isEmpty`.
- Exceptions: `assertThatThrownBy(() -> <only the call under test>)` followed by a specific type or identity check. A
  stubbed exception compares by identity: `isSameAs(exception)`, or `.cause().isSameAs(exception)` when wrapped. An
  exception the code creates: check `isInstanceOf` and `hasMessage` when the message is part of the contract.
- Code that catches `Exception` also catches Mockito's `PotentialStubbingProblem` and the `NullPointerException` of a
  missing stub, so its negative tests check the stubbed instance in the result, not just "an error happened". If the
  result doesn't carry the exception (returns `false`, empty, or only logs), the test also checks with
  `verify(mock).call(exactArgs)` that the call stubbed to throw was made.
- Code that catches `InterruptedException` gets a test that the interrupt flag is restored: stub the blocking call to
  throw it, and make `assertThat(Thread.interrupted()).isTrue()` the first assertion. It also clears the flag, which
  would otherwise leak into later tests on the same thread.
- A project that uses only JUnit assertions keeps them: `assertEquals(expected, actual)` (expected first),
  `assertThrows` with the specific exception type.

## Traps that make a test hang or pass without checking anything

- `org.junit.Test` (JUnit 4) on a method in a JUnit 6 module: the test is never run, unless `junit-vintage-engine`
  is on the classpath.
- `assertThat(x)` with no assertion method after it.
- `assertThatThrownBy` / `assertThrows` checking only `Exception` or `RuntimeException`: it passes on the
  `NullPointerException` of a missing stub.
- An unstubbed mock returns `null`, `0`, `false`, empty collections, `Optional.empty()` and a `CompletableFuture`
  completed with `null`. A negative test can pass
  through this default instead of the intended branch: stub the case the test is named after.
- A `StepVerifier` chain without a terminal `verify*()`, a `TestObserver` without an `assert*()`.
- Asserting that something did not happen while the work still runs on another thread: make it synchronous first
  (`Runnable::run`, trampoline scheduler).
- Hangs: `join()` or `StepVerifier.verify()` without a time limit on work that never completes.
- `@Disabled`, deleted asserts or a loosened expected value to make a run green.

## Running and reporting

- Gradle: `./gradlew :<module>:test --tests "<package>.<ClassUnderTest>Test"` (`:<module>:` only in a multi-project
  build); add `--rerun` when nothing changed
  since the last run. Maven: `./mvnw test -Dtest=<ClassUnderTest>Test`; in a multi-module build
  `./mvnw test -pl <module> -am -Dtest=<ClassUnderTest>Test -Dsurefire.failIfNoSpecifiedTests=false`. Use the wrapper
  if present, else `gradle` / `mvn`. Give the command a timeout of 10 minutes, so a hung test can't block the session.
- "0 tests" or "No tests found" is a failure: check class name, imports and test method signatures.
- Report the real result: passed and failed counts and failure output.
- A test that exposes a bug stays failing: report it and ask. An expected value changes only when the user's task
  changed that behavior.
