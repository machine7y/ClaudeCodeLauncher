# Proposal

## Why

The release workflow publishes the plugin zip to GitHub only, so every JetBrains Marketplace update still needs a manual upload. The plugin already exists on Marketplace (id 36306, latest published version 1.0.8 as of 2026-12-16), so the workflow can upload updates itself.

## What Changes

- Add a **Publish to JetBrains Marketplace** check box to the **Run workflow** form of the Release workflow, off by default.
- When it is on, the workflow uploads the zip attached to the just-published GitHub release to Marketplace, Stable channel.
- When it is off, the workflow behaves exactly as it does today.
- When it is on but the `PUBLISH_TOKEN` repository secret is missing, the run fails before anything is published.
- A failed Marketplace upload can be retried with **Re-run failed jobs**, without recreating the GitHub release.
- Document the check box, the secret and the retry in `README.md`.

Out of scope: plugin signing, the Plugin Verifier, pre-release channels, hidden uploads, publishing to Marketplace without creating a GitHub release, tracking the result of JetBrains moderation, generating change notes.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `ci-cd`: adds optional publishing of a release to JetBrains Marketplace. Existing requirements do not change.

## Impact

- `.github/workflows/release.yml`: a workflow input, a preflight check and a second job.
- `README.md`: the "Releasing" section.
- New dependency on the JetBrains Marketplace upload API and on the `PUBLISH_TOKEN` secret.
- No changes to plugin code or `build.gradle.kts`.
