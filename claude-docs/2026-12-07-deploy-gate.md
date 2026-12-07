# Session: Deploy gate (record and warn)

**Date**: 2026-12-07

## Summary

Wrote `gradle/deploy-gate.gradle`, the file PR #3's `DeployInfo` was waiting for. Every deploy now
records which commit is on the robot, and flags deploys of code that is not on `origin/main`.
Kevin chose "record and warn only": the gate never blocks a deploy.

## Changes Made

### Files Created
- `gradle/deploy-gate.gradle` - `writeDeployInfo` task. Writes `src/main/deploy/deploy-info.properties`
  (commit, branch, deployedBy, deployedAt, mode, pitTag, pitReason, pitReviewer) and is wired as a
  dependency of the static-file deploy tasks (`deployfrcStaticFileDeployroborio` and the Standalone one).

### Files Modified
- `build.gradle` - `apply from: 'gradle/deploy-gate.gradle'`
- `.gitignore` - ignores the generated `src/main/deploy/deploy-info.properties`

## How a deploy is classified

`mode=pit` when the working tree has uncommitted changes, HEAD is not an ancestor of `origin/main`, or
`origin/main` is unknown. Otherwise `mode=normal`. A branch whose PR was squash-merged is flagged too,
because its original commits are not ancestors of `main`; deploy `main` itself to get a clean record.
Optional notes: `./gradlew deploy -PpitReviewer="Ed" -PpitNote="why"`.

## Testing Done

- [x] `./gradlew writeDeployInfo` - wrote the file; flagged pit (dirty tree, branch not on main)
- [x] `./gradlew deployfrcStaticFileDeployroborio --dry-run` - `writeDeployInfo` runs first
- [x] `./gradlew build --offline` - passed
- [ ] Real deploy to a roboRIO and check `DeployInfo/*` on the dashboard - not done (no robot)

## Notes for Next Session

Not covered: rulesets on `main` (required reviewers for the `code-owners` team, merge method) are
repository settings that Kevin edits in the browser; see `2026-12-07-statusline-and-pr-review.md`.
