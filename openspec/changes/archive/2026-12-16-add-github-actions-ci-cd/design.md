# Design

## Context

- Gradle 8.10.2 wrapper, `org.jetbrains.intellij` 1.17.4, Java 17. `buildPlugin` writes `build/distributions/claude-code-launcher-<version>.zip`.
- The version is a literal in `build.gradle.kts` (`version = "1.0.9"`); there is no `gradle.properties`.
- `gradlew` is committed with mode `100644`, so `./gradlew` is not executable after a checkout on Linux.
- Tags up to `v1.0.9` already exist on `origin`, pushed by hand.
- There is no `.github` directory yet.

## Goals / Non-Goals

**Goals:**
- Two small workflows with no custom secrets and no changes to the Gradle build.
- Write access to the repository limited to the release workflow.

**Non-Goals:**
- An OS matrix. The plugin has OS-specific launchers, but their unit tests use fakes, so one runner is enough.
- Backfilling releases for tags that already exist.

## Decisions

**Two workflow files.** `ci.yml` (`push` and `pull_request` on `master`, `contents: read`) and `release.yml` (`workflow_dispatch` only, `contents: write`). A single file with conditional jobs was considered; separate files keep the triggers and the permissions obvious.

**`ubuntu-latest`, Temurin JDK 17, `gradle/actions/setup-gradle`.** Linux runners are the fastest to start, and `setup-gradle` caches the wrapper and dependencies, including the large IntelliJ Platform SDK.

**Invoke the wrapper as `bash ./gradlew`.** It works regardless of the file mode. Setting the executable bit in git is the alternative, but it changes a file unrelated to the workflows.

**Read the version from Gradle** (`bash ./gradlew -q properties`, `version:` line) rather than grepping `build.gradle.kts`, so the result does not depend on how the assignment is written. An empty or `unspecified` value fails the run.

**Order in `release.yml`:** check branch → read version → check that the tag does not exist on the remote → `test buildPlugin` → check the exact zip path → check again that the tag does not exist → create the release. Cheap checks come first, and the only step that changes the repository is last. The second tag check is needed because `gh release create` reuses an existing tag and ignores `--target`; it narrows the race with a manually pushed tag to seconds but does not eliminate it.

**Create tag and release in one `gh release create` call**, with `--target "$GITHUB_SHA"`, `--title "v<version>"`, `--notes ""` and the zip as an asset. `gh` is preinstalled on GitHub runners, so no third-party release action is needed (considered: `softprops/action-gh-release`, rejected as an extra dependency holding a write token). `--target` pins the tag to the built commit even if `master` moves during the run.

**Token exposure.** `actions/checkout` runs with `persist-credentials: false`, and `GH_TOKEN` is set only on the `Publish release` step, so it is not passed to the Gradle steps. The tag checks use unauthenticated `git ls-remote`, which relies on the repository being public.

**Serialized releases.** `release.yml` uses a `concurrency` group without `cancel-in-progress`, so two clicks cannot race on the same tag.

## Risks / Trade-offs

- [Tests have only been run locally and may fail on Linux] → the first `ci.yml` run shows it; fix before the first release.
- [First build on a runner downloads several hundred MB] → `setup-gradle` cache; the cache is populated by `master` runs.
- [`workflow_dispatch` shows the **Run workflow** button only once the file is on the default branch] → the release workflow can be tried end to end only after merge.
- [`v1.0.9` already exists] → the first automated release needs the version bumped to `1.0.10` or higher.

## Migration Plan

1. Done: the workflows were pushed to `master`, `ci.yml` passed and `v1.0.9` was re-released through `release.yml` (commit `7650fd8`).
2. For the next release: bump `version`, push, then **Actions → Release → Run workflow**.

Rollback: delete the workflow files. A bad release can be deleted on GitHub together with its tag.
