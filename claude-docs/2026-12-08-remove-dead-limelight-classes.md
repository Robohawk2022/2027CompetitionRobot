# Session: Remove dead Limelight classes

**Date**: 2026-12-08

## Summary

Deleted `LimelightResults` and `LimelightTarget` (in `subsystems/limelight/`). Nothing referenced either: no
instantiation, no `addToDashboard` caller, no test. They were remnants of an older design; the live vision code
(`PosePipeline`, `LimelightSubsystem`) keeps its own counters. `LimelightResults` also had a copy-paste bug
(`Results/ErrNoTags` published the `noEstimate` counter), found by the `frc-reviewer` agent; it never ran.

## Testing Done

- [x] `grep` for both class names outside their own files and `LimelightHelpers.java` (which has its own nested
      `LimelightResults`): no uses
- [x] `./gradlew build` - passed

## Notes

Two fewer files to port at the 2027 upgrade.
