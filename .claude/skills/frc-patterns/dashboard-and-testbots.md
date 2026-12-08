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

**Publish only through `frc.robot.util.Dash`** (`Dash.putData`, `putNumber`, `putString`, `putBoolean`, `putSendable`). It is the one
class that talks to WPILib's dashboard API, which 2027 removes (SmartDashboard/Sendable); never call `SmartDashboard` directly.
Need a new kind of value? Add it to `Dash.Builder`, not to a subsystem.

```java
Dash.putData(getName(), builder -> {
    // Always include mode and key state
    builder.addString("Mode", () -> currentMode);
    builder.addBoolean("AtGoal?", this::atGoal);

    // Category prefix groups related values together alphabetically
    builder.addDouble("AngleCurrent", () -> currentAngle);
    builder.addDouble("AngleDesired", () -> desiredAngle);
    builder.addDouble("AngleError", () -> error);
    builder.addDouble("AngleGoal", () -> targetAngle);

    // Gate verbose logging
    if (verboseLogging) {
        builder.addDouble("Amps", hardware::getMotorAmps);
        builder.addDouble("VoltsFeedback", () -> latestFeedback);
        builder.addDouble("VoltsFeedforward", () -> latestFeedforward);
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
