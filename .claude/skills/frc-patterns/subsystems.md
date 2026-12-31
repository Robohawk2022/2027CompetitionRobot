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

### Real Hardware (REV SPARK MAX + NEO) Example

```java
/**
 * Implements {@link XxxHardware} with a NEO on a SPARK MAX. The built-in encoder is relative,
 * so the mechanism must be homed after every power-up.
 */
public class XxxHardwareRev implements XxxHardware {

    // TODO confirm on the real mechanism: positive volts must move the mechanism "up"
    static final boolean INVERTED = false;
    static final int CURRENT_LIMIT = 40;
    static final double GEAR_RATIO = 100.0;
    static final double MIN_LIMIT_DEGREES = 2.0;     // soft limits: inside the hard stops
    static final double MAX_LIMIT_DEGREES = 115.0;

    final SparkMax motor;
    final RelativeEncoder encoder;
    final SparkMaxConfig config = new SparkMaxConfig();
    boolean brake;

    /** @param canId the SPARK MAX CAN ID (owned by RobotContainer / the testbot) */
    public XxxHardwareRev(int canId) {
        this.motor = new SparkMax(canId, MotorType.kBrushless);
        this.encoder = motor.getEncoder();

        config.inverted(INVERTED).smartCurrentLimit(CURRENT_LIMIT);
        config.encoder
                .positionConversionFactor(360.0 / GEAR_RATIO)         // rotations -> degrees
                .velocityConversionFactor(360.0 / GEAR_RATIO / 60.0); // RPM -> degrees/second

        this.brake = true;
        applyConfig(ResetMode.kResetSafeParameters);
    }

    /**
     * Sends the whole config to the SPARK and PERSISTS it, so a brownout or controller reset
     * comes back with brake mode and the current limit instead of coast and the default limit.
     */
    private void applyConfig(ResetMode resetMode) {
        config.idleMode(brake ? IdleMode.kBrake : IdleMode.kCoast);
        motor.configure(config, resetMode, PersistMode.kPersistParameters);
    }

    @Override
    public void setBrake(boolean brake) {
        this.brake = brake;
        applyConfig(ResetMode.kNoResetSafeParameters);   // never reset parameters mid-run
    }

    @Override
    public double getSomeValue() {
        // the SPARK reports a reset (brownout) here: re-apply config, and the relative
        // encoder lost its zero, so the subsystem must re-home (it checks isHomed)
        if (motor.getWarnings().hasReset) {
            applyConfig(ResetMode.kNoResetSafeParameters);
            motor.clearFaults();    // UNVERIFIED on hardware: confirm hasReset clears, or this returns NaN forever
            return Double.NaN;      // NaN forces the subsystem to its fault / needs-homing state
        }
        return encoder.getPosition();
    }

    @Override
    public double getMinLimitDegrees() { return MIN_LIMIT_DEGREES; }

    @Override
    public double getMaxLimitDegrees() { return MAX_LIMIT_DEGREES; }

    @Override
    public boolean isBrakeEnabled() { return brake; }

    @Override
    public double getMotorAmps() { return motor.getOutputCurrent(); }

    @Override
    public void applyVolts(double volts) { motor.setVoltage(volts); }
}
```

Notes: `ResetMode.kResetSafeParameters` only in the constructor; `PersistMode.kNoPersistParameters`
is the mistake the PracticeArm dry run made (config lost on brownout). For a SPARK Flex use
`SparkFlex` / `SparkFlexConfig`; for a Kraken there is no template here yet: apply a `TalonFXConfiguration`
once in the constructor and check the returned `StatusCode`.
