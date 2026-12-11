# Spec Delta

## Purpose

Define the Android quality checks that protect the ArrMatey fork's `custom` branch and give contributors a visible, repeatable result for each relevant change.

## ADDED Requirements

### Requirement: Android CI covers the custom development flow

The Android CI SHALL run for pushes to `custom` and pull requests targeting `custom`, while preserving its existing `main`, `master`, and manual triggers.

#### Scenario: Android pull request targets custom
- **WHEN** a pull request targeting `custom` changes Android application or shared project files
- **THEN** the Android quality checks run and publish a final status on that pull request

#### Scenario: Change is pushed to custom
- **WHEN** a commit is pushed to `custom`
- **THEN** the Android CI runs and publishes its final status

### Requirement: Relevant Android checks are visible on the pull request

For relevant changes, Android CI SHALL run the repository's applicable formatting, lint, test, and debug build checks and SHALL report a final status that identifies whether checks passed, failed, or were intentionally skipped by path filtering.

#### Scenario: Shared code changes in a pull request
- **WHEN** a pull request targeting `custom` changes shared, networking, or build configuration files
- **THEN** the status covers formatting, Android lint, the applicable shared and application tests, and a debug APK build

#### Scenario: Documentation-only pull request
- **WHEN** a pull request targeting `custom` changes no files covered by the Android path filters
- **THEN** the final Android status succeeds and makes clear that the build job was skipped by those filters

### Requirement: Android verification does not require release credentials

Android CI SHALL verify the debug build without requiring release-signing secrets and SHALL use read-only repository access for its build job.

#### Scenario: Build runs without signing secrets
- **WHEN** Android CI builds a change on `custom`
- **THEN** lint, tests, and the debug APK build can complete without release-signing credentials or write permissions to the repository
