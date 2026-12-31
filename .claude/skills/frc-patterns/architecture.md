# Architecture, Config, Units and Code Style

### 1. Hardware Abstraction

Subsystems depend on interfaces, never access hardware directly. This enables simulation and testing.

```java
// Hardware interface defines what the subsystem needs
public interface ArmHardware {
    double getAngleDegrees();
    void applyVolts(double volts);
    double getMotorAmps();
}

// Subsystem uses the interface
public class ArmSubsystem extends SubsystemBase {
    final ArmHardware hardware;

    public ArmSubsystem(ArmHardware hardware) {
        this.hardware = Objects.requireNonNull(hardware);
    }
}
```

### 2. Centralized Configuration

`Config.java` is for **software-only tunable values** — things that can be changed at runtime
via Preferences (PID gains, max speeds, tolerances). Hardware-specific constants belong elsewhere:

- **Motor inversion, current limits, gear ratios** → constants in the relevant hardware class
- **Travel (soft) limits** → hardware-class constants with margin inside the physical stops, exposed through
  the hardware interface. Never equal to the hard stops. A Config value may only *narrow* them.
- **CAN and PWM IDs** → constants in the class that creates the hardware (`RobotContainer` for the competition robot, the testbot class for testbots)

```java
// In Config.java — software-tunable values only
interface Arm {
    DoubleSupplier kP = pref("Arm/kP", 0.1);
    DoubleSupplier kD = pref("Arm/kD", 0.01);
    DoubleSupplier maxVelocity = pref("Arm/MaxVelocityDPS", 180.0);
    BooleanSupplier enabled = pref("Arm/Enabled?", true);

    // Derived values use lambdas
    DoubleSupplier halfMax = () -> maxVelocity.getAsDouble() / 2.0;
}

// In the hardware class — hardware-specific constants
public class ArmHardwareRev implements ArmHardware {
    static final boolean INVERTED = false;
    static final int CURRENT_LIMIT = 40;
    static final double GEAR_RATIO = 1.0 / 50.0;

    // soft limits sit inside the hard stops (here, stops at 0 and 120 degrees)
    static final double MIN_ANGLE_DEGREES = 2.0;
    static final double MAX_ANGLE_DEGREES = 115.0;
}

// CAN/PWM IDs live where hardware is instantiated
public class RobotContainer {
    static final int ARM_CAN_ID = 10;  // for competition robot
}
public class ArmTestbot extends TimedRobot {
    static final int ARM_CAN_ID = 10;  // for standalone testing
}

// In the subsystem — use static imports for Config values
import static frc.robot.Config.Arm.*;

double p = kP.getAsDouble();
```

`Config.PIDFConfig` bundles kP/kI/kIZone/kD/kV under one Preferences path for motors that run closed-loop on the controller.

### 3. Command Factories

Simple commands are methods in subsystems, not separate classes:

```java
// Good - in XxxSubsystem.java
public Command presetCommand(Preset preset) {
    return startRun(
        () -> {
            currentMode = preset.name();
            pid.reset();
        },
        () -> { /* execute logic */ }
    );
}
```

**Size guideline:** Command factory methods should be ~10 lines or less. If longer:
1. Create a standalone command class in `frc.robot.commands.<subsystem>/`
2. The factory method returns `new XxxCommand(this, ...)`
3. The command class owns its state and reads config values directly

```java
// When factory would be too long, extract to a class:
public Command driveCommand(GameController controller) {
    return new SwerveTeleopCommand(this, controller);
}

// Add helper methods for commands to update subsystem state:
public void setTelemetry(String mode, boolean sniper, boolean turbo) { ... }
```

### 4. Units Convention

**User-facing (dashboard, preferences):** feet, degrees, ft/s, deg/s

**Internal calculations:** meters, radians (WPILib standard)

**Hardware interfaces** (`XxxHardware`) also speak feet/degrees/RPM, with the unit in the method name
(`getAngleDegrees`). The subsystem converts once to meters/radians for feedforward and WPILib math.

```java
// Convert at boundaries
double meters = Units.feetToMeters(feet);
double radians = Units.degreesToRadians(degrees);
```

---

## Code Style

### General

- **Indentation**: 4 spaces (not tabs)
- **Braces**: Opening brace on same line, closing brace on new line
- **Blank Lines**: Use to separate logical sections

### Naming Conventions

| Type | Style | Example |
|------|-------|---------|
| Classes | PascalCase | `ArmSubsystem`, `SwerveTeleopCommand` |
| Methods | camelCase | `presetCommand`, `getMotorAmps` |
| Variables | camelCase | `currentMode`, `setpoint` |
| Constants | UPPER_SNAKE | `MAX_VOLTS`, `GEAR_RATIO` |
| Packages | lowercase | `frc.robot.subsystems.arm` |

### File Naming

| Type | Pattern | Example |
|------|---------|---------|
| Subsystem | `XxxSubsystem.java` | `ArmSubsystem.java` |
| Hardware Interface | `XxxHardware.java` | `ArmHardware.java` |
| Real hardware | `XxxHardwareRev.java`, `XxxHardwareCTRE.java` | `ArmHardwareRev.java` |
| Simulation | `XxxHardwareSim.java` | `ArmHardwareSim.java` |
| Command | `XxxCommand.java` | `SwerveTeleopCommand.java` |
| Testbot | `XxxTestbot.java` | `ArmTestbot.java` |

### Variable Naming Patterns

```java
// Booleans
boolean isEnabled      // "is" prefix for state
boolean hasValue       // "has" prefix for possession
boolean atGoal()       // "at" prefix for position checks

// State variables
double currentAngle    // "current" for present state
double latestVolts     // "latest" for most recent calculated value
String currentMode     // mode tracking for debugging

// Suppliers
DoubleSupplier maxVelocity
BooleanSupplier cosineCompensation
```

### Comments & Documentation

```java
/**
 * <p>Brief description. Use complete sentences.</p>
 *
 * @param paramName description (lowercase, no period)
 * @return description (lowercase, no period)
 */

// lowercase for implementation comments
// explain "why", document lessons learned

//region Section Name ----------------------------------------------------------
// code here
//endregion
```

Common regions: `Implementation`, `Command factories`, `Constants`

### Java Language Features

```java
// Use switch expressions (Java 14+)
return switch (this) {
    case OPTION1 -> value1.getAsDouble();
    case OPTION2 -> value2.getAsDouble();
};

// Use lambda expressions
DoubleSupplier derived = () -> base.getAsDouble() * 2.0;

// Use static imports for Config
import static frc.robot.Config.Arm.maxVelocity;

// Use Objects.requireNonNull() for validation
this.hardware = Objects.requireNonNull(hardware);
```
