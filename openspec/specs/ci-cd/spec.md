# ci-cd Specification

## Purpose

Verifies changes to the plugin by running its tests automatically, and lets the maintainer publish a tested build of the plugin as a GitHub release on demand.

## Requirements

### Requirement: Tests run automatically
The pipeline SHALL run the project's unit tests on every push to `master` and on every pull request targeting `master`, and SHALL report the run as failed if any test fails. These runs MUST NOT create tags or releases.

#### Scenario: Push to master
- **WHEN** a commit is pushed to `master` and all tests pass
- **THEN** the run succeeds and no tag or release is created

#### Scenario: Pull request with a failing test
- **WHEN** a pull request targeting `master` contains a failing test
- **THEN** the check on the pull request is reported as failed

#### Scenario: Version bump pushed to master
- **WHEN** a commit that changes the project version is pushed to `master`
- **THEN** only the tests run and no release is published

### Requirement: Release is started manually
The pipeline SHALL publish a release only when the maintainer starts the release workflow by hand, and only from the `master` branch.

#### Scenario: Started from master
- **WHEN** the maintainer starts the release workflow on `master` and all preconditions hold
- **THEN** a GitHub release is published for the commit the workflow was started on

#### Scenario: Started from another branch
- **WHEN** the maintainer starts the release workflow on a branch other than `master`
- **THEN** the run fails with a message naming the required branch, and no tag or release is created

### Requirement: Release naming follows the project version
The release tag and the release title SHALL both be `v` followed by the project version declared in the build configuration, and the release description SHALL be empty.

#### Scenario: Version 1.0.10
- **WHEN** a release is published while the project version is `1.0.10`
- **THEN** the tag is `v1.0.10`, the release title is `v1.0.10` and the release description is empty

### Requirement: Release contains the plugin zip
A published release SHALL have attached the installable plugin zip `claude-code-launcher-<version>.zip`, built from the tagged commit.

#### Scenario: Asset is attached
- **WHEN** the release `v1.0.10` is published
- **THEN** it offers `claude-code-launcher-1.0.10.zip` for download, built from the commit that `v1.0.10` points to

### Requirement: Nothing is published on failure
The pipeline MUST NOT create a release if the tests fail, the build fails or the expected plugin zip is missing.

#### Scenario: Tests fail
- **WHEN** the release workflow is started and a unit test fails
- **THEN** the run fails and no tag or release is created

#### Scenario: Zip is missing
- **WHEN** the build finishes without producing `claude-code-launcher-<version>.zip`
- **THEN** the run fails and no tag or release is created

### Requirement: Existing versions are not overwritten
The pipeline MUST NOT move an existing tag or replace an existing release. If the tag for the current project version already exists, the run SHALL fail with a message that names the tag.

#### Scenario: Version was not bumped
- **WHEN** the release workflow is started while the project version is `1.0.9` and tag `v1.0.9` already exists
- **THEN** the run fails with a message that `v1.0.9` already exists, and the existing tag and release are unchanged

### Requirement: Marketplace publishing is opt-in
The release workflow SHALL offer a "Publish to JetBrains Marketplace" option that is off by default, and MUST NOT send anything to JetBrains Marketplace unless the maintainer turned the option on for that run.

#### Scenario: Option left off
- **WHEN** the maintainer starts the release workflow without changing the option
- **THEN** the GitHub release is published and nothing is uploaded to JetBrains Marketplace

#### Scenario: Option turned on
- **WHEN** the maintainer starts the release workflow with the option on and all preconditions hold
- **THEN** the GitHub release is published and then the plugin is uploaded to JetBrains Marketplace as an update in the Stable channel

#### Scenario: Push to master
- **WHEN** a commit is pushed to `master`
- **THEN** nothing is uploaded to JetBrains Marketplace

### Requirement: Marketplace receives the released zip
The file uploaded to JetBrains Marketplace SHALL be the plugin zip attached to the GitHub release created by the same run, without rebuilding it.

#### Scenario: Same artifact
- **WHEN** release `v1.0.10` is published with the Marketplace option on
- **THEN** the file uploaded to Marketplace is identical to `claude-code-launcher-1.0.10.zip` attached to `v1.0.10`

### Requirement: Marketplace upload follows a successful GitHub release
The pipeline MUST NOT attempt the Marketplace upload unless the GitHub release of the same run was published successfully.

#### Scenario: Tests fail
- **WHEN** the release workflow is started with the option on and a unit test fails
- **THEN** no GitHub release is created and no upload is attempted

#### Scenario: Tag already exists
- **WHEN** the release workflow is started with the option on and the tag for the current version already exists
- **THEN** the run fails and no upload is attempted

### Requirement: Missing token is detected before publishing
If the Marketplace option is on and the `PUBLISH_TOKEN` secret is not configured, the run SHALL fail with a message naming the secret, before any tag or release is created.

#### Scenario: Secret is not configured
- **WHEN** the release workflow is started with the option on and `PUBLISH_TOKEN` is empty
- **THEN** the run fails with a message naming `PUBLISH_TOKEN`, and no tag, release or upload is created

### Requirement: Marketplace failures are visible and retryable
If JetBrains Marketplace does not accept the upload, the run SHALL be reported as failed with the Marketplace response in the log. The GitHub release SHALL remain published, and the upload MUST be retryable without creating the release again.

#### Scenario: Upload is rejected
- **WHEN** Marketplace responds to the upload with an error
- **THEN** the run is failed, the response is shown in the log and the GitHub release stays published

#### Scenario: Retry
- **WHEN** the maintainer re-runs the failed jobs of that run
- **THEN** only the upload is attempted again, using the zip from the existing release

### Requirement: Marketplace token stays secret
The Marketplace token SHALL be available only to the step that uploads to Marketplace and MUST NOT be printed in logs or passed to the test and build steps.

#### Scenario: Build runs without the token
- **WHEN** the tests and the build run in a release with the Marketplace option on
- **THEN** the token value is not present in their environment
