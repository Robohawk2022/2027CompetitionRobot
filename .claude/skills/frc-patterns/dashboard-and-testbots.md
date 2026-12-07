# Dashboard Telemetry and Testbots

## Dashboard Integration

### Key Naming for Alphabetical Grouping

Dashboard tools like Elastic display values in **alphabetical order**. To keep related values together, put the category first, then the qualifier:

| Pattern | Example Keys (sorted) | Why It Works |
|---------|----------------------|--------------|
| `CategoryQualifier` | `HeadingCurrent`, `HeadingDesired`, `HeadingError`, `HeadingGoal` | All heading values group together |
| `QualifierCategory` | `CurrentHeading`, `DesiredHeading`, `ErrorHeading`, `GoalHeading` | Scattered across the list |

**Standard qualifiers:**
- `Current` - where the robot actually is now
- `Desired` - where we want it to be now (moving setpoint from profile)
- `Error` - difference between desired/goal and current
- `Goal` - final destination / target

**Example:** For a command tracking both distance and heading:
```
DistanceCurrent, DistanceDesired, DistanceError, DistanceGoal
HeadingCurrent, HeadingDesired, HeadingError, HeadingGoal
VelocityDesired, VelocityFeedback
OmegaDesired, OmegaFeedback
```

### Dashboard Code Pattern

```java
SmartDashboard.putData(getName(), builder -> {
    // Always include mode and key state
    builder.addStringProperty("Mode", () -> currentMode, null);
    builder.addBooleanProperty("AtGoal?", this::atGoal, null);

    // Category prefix groups related values together alphabetically
    builder.addDoubleProperty("AngleCurrent", () -> currentAngle, null);
    builder.addDoubleProperty("AngleDesired", () -> desiredAngle, null);
    builder.addDoubleProperty("AngleError", () -> error, null);
    builder.addDoubleProperty("AngleGoal", () -> targetAngle, null);

    // Gate verbose logging
    if (verboseLogging) {
        builder.addDoubleProperty("Amps", hardware::getMotorAmps, null);
        builder.addDoubleProperty("VoltsFeedback", () -> latestFeedback, null);
        builder.addDoubleProperty("VoltsFeedforward", () -> latestFeedforward, null);
    }
});
```

---

## Testing with Testbots

```java
/**
 * Standalone test program for the arm subsystem.
 */
public class ArmTestbot extends TimedRobot {

    static final int ARM_CAN_ID = 10;

    ArmSubsystem arm;
    GameController controller;

    public ArmTestbot() {
        arm = new ArmSubsystem(RobotBase.isSimulation()
                ? new ArmHardwareSim()
                : new ArmHardwareRev(ARM_CAN_ID));
        controller = new GameController(0);

        arm.setDefaultCommand(arm.idleCommand());

        controller.a().whileTrue(arm.presetCommand(ArmPreset.LOW));
        controller.b().whileTrue(arm.presetCommand(ArmPreset.HIGH));
    }

    @Override
    public void robotPeriodic() {
        CommandScheduler.getInstance().run();
    }
}
```

Run with: `./gradlew simulateJava -Probot=ArmTestbot`

`Main.java` reads the `ROBOT_CLASS` environment variable that `build.gradle` sets from `-Probot`, so there is no need to edit `Main` to switch testbots.
