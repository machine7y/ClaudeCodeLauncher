# Tasks

## 1. Test workflow

- [x] 1.1 Create `.github/workflows/ci.yml`: triggers `push` and `pull_request` on `master`, `contents: read`, `ubuntu-latest`, Temurin 17, `gradle/actions/setup-gradle`, `bash ./gradlew test`; verify the CI run on `master` is green (passed: run 49827614261, commit `7650fd8`)
- [x] 1.2 Verify on GitHub that the release workflow reads version `1.0.9` from `bash ./gradlew -q properties` (run 49827883923 published `v1.0.9`)

## 2. Release workflow

- [x] 2.1 Create `.github/workflows/release.yml` with `workflow_dispatch` only, `contents: write`, a `concurrency` group and `persist-credentials: false`, per design.md; verify GitHub accepts the file and it can be started by hand (run 49827883923)
- [x] 2.2 Add the guard steps: fail if the ref is not `master`, if the version is empty or `unspecified`, or if tag `v<version>` exists on the remote; verify by running the guard scripts locally against `master` / another ref and against `v1.0.9` (exists) / `v1.0.10` (does not)
- [x] 2.3 Add the build step `bash ./gradlew test buildPlugin` and the check for `build/distributions/claude-code-launcher-<version>.zip`; verify that a run on GitHub attaches `claude-code-launcher-1.0.9.zip` and that the check fails locally for a non-existent path
- [x] 2.4 Add the final `gh release create` step (tag and title `v<version>`, empty notes, `--target "$GITHUB_SHA"`, zip attached, `GH_TOKEN` scoped to the step); verify by review that it is the only step that writes to the repository and that it runs only if all previous steps succeeded. Do not run it locally
- [x] 2.5 Add a short "Releasing" section to `README.md` (bump `version`, push to `master`, **Actions → Release → Run workflow**); verify the names match the workflow
- [x] 2.6 Repeat the tag check in `release.yml` directly before `Publish release`; verify by running the step locally against `v1.0.9` (fails) and `v1.0.10` (passes). Not yet exercised in a run on GitHub

## 3. Integration check

- [x] 3.1 Verify both workflows run on GitHub (both runs above succeeded; `actionlint` and a local YAML parser were not run). Not exercised on GitHub: a pull request with a failing test, a release with a failing test or a missing zip, a release started from another branch, a release for an already existing tag

## Workflow follow-up

- The user re-releases and checks the workflow including the second tag check added in 2.6.
