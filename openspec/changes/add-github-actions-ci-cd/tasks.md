# Tasks

## 1. Test workflow

- [ ] 1.1 Create `.github/workflows/ci.yml`: triggers `push` and `pull_request` on `master`, `contents: read`, `ubuntu-latest`, Temurin 17, `gradle/actions/setup-gradle`, `bash ./gradlew test` (check the current major versions of the actions first); verify the YAML parses and `test` passes locally
- [ ] 1.2 Verify `bash ./gradlew -q properties` prints a single `version: 1.0.9` line, since the release workflow will read the version from it

## 2. Release workflow

- [ ] 2.1 Create `.github/workflows/release.yml` with `workflow_dispatch` only, `contents: write`, a `concurrency` group and `persist-credentials: false`, per design.md; verify the YAML parses and it has no `push` or `pull_request` trigger
- [x] 2.2 Add the guard steps: fail if the ref is not `master`, if the version is empty or `unspecified`, or if tag `v<version>` exists on the remote; verify by running the guard scripts locally against `master` / another ref and against `v1.0.9` (exists) / `v1.0.10` (does not)
- [ ] 2.3 Add the build step `bash ./gradlew test buildPlugin` and the check for `build/distributions/claude-code-launcher-<version>.zip`; verify locally that the command produces that exact file and that the check fails for a non-existent path
- [x] 2.4 Add the final `gh release create` step (tag and title `v<version>`, empty notes, `--target "$GITHUB_SHA"`, zip attached, `GH_TOKEN` scoped to the step); verify by review that it is the only step that writes to the repository and that it runs only if all previous steps succeeded. Do not run it locally
- [x] 2.5 Add a short "Releasing" section to `README.md` (bump `version`, push to `master`, **Actions → Release → Run workflow**); verify the names match the workflow

## 3. Integration check

- [ ] 3.1 Validate both workflow files with `actionlint` if available (otherwise a YAML parser, and report that actionlint was not run), and report which scenarios from the spec can only be verified on GitHub after the files are pushed

## Workflow follow-up

- After the user pushes to `master`: confirm the CI run is green.
- For the first automated release: bump the version to `1.0.10` or higher (`v1.0.9` already exists), run the Release workflow and check the tag, title, empty description and attached zip.
