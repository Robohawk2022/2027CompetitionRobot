# Project Utilities (Util, Field, Trapezoid, ...)

## Common Utilities

> **Before creating new utilities**, check `util/` package and `claude-docs/` session logs. A helper may already exist or have been discussed in a previous session.

### Util Class

```java
// Voltage clamping (ALWAYS do this before hardware)
double volts = Util.clampVolts(calculatedVolts);

// Speed limiting
Util.clampFeetAndDegrees(speeds, maxTranslate, maxRotate);

// Angle wrapping to (-180, 180)
double wrapped = Util.degreeModulus(degrees);

// Preferences helpers
DoubleSupplier pref = Util.pref("Category/Name", defaultValue);
BooleanSupplier flag = Util.pref("Category/Flag?", false);

// Pose utilities
double distance = Util.feetBetween(pose1, pose2);

// Alliance handling (reads FMSInfo/IsRedAlliance from NT when no FMS, so it can be flipped in sim)
boolean red = Util.isRedAlliance();

// Driver-relative speeds
ChassisSpeeds robotRelative = Util.fromDriverRelativeSpeeds(driverSpeeds, heading);

// Logging
Util.log("Message with %s format", arg);

// Pose publishing
Util.publishPose("KeyName", pose);
```

### Field Class

Field-related utilities including AprilTag lookups and field boundaries. The game-specific region is empty until the 2027 game is revealed.

```java
// AprilTag lookups
AprilTagFieldLayout layout = Field.getFieldLayout();
AprilTag tag = Field.getTag(tagId);
Pose2d tagPose = Field.getTagPose(tagId);
Pose2d facingTag = Field.getPoseFacingTag(tagId, offsetFeet);
AprilTag closest = Field.closestTagFilteredBy(pose, tag -> tag.ID < 10);

// Field boundary checks
boolean outside = Field.isOutsideField(pose);

// Game-specific locations go in the "Game-specific locations" region of Field.java
```

### Other utilities

| Class | Purpose |
|-------|---------|
| `Trapezoid` | Wraps `TrapezoidProfile` with supplier-backed constraints; see below |
| `TeleopInput` | Deadband/exponent conditioning and turbo/sniper mode from bumpers, driven by `Config.SwerveTeleop` |
| `CommandLogger` | Logs command init/finish/interrupt and button presses, gated by `Config.Logging`; enabled in `Robot`, poll from `robotPeriodic()` |
| `PowerLog` | Writes battery voltage, brownouts, and CAN health to the wpilog every loop; start after `DataLogManager.start()` |
| `DigitBoard`, `DigitBoardProgramPicker` | REV DigitBoard driver and an auto-program picker that uses it (dashboard chooser in sim) |

### Constants

```java
Util.MAX_VOLTS        // 12.0
Util.DT               // 0.02 (20ms loop time)
Util.NAN_ROTATION     // Rotation2d with NaN
Util.NAN_POSE         // Pose2d with NaN values
Util.ZERO_SPEED       // ChassisSpeeds with 0 values
```

### Trapezoid

Use for smooth motion profiles:

```java
Trapezoid trapezoid = new Trapezoid(maxVelocity, maxAcceleration);
trapezoid.calculate(startPosition, startVelocity, endPosition);

// Sample the profile
State state = trapezoid.sample(elapsedTime);
double position = state.position;
double velocity = state.velocity;
```
