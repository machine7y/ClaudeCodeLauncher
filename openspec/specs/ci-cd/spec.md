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
