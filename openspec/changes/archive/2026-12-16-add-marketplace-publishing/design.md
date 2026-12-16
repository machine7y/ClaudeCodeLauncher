# Design

## Context

- `release.yml` has one job, `release`, with `contents: write`. It builds the zip and creates the tag and GitHub release in its last step. See `openspec/specs/ci-cd/spec.md` for the existing behavior.
- The Marketplace plugin has numeric id `36306` and XML id `com.yuraw.claudecode`, matching `plugin.xml`. Updates up to `1.0.8` are published in the Stable channel; `1.0.9` is not on Marketplace as of 2026-12-16.
- JetBrains documents the upload as `POST https://plugins.jetbrains.com/api/updates/upload` with `Authorization: Bearer <token>` and multipart fields `pluginId` and `file`; an omitted `channel` means Stable. Source: https://plugins.jetbrains.com/docs/marketplace/plugin-upload.html
- That page does not document response codes or the behavior for a duplicate version.

## Goals / Non-Goals

**Goals:**
- Upload exactly the bytes that were released on GitHub.
- Keep the Marketplace token away from Gradle and third-party actions.
- Make a failed upload retryable on its own.

**Non-Goals:**
- See proposal.md for excluded features. In addition, no pre-check of which versions already exist on Marketplace: the upload itself is the check.

## Decisions

**Boolean `workflow_dispatch` input `publish_marketplace`, default `false`,** with description `Publish to JetBrains Marketplace`. A separate workflow was considered, but it would need the version or tag typed in and could upload a zip from the wrong release.

**Separate job `marketplace`** with `needs: release` and `if: inputs.publish_marketplace`. `needs` gives "only after a successful release" for free, and **Re-run failed jobs** re-runs only this job. A step inside `release` was rejected: a retry would hit the "tag already exists" check. The job has `contents: read` and receives the tag and zip file name as outputs of `release`.

**Upload with `curl`, not Gradle `publishPlugin`.** The job downloads the asset with `gh release download` and posts it to the upload API with `--fail-with-body`, so an HTTP error fails the step and the response body is logged. `publishPlugin` depends on `buildPlugin`, so it would rebuild the zip and would put the token into a Gradle process. No checkout or JDK is needed in this job.

**Preflight in `release`.** A step right after the branch check fails if the input is on and the secret is empty. It receives only the boolean `secrets.PUBLISH_TOKEN != ''`, never the value. Without it, a missing secret would be discovered after the GitHub release is already public.

**Token scoping.** `PUBLISH_TOKEN` is set in `env` of the upload step only; the download step gets only `GH_TOKEN`.

## Risks / Trade-offs

- [A published Marketplace version cannot be reliably taken back] → the option is off by default and has to be turned on for each run.
- [A wrong or expired token is found only at upload time, after the GitHub release exists] → fix the secret and use **Re-run failed jobs**.
- [The upload succeeds but the response is lost, and the retry is refused as a duplicate] → check the Marketplace versions page before retrying; documented in README.
- [The upload path cannot be tested without really publishing] → verify scripts locally against a stubbed `curl`; the first real run is the end-to-end test.
- [Change notes come from `plugin.xml`] → README reminds to update `<change-notes>` together with `version`.
- [A green run means "uploaded", not "visible to users"] → JetBrains moderates updates; stated in README.

## Migration Plan

1. Confirm the repository secret is named `PUBLISH_TOKEN`, then push.
2. First real run: either `1.0.9` (delete its GitHub release and tag first, since it is not on Marketplace yet) or the next version, with the option on.

Rollback: leave the option off, or revert the workflow commit.
