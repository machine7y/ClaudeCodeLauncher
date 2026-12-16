# Spec Delta

## ADDED Requirements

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
