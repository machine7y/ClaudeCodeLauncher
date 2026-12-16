# Tasks

## 1. Release job changes

- [x] 1.1 Add the boolean input `publish_marketplace` (default `false`, description `Publish to JetBrains Marketplace`) to `workflow_dispatch` in `.github/workflows/release.yml`; verify by review that no existing step depends on it
- [x] 1.2 Add the preflight step right after `Check branch` that fails, naming `PUBLISH_TOKEN`, when the input is on and the secret is empty, receiving only a boolean about the secret; verify by running the step script locally for all four combinations of input on/off and secret present/absent
- [x] 1.3 Expose the tag and the zip file name as outputs of the `release` job; verify by review that the names match what the `marketplace` job reads

## 2. Marketplace job

- [x] 2.1 Add job `marketplace` with `needs: release`, `if: inputs.publish_marketplace` and `contents: read`, plus a step that downloads the zip from the release with `gh release download`; verify locally that the same command downloads `claude-code-launcher-1.0.9.zip` from `v1.0.9` if `gh` is available, otherwise by review, and say which was done
- [x] 2.2 Add the upload step (`curl --fail-with-body`, `POST https://plugins.jetbrains.com/api/updates/upload`, `pluginId=36306`, `file=@<zip>`, no `channel`); verify by running the step script locally with a stubbed `curl`, checking the arguments and that a non-zero `curl` exit fails the step. Do not send anything to Marketplace
- [x] 2.3 Verify by review that `PUBLISH_TOKEN` appears as a value only in the `env` of the upload step and that no step prints it

## 3. Documentation

- [x] 3.1 Extend "Releasing" in `README.md`: update `<change-notes>` with the version, the check box, the `PUBLISH_TOKEN` secret, moderation delay, and how to retry (check the Marketplace versions page first); verify the names match the workflow

## 4. Integration check

- [x] 4.1 Validate `release.yml` with `actionlint` or a YAML parser if either can be run, otherwise report that it was not validated locally; list the spec scenarios that only a real run on GitHub can verify

## Workflow follow-up

- The user runs the Release workflow with the option off (nothing goes to Marketplace), then with the option on for the first real upload, and checks the new version on the Marketplace versions page.
