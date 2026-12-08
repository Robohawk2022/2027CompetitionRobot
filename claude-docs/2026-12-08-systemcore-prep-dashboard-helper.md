# Session: SystemCore prep (Dash helper, testbot constructors, upgrade checklist)

**Date**: 2026-12-08
**Duration**: ~60 minutes

## Summary

Prepared the code for WPILib 2027, which removes SmartDashboard/Sendable/SendableChooser and `robotInit()`.
All dashboard publishing now goes through one class, so the 2027 port is a rewrite of that class.

## Changes Made

### Files Created
- `src/main/java/frc/robot/util/Dash.java` - `putData(name, builder -> ...)` with its own small `Dash.Builder`
  (`addDouble`, `addInteger`, `addBoolean`, `addString`, `addBooleanSettable`), plus `putNumber/String/Boolean`
  and a `putSendable` escape hatch. Wraps SmartDashboard today.
- `claude-docs/systemcore-upgrade-checklist.md` - what 2027 changes, where it hits our code, order of operations

### Files Modified
- 12 Java files: every `SmartDashboard.*` call became `Dash.*` and 108 `builder.addXProperty(name, getter, null)`
  calls became `builder.addX(name, getter)` (done with a parenthesis-matching script; counts matched the grep:
  59 + 22 + 19 + 8). `LimelightResults/Target/PosePipeline` take `Dash.Builder`.
- `SwerveTestbot`, `VisionSimTestbot`, `SysIdTestbot` - `robotInit()` body moved into the constructor
- `.claude/hooks/check-frc-patterns.sh` - warns on direct `SmartDashboard`/`SendableBuilder` use outside `Dash.java`
- `.claude/skills/frc-patterns/{dashboard-and-testbots,subsystems}.md`, `new-subsystem/SKILL.md` - templates use `Dash`
- `CLAUDE.md` - Season Setup now points to the checklist; new Must rule: publish only through `Dash`; index
- `claude-docs/2026-12-07-workflow-skills-and-agents.md` - marked the PowerLog finding as fixed (PR #11)

## Left on purpose
- `SendableChooser` in `DigitBoardProgramPicker` and `Field2d` in `SysIdTestbot` (no `Dash` equivalent yet; the
  DigitBoard likely does not fit SystemCore anyway).

## Review

`frc-reviewer` (first real use) found no regressions in the rewrite or the testbot constructors. It found five errors
in the checklist (Preferences are used in `Util` and `RobotContainer`, not `Config`; 15 call sites, not 16; 19 angle-getter
uses, not 18; the deploy gate matches task names by substring so a rename may be unnecessary; the `Util` NetworkTables prefix
was missing). All were verified against the code and fixed. Not fixed (pre-existing, out of scope): `LimelightResults`
publishes `Results/ErrNoTags` from the `noEstimate` counter, which looks like a copy-paste bug.

## Testing Done

- [x] `./gradlew build` (compiles, unit tests) - passed
- [x] Headless sim of the full robot, before (unchanged `main` in a worktree) vs after: **identical 76 NetworkTables
      topics under `/SmartDashboard/`, no exceptions**
- [x] Same comparison for `-Probot=SwerveTestbot`: **identical 77 topics**, no exceptions
- [x] Hook tested on a sample file with a `SmartDashboard.` call: warns as intended
- [ ] Values (not just key names) were not compared; settable booleans (`ResetOdometry`, `ForceReset?`) not exercised
- [ ] `SysIdTestbot` and `VisionSimTestbot` were only compiled, not run (SysId needs real hardware)

## Notes for Next Session

- Still open before kickoff: the `/new-subsystem` dry run (with `frc-reviewer` and `sim-verifier`), the DigitBoard
  question for REV, and a rehearsal upgrade branch on the 2027 alpha toolchain.
