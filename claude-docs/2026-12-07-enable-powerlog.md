# Session: Re-enable PowerLog

**Date**: 2026-12-07
**Duration**: ~10 minutes

## Summary

`PowerLog.start()` and `PowerLog.update()` were commented out in `Robot.java` since the scaffold commit
("remnants from 2026", 894a7fa); no reason was recorded. Turned them back on so battery voltage,
brownout events, and CAN health go into the `.wpilog` every loop (the data `/match-debug` needs).

## Changes Made

### Files Modified
- `src/main/java/frc/robot/Robot.java` - uncommented `PowerLog.start()` (after `DataLogManager.start()`)
  and `PowerLog.update()` in `robotPeriodic()`

## Testing Done

- [x] `./gradlew build` - passed
- [x] Headless sim for ~55 s: wpilog contains `/power/batteryVolts`, `/power/brownedOut`,
      `/power/brownoutCount`, `/power/rioInput*`, and `/can/*` entries at 2,727 samples each (every loop);
      no exceptions. Sim values are constants (12.0 V, 0 CAN) as expected.
- [x] Read that log with the `wpilog.py` draft from the workflow-skills branch: entry names it expects
      (`/power/*`, `DS:enabled`, `messages`) match a real WPILib log.
- [ ] **On the real controller:** `RobotController.getCANStatus()` / `getInputCurrent()` etc. may change
      or be removed on SystemCore. If it fails to compile at the 2027 upgrade, adapt `PowerLog` rather
      than commenting it out again.

## Notes for Next Session

- The roboRIO brownout threshold doesn't apply to SystemCore; check the 2027 docs before trusting the
  6.8 V figure used in `/match-debug`.
- Console messages are in the entry named `messages`.
