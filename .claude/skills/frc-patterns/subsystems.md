# Subsystem, Hardware Interface and Simulation Templates

> **Before creating a new subsystem**, check `claude-docs/` for existing implementations. A subsystem may already exist or have been started in a previous session.

### Complete Subsystem Example

```java
/**
 * Implementation of a subsystem that controls [mechanism description].
 */
public class XxxSubsystem extends SubsystemBase {

    /** Enable verbose logging for debugging */
    static final boolean verboseLogging = true;

    /** Preset positions with values from configuration */
    public enum XxxPreset {
        POSITION1,
        POSITION2;

        public double value() {
            return switch (this) {
                case POSITION1 -> Config.Xxx.position1.getAsDouble();
                case POSITION2 -> Config.Xxx.position2.getAsDouble();
            };
        }
    }

//region Implementation --------------------------------------------------------

    final XxxHardware hardware;
    final PIDController pid;
    String currentMode;
    double currentValue;

    /**
     * Creates a {@link XxxSubsystem}
     * @param hardware the hardware interface (required)
     */
    public XxxSubsystem(XxxHardware hardware) {
        this.hardware = Objects.requireNonNull(hardware);
        this.pid = new PIDController(kP.getAsDouble(), 0, kD.getAsDouble());
        this.currentMode = "idle";

        // Dashboard publishing
        SmartDashboard.putData(getName(), builder -> {
            builder.addStringProperty("Mode", () -> currentMode, null);
            builder.addDoubleProperty("ValueCurrent", () -> currentValue, null);
            if (verboseLogging) {
                builder.addDoubleProperty("Amps", hardware::getMotorAmps, null);
            }
        });
    }

    @Override
    public void periodic() {
        currentValue = hardware.getSomeValue();
    }

    private void applyVolts(double volts) {
        hardware.applyVolts(Util.clampVolts(volts));
    }

//endregion

//region Command factories -----------------------------------------------------

    /** @return a command that holds the current position */
    public Command idleCommand() {
        return run(() -> applyVolts(0));
    }

    /**
     * @param preset a preset position
     * @return a command that moves to that position
     */
    public Command presetCommand(XxxPreset preset) {
        return startRun(
            () -> {
                currentMode = preset.name();
                pid.reset();
            },
            () -> {
                double feedback = pid.calculate(currentValue, preset.value());
                applyVolts(feedback);
            });
    }

//endregion
}
```

### Hardware Interface Example

```java
/**
 * Interface for the hardware of a [subsystem] subsystem.
 */
public interface XxxHardware {

    /** @return is the motor brake enabled? */
    boolean isBrakeEnabled();

    /** Enables/disables the motor brake */
    void setBrake(boolean brake);

    /** @return [description] in [units] */
    double getSomeValue();

    /** @return motor output current in amps */
    double getMotorAmps();

    /**
     * Applies voltage to the motor
     * @param volts the voltage to apply (will be clamped by subsystem)
     */
    void applyVolts(double volts);
}
```

### Simulation Implementation Example

```java
/**
 * Implements {@link XxxHardware} for simulation.
 */
public class XxxHardwareSim implements XxxHardware {

    static final double GEAR_RATIO = 1.0 / 50.0;

    final SomeWPILibSim sim;
    final DoubleConsumer widget;

    public XxxHardwareSim() {
        this.sim = new SomeWPILibSim(
            DCMotor.getNEO(1),
            GEAR_RATIO,
            // ... hardware-specific parameters as constants in this class
        );
        this.widget = createWidget();
    }

    private DoubleConsumer createWidget() {
        Mechanism2d mech = new Mechanism2d(4, 4);
        // ... configure visualization
        SmartDashboard.putData("XxxHardwareSim", mech);
        return value -> { /* update widget */ };
    }

    @Override
    public void applyVolts(double volts) {
        sim.setInputVoltage(volts);
        sim.update(Util.DT);
        widget.accept(getSomeValue());
    }

    // ... implement other interface methods
}
```
