# Subsystem, Hardware Interface and Simulation Templates

> **Before creating a new subsystem**, check `claude-docs/` for existing implementations. A subsystem may already exist or have been started in a previous session.

### Complete Subsystem Example

```java
/**
 * Implementation of a subsystem that controls [mechanism description].
 */
public class XxxSubsystem extends SubsystemBase {

    /** Enable verbose logging for debugging (leave false when committing) */
    static final boolean verboseLogging = false;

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
    boolean isHomed;       // closed-loop motion is refused until true (zero-safe startup)

    /**
     * Creates a {@link XxxSubsystem}
     * @param hardware the hardware interface (required)
     */
    public XxxSubsystem(XxxHardware hardware) {
        this.hardware = Objects.requireNonNull(hardware);
        this.pid = new PIDController(kP.getAsDouble(), 0, kD.getAsDouble());
        this.currentMode = "idle";

        // Dashboard publishing
        Dash.putData(getName(), builder -> {
            builder.addString("Mode", () -> currentMode);
            builder.addDouble("ValueCurrent", () -> currentValue);
            if (verboseLogging) {
                builder.addDouble("Amps", hardware::getMotorAmps);
            }
        });
    }

    @Override
    public void periodic() {
        currentValue = hardware.getSomeValue();
        // bad sensor data is a fault: stop, never feed NaN to the controller or the motor
        if (Double.isNaN(currentValue)) {
            currentMode = "SensorFault";
            hardware.applyVolts(0);
        }
    }

    private void applyVolts(double volts) {
        if (Double.isNaN(volts) || Double.isNaN(currentValue)) {
            hardware.applyVolts(0);
            return;
        }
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
                currentMode = isHomed ? preset.name() : "NeedsHoming";
                pid.reset();
            },
            () -> {
                if (!isHomed) {
                    applyVolts(0);
                    return;
                }
                // clamp the goal inside the hardware soft limits (Config may only narrow them)
                double goal = MathUtil.clamp(preset.value(),
                        hardware.getMinLimitDegrees(), hardware.getMaxLimitDegrees());
                double feedback = pid.calculate(currentValue, goal);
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

    /** @return [description] in [units]; NaN if the sensor is not valid */
    double getSomeValue();

    /** @return lower soft limit in degrees (hardware constant, inside the hard stop) */
    double getMinLimitDegrees();

    /** @return upper soft limit in degrees (hardware constant, inside the hard stop) */
    double getMaxLimitDegrees();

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
        Dash.putSendable("XxxHardwareSim", mech);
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
