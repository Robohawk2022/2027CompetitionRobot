# 2026-12-31: Agent acceptance test, clampVolts NaN and Trapezoid fixes

## Summary
Ran `controls-power-reviewer`, `java-systems-reviewer` and `ai-perception-engineer` on `dryrun/practice-arm` (checked out as a worktree; agents
told not to read the earlier review). Results: see `open-items.md` 4a. The review surfaced two bugs on `main`, fixed here.

## Files changed
- `util/Util.java`: `clampVolts` returns 0 for NaN (was passing NaN through to motors).
- `util/Trapezoid.java`: `isFinishedAt` was `t < totalTime()`; now `t >= totalTime()`. No callers outside tests.
- `UtilTest`, `TrapezoidTest`: NaN and infinity tests; `isFinishedAt` tests now assert correct behavior (they used to pin the bug).
- `open-items.md`, `systemcore-upgrade-checklist.md`: findings, unverified 2027 notes.

## Testing done
`./gradlew build` passes (new tests included). With the `src/main` fixes stashed, exactly 3 tests fail (NaN, two `isFinishedAt`), so the tests catch the bugs.
Not tested: behavior on a robot (none of this has run on hardware).

## Branch cleanup
`dryrun/practice-arm` deleted. Its only unique files were the PracticeArm code (intentionally dropped) and a generated `.devcontainer/devcontainer-lock.json`
(not on `main`; regenerates).

## Open issues / notes for next session
- Two new lessons for the `/new-subsystem` skill (testable homing time; end `atGoal` waits when unhomed): open-items 4a.
- Reviewer 2027 API claims unverified.
- Caveat: reviewers read templates that already contain the new rules, so the acceptance test shows enforcement, not unprompted discovery.
