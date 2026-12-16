# Proposal

## Why

Tests run only when someone remembers to run them locally, and every GitHub release needs a manual build and a manual upload of the plugin zip. A GitHub Actions pipeline can do both.

## What Changes

- Run the unit tests automatically on every push to `master` and on every pull request targeting `master`.
- Add a manually started release workflow (**Run workflow** in the Actions tab) that runs the tests, builds the plugin zip and publishes it as a GitHub release.
- The release version comes from `version` in `build.gradle.kts`: for version `1.0.10` the tag and the release title are both `v1.0.10`. The release has no description.
- A release is not published if the tests or the build fail, if the workflow is started from a branch other than `master`, or if the tag for the current version already exists.
- Document the release steps in `README.md`.

Out of scope: publishing to JetBrains Marketplace, plugin signing, changelog generation, automatic version bumps, running the Plugin Verifier.

## Capabilities

### New Capabilities

- `ci-cd`: automated test runs for changes to the repository and on-demand publishing of the plugin as a GitHub release.

### Modified Capabilities

None.

## Impact

- New files: `.github/workflows/ci.yml`, `.github/workflows/release.yml`.
- `README.md`: new short section on releasing.
- No changes to plugin code, `build.gradle.kts` or the produced zip.
- Uses GitHub-hosted runners and the built-in `GITHUB_TOKEN`; no secrets to configure.
