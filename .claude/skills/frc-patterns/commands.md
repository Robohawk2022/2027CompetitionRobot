# Commands, Composition, Triggers, Autos and Wiring

## Command Patterns

> **Before implementing commands**, check `claude-docs/` for established patterns in this codebase. Session logs document command approaches that worked (or didn't).

### Command Factory (Preferred)

```java
/**
 * @param preset a preset angle
 * @return a command that moves to that angle using trapezoid motion
 */
public Command presetCommand(ArmPreset preset) {
    Trapezoid trapezoid = new Trapezoid(maxVelocity, maxAcceleration);
    Timer timer = new Timer();
    return startRun(
        () -> {
            currentMode = preset.name();
            pid.reset();
            trapezoid.calculate(currentAngle, currentVelocity, preset.angle());
            timer.restart();
        },
        () -> {
            State state = trapezoid.sample(timer.get());
            closedLoop(state.position, state.velocity);
        });
}
```

### Standalone Command Class

Use standalone command classes when:
- Command logic exceeds ~10 lines (too complex for inline factory)
- Command needs its own state fields (timers, PID state, etc.)
- Command coordinates multiple subsystems

```java
/**
 * <p>Complex command with its own state.</p>
 */
public class XxxCommand extends Command {

    static final boolean enableLogging = false;

    final Subsystem1 subsystem1;
    final Subsystem2 subsystem2;

    public XxxCommand(Subsystem1 subsystem1, Subsystem2 subsystem2) {
        this.subsystem1 = Objects.requireNonNull(subsystem1);
        this.subsystem2 = Objects.requireNonNull(subsystem2);
        addRequirements(subsystem1, subsystem2);
    }

    @Override
    public void initialize() {
        // Reset PID controllers, timers, set currentMode
    }

    @Override
    public void execute() {
        // Run every 20ms
    }

    @Override
    public void end(boolean interrupted) {
        // Cleanup
    }

    @Override
    public boolean isFinished() {
        return false;
    }
}
```

---

## WPILib Command Types Reference

| Command Type | Factory Method | Purpose |
|-------------|----------------|---------|
| `InstantCommand` | `runOnce()` | Executes once, finishes immediately |
| `RunCommand` | `run()` | Runs continuously until interrupted |
| `StartEndCommand` | `startEnd()` | Action on start, cleanup on end |
| `FunctionalCommand` | `startRun()` | Full lifecycle with init + execute |
| `WaitCommand` | `Commands.waitSeconds()` | Delays for duration |
| `WaitUntilCommand` | `Commands.waitUntil()` | Waits until condition true |
| `ConditionalCommand` | `Commands.either()` | Selects between two commands |
| `SelectCommand` | `Commands.select()` | Selects from map at runtime |
| `RepeatCommand` | `.repeatedly()` | Restarts when finished |
| `DeferredCommand` | `Commands.defer()` | Creates command lazily |

```java
// Common factory examples
return runOnce(() -> hardware.resetEncoder());           // instant
return run(() -> applyVolts(0));                         // continuous
return startEnd(() -> applyVolts(6.0), () -> applyVolts(0));  // start/end
return startRun(() -> pid.reset(), () -> applyVolts(pid.calculate(current, target)));
Commands.waitSeconds(2.0);
Commands.waitUntil(() -> shooter.atSpeed());
Commands.either(arm.highCommand(), arm.lowCommand(), () -> sensor.isDetected());
```

---

## Command Lifecycle

| Method | When Called | Purpose |
|--------|-------------|---------|
| `initialize()` | Once, when scheduled | Reset PID, timers, set mode |
| `execute()` | Every 20ms | Main control logic |
| `isFinished()` | After each execute | Return `true` to end normally |
| `end(boolean)` | Once, when ending | Cleanup; `interrupted=true` if cancelled |

```java
@Override
public void initialize() {
    pid.reset();
    currentMode = "running";
    timer.restart();
    // DON'T: Create objects here (allocate in constructor)
}

@Override
public void execute() {
    applyVolts(pid.calculate(current, target));
    // DON'T: Allocate objects (GC pauses) or exceed 20ms
}

@Override
public void end(boolean interrupted) {
    applyVolts(0);
    currentMode = "idle";
}
```

---

## Command Composition Patterns

| Pattern | Factory | Decorator | End Condition |
|---------|---------|-----------|---------------|
| Sequential | `sequence(a, b, c)` | `a.andThen(b)` | Each finishes in order |
| All Parallel | `parallel(a, b)` | `a.alongWith(b)` | ALL must finish |
| Race Parallel | `race(a, b)` | `a.raceWith(b)` | ANY finishes (others stop) |
| Deadline Parallel | `deadline(d, a, b)` | `a.deadlineWith(d)` | Deadline finishes (others stop) |

```java
// Sequential
Commands.sequence(intake.deployCommand(), intake.runCommand().withTimeout(2.0));
shooter.shootCommand().andThen(shooter.stowCommand());

// Parallel variants
Commands.parallel(arm.moveCommand(), intake.runCommand());      // wait for all
Commands.race(intake.runCommand(), Commands.waitSeconds(5.0));  // first wins
Commands.deadline(drivetrain.driveCommand(), shooter.spinUpCommand()); // deadline wins

// Decorators
command.withTimeout(2.0)                   // interrupt after duration
       .until(() -> atGoal())              // interrupt when true
       .onlyWhile(() -> button.get())      // interrupt when false
       .unless(() -> skip())               // skip if true at start
       .onlyIf(() -> ready())              // skip if false at start
       .finallyDo((i) -> cleanup())        // always run at end
       .repeatedly()                       // restart when finished
```

---

## Trigger Bindings

| Method | When Starts | When Ends |
|--------|-------------|-----------|
| `onTrue()` | false→true | Command finishes |
| `onFalse()` | true→false | Command finishes |
| `whileTrue()` | Becomes true | false OR finishes |
| `whileFalse()` | Becomes false | true OR finishes |
| `toggleOnTrue()` | false→true (toggle) | Next toggle OR finishes |

```java
// Basic bindings
operator.a().whileTrue(arm.presetCommand(ArmPreset.HIGH));  // hold to run
operator.b().onTrue(shooter.shootCommand().withTimeout(1.0)); // press to start
operator.x().toggleOnTrue(intake.runCommand());              // toggle on/off

// Trigger composition
operator.a().and(arm::isAtPosition).onTrue(shooter.shootCommand());  // AND
operator.leftBumper().or(operator.rightBumper()).whileTrue(slowMode); // OR
sensor.debounce(0.1);  // 100ms debounce
```

---

## Common Autonomous Patterns

```java
// Simple sequential auto
public Command simpleAuto() {
    return Commands.sequence(
        shooter.spinUpCommand().until(() -> shooter.atSpeed()).withTimeout(2.0),
        intake.feedCommand().withTimeout(1.0),
        drivetrain.driveDistanceCommand(3.0)
    );
}

// Parallel: prepare while driving
public Command efficientAuto() {
    return Commands.deadline(
        drivetrain.driveToPositionCommand(target),
        shooter.spinUpCommand(),
        arm.scorePositionCommand()
    ).andThen(intake.feedCommand().withTimeout(0.5));
}

// Conditional auto
Commands.either(
    pickupAndScoreSequence(),
    drivetrain.parkCommand(),
    () -> vision.seesGamePiece()
);

// Safety: timeouts + cleanup
auto.withTimeout(14.5).finallyDo((i) -> { shooter.stop(); intake.stop(); });
```

In 2026 autos were PathPlanner files in `src/main/deploy/pathplanner/` selected at the robot with `DigitBoardProgramPicker` (a hardware picker on a REV DigitBoard, falling back to a dashboard chooser in simulation). Both pieces still exist in `util/`; the 2026 `AutonomousSubsystem` that tied them together did not carry over.

---

## Wiring in RobotContainer

```java
public class RobotContainer {

    // CAN/PWM IDs for the competition robot
    static final int ARM_CAN_ID = 10;

    // Controllers (GameController handles Xbox/8BitDo/Logitech)
    final GameController driver = new GameController(0);
    final GameController operator = new GameController(1);

    // Subsystems
    final SwerveSubsystem swerve;
    final ArmSubsystem arm;

    public RobotContainer() {
        // Create hardware and subsystems
        swerve = new SwerveSubsystem(RobotBase.isSimulation()
                ? new SwerveHardwareSim()
                : new SwerveHardwareCTRE());
        arm = new ArmSubsystem(RobotBase.isSimulation()
                ? new ArmHardwareSim()
                : new ArmHardwareRev(ARM_CAN_ID));

        // Set default commands
        swerve.setDefaultCommand(swerve.driveCommand(driver));
        arm.setDefaultCommand(arm.idleCommand());

        // Bind controls
        configureBindings();
    }

    private void configureBindings() {
        driver.leftBumper().whileTrue(swerve.orbitCommand(driver));
        driver.leftStick().onTrue(swerve.zeroPoseCommand());
        operator.a().whileTrue(arm.presetCommand(ArmPreset.HIGH));
    }
}
```
