# Session: Bring Over Swerve Drive and Limelight from 2026

**Date**: 2026-12-06
**Duration**: ~20 minutes

## Summary

The 2027 robot keeps the 2026 swerve drivetrain and Limelight, so the swerve and limelight subsystems, the swerve commands, and their testbots were copied from 2026CompetitionRobot. One 2026-field-specific check in the vision pipeline was replaced with a stub hook in `Field`.

## Changes Made

### Files Created (copied unchanged from 2026)
- `subsystems/swerve/`: `SwerveSubsystem`, `CommandSwerveDrivetrain`, `TunerConstants`, `SwerveHardwareConfig`, `SwerveDeadReckoner`
- `subsystems/limelight/`: `LimelightSubsystem`, `LimelightSim`, `LimelightHelpers` (vendor file), `LimelightResults`, `LimelightTarget`
- `commands/swerve/`: `SwerveTeleopCommand`, `SwerveOrbitCommand`, `SwerveToHeadingCommand`, `SwerveToPoseCommand`
- `testbots/`: `SwerveTestbot`, `VisionSimTestbot`, `SysIdTestbot`

### Files Created (adapted)
- `subsystems/limelight/PosePipeline.java` - `tagNotVisibleFromPose()` used to look up which side of the 2026 hub a tag was on and compare against field zones. It now delegates to `Field.isTagObscuredFromPose(tagId, pose)`. The `ErrTagObscured` dashboard counter and the rejection plumbing are intact.

### Files Modified
- `Config.java` - added `SwerveTeleop/MaxOrbitFPS` back (orbit command needs it), added the `SwerveAuto` and `Limelight` sections from 2026. Left out `SwerveAuto/OpenHopperFPS` and `OpenHopperSecs`, which only the 2026 shooting commands used.
- `util/Field.java` - new `isTagObscuredFromPose()` returning false, with a Javadoc describing the 2026 hub-side rule so it can be rebuilt for the 2027 field.
- `RobotContainer.java` - creates `SwerveSubsystem` from `TunerConstants.createDrivetrain()` with teleop as the default command, creates `LimelightSubsystem`, starts the USB camera on real hardware, and binds start (face driver), d-pad up (zero pose), d-pad down (reset pose from vision). These are the 2026 bindings that were not tied to the shooter.
- `CLAUDE.md` - project structure shows swerve/limelight; new "Swerve and Limelight (inherited)" section; index entry for this log.

## Config Changes

- Added `SwerveTeleop/MaxOrbitFPS` (15.0)
- Added `SwerveAuto/*`: MaxTranslationFPS 7.0, MaxTranslationFPSS 7.0, TranslationKp 1.0, PositionToleranceFeet 0.1, MaxRotationDPS 360, MaxRotationDPSS 720, RotationKp 1.0, HeadingToleranceDeg 2.0
- Added `Limelight/*`: Enabled? true, CloseRange 10.0, MaxYawRate 720, MaxPoseJumpFeet 2.0

## Commands Added/Modified

| Command | Subsystem | Description |
|---------|-----------|-------------|
| `teleopCommand(controller)` | SwerveSubsystem | Default: driver-relative driving with sniper/turbo |
| `driveToHeadingCommand(heading)` | SwerveSubsystem | Trapezoid-profiled turn in place |
| `driveToPoseCommand(pose)` | SwerveSubsystem | Trapezoid-profiled drive to a field pose |
| `zeroPoseCommand()`, `zeroHeadingCommand()`, `resetPoseCommand(fn)` | SwerveSubsystem | Odometry resets |
| `lockWheelsCommand()`, `idleCommand()`, `driveAtSpeedCommand()` | SwerveSubsystem | Utility |
| `resetPoseFromVisionCommand()` | LimelightSubsystem | Snap odometry to the current vision estimate |

## Testing Done

- [x] `./gradlew build` - passed (see final message of the session for the run)
- [ ] `./gradlew simulateJava -Probot=SwerveTestbot` - not run this session
- [ ] Real robot - not available

## Known Issues / TODO

- [ ] `Field.isTagObscuredFromPose()` is a stub. Write the 2027 version once the tag layout is published, or delete the check if the new field has no element that can hide tags.
- [ ] `TunerConstants` has the 2026 chassis's CAN IDs, encoder offsets, and gains. If anything about the modules changes (mounting, swapped motors, new chassis), regenerate with Tuner X.
- [ ] `SwerveHardwareConfig` mass and MOI are the 2026 robot's. Update when the 2027 robot is weighed.
- [ ] `pathplanner/settings.json` is not in this repo yet; when PathPlanner comes back, its drive current limit must match `SwerveHardwareConfig.DRIVE_STATOR_CURRENT_LIMIT_AMPS`.
- [ ] `SwerveOrbitCommand` is present but not bound to a button (2026 did not bind it either).

## Notes for Next Session

The swerve + vision stack is the same as the end of the 2026 season, including the current-limit and logging work from the September 2026 brownout investigation. The 2026 `claude-docs/` has the history: `2026-02-01-migrate-to-ctre-swerve.md`, `2026-02-01-fix-ctre-swerve-odometry.md`, `2026-02-28-fix-ctre-pose-in-simulation.md`, `2026-09-21-add-drive-current-limits-and-logging.md`.
