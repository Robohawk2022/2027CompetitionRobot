---
name: new-subsystem
description: Scaffold a complete, simulation-first robot mechanism (elevator, arm, flywheel/shooter, roller intake, climber, turret, or other) - hardware interface, sim with Mechanism2d, real hardware class, Config, subsystem with command factories, testbot, RobotContainer wiring, session log. Use when the user asks to add/create/build a new subsystem or mechanism.
argument-hint: <name> <type: elevator|arm|flywheel|roller|climber|turret|other> [notes]
---

# New Subsystem: $ARGUMENTS

Build one mechanism end to end, simulation first. Load the `frc-patterns` skill for the code
templates (`subsystems.md`, `commands.md`, `dashboard-and-testbots.md`); this skill decides
*what* to build, those files show *how* it looks in this codebase.

## Step 0: Check, then write the brief

1. Search `claude-docs/` and `src/main/java/frc/robot/subsystems/` for this mechanism. If any of it
   exists, stop and ask whether to continue it or start fresh.
2. Write the Engineering Brief (format in `CLAUDE.md`). For a mechanism it must also state:
   - **Motor(s) and controller**: e.g. 2x Kraken X60 on TalonFX, 1x NEO on SPARK MAX. Unknown → ask;
     don't guess CAN IDs. Use placeholder IDs marked `// TODO confirm CAN ID` only if told to proceed,
     and then keep the mechanism **out of `RobotContainer`** (testbot only) until the ID is confirmed.
   - **Gearing, mass/inertia, travel limits** (and the sources: CAD, guess, measured).
   - **Position sensor and how it is zeroed** (absolute encoder, limit switch, current-homing, hard stop).
   - **Presets** (named positions/speeds) and who triggers them.
   - **Failure modes** and what the code does about each (see table below).
   - **Travel limits vs hard stops**: soft limits are hardware constants with margin inside the
     physical stops (not Preferences, and never equal to the stops); a Config value may only narrow them.
   - **Homing direction vs inversion**: state which way "home" drives and how the code proves the
     inversion is right before zeroing (a wrong sign zeroes at the wrong stop).
3. Show the brief and wait for "go" unless the user already said to proceed.

## Step 1: Pick the control recipe

| Type | Sim class | Feedforward | Control | Must-have safety |
|---|---|---|---|---|
| Elevator | `ElevatorSim` (gravity on) | `ElevatorFeedforward` (kS, kG, kV, kA) | `Trapezoid` profile + PD on position | Soft limits both ends, homing at bottom, current limit, slow-down near ends |
| Arm / wrist | `SingleJointedArmSim` (gravity on) | `ArmFeedforward` (kS, kG·cos θ, kV) | `Trapezoid` profile + PD on angle | Soft limits, absolute encoder or homing, never pass through the frame/bumper zone |
| Flywheel / shooter | `FlywheelSim` (`LinearSystemId.createFlywheelSystem`) | `SimpleMotorFeedforward` (kS, kV, kA) | Velocity: feedforward + P (often on-controller) | `atSpeed()` with tolerance + debounce before feeding; coast mode |
| Roller intake / indexer | `DCMotorSim` | none or kS | Open-loop volts | Stall/jam detection by current + time, reverse-to-clear command, beam-break if available |
| Climber | `ElevatorSim` or `DCMotorSim` | kG under load | Profiled position or volts with limits | Brake mode, ratchet/lock state, soft limits, **disabled until endgame unless overridden** |
| Turret | `SingleJointedArmSim` (gravity off) | `SimpleMotorFeedforward` | `Trapezoid` + PD, wrap-aware | Hard rotation limits (cables!), choose the short legal path |

Engineering defaults for every mechanism:
- **Feedforward does the work, feedback cleans up.** Start kP small, kI = 0 always, kD only if it oscillates.
- **Brake mode** for anything that holds a position; **coast** for flywheels.
- **Current limits** in the hardware class (start: 40 A NEO/SPARK, 40-60 A Kraken supply; stall-prone
  rollers lower). Name them `CURRENT_LIMIT` etc.
- **Zero-safe startup**: the mechanism does nothing until it knows where it is (`isHomed`).
  Homing runs automatically on first enable and at the start of auto (not only on a button), with a
  stall startup grace (ignore current for the first ~0.1 s) and a timeout that ends in a safe state.
- **Bad sensor data**: `Double.isNaN` (and stale/disconnected encoder) on the measured position and
  velocity stops the motor and sets `Mode` to a fault state; never feed NaN into a controller or `applyVolts`.
- **SPARK MAX / SPARK Flex config persists**: configure with `ResetMode.kResetSafeParameters` and
  `PersistMode.kPersistParameters` (REVLib 2026 top-level enums), so a brownout doesn't revert to
  coast and the default current limit. Re-apply config if the controller reports a reset.
- **Allocation**: `Trapezoid.sample` allocates per call. Keep it out of `periodic`; call it from the
  command's `execute` only (one allocation per loop is the known cost) or note it in the log.
- **`verboseLogging` defaults to false** in new code.
- **Sim matches reality's units and limits**, so a profile that works in sim is a sane starting point.
- Every command that can end has a clear end condition; anything used in autos gets a timeout at the call site.

## Step 2: Generate files (in this order)

1. `Config.java`: `interface Xxx { ... }` under the Subsystems region. Gains, speeds, tolerances,
   presets only, in feet/degrees. Booleans end in `?`.
2. `subsystems/xxx/XxxHardware.java`: the interface. **Units:** the hardware interface, Config and
   dashboard use feet/degrees/RPM, with the unit in the method name (`getHeightFeet`, `getAngleDegrees`,
   `getVelocityRpm`); feedforward and WPILib math inside the subsystem use meters/radians, converted
   once at that boundary with `Units`. Plus `applyVolts`, `getMotorAmps`, brake, and reset/zero.
3. `subsystems/xxx/XxxHardwareSim.java`: WPILib sim from the table, `Util.DT` updates, a
   `Mechanism2d` widget published with `Dash.putSendable`. Physical constants as `static final` here.
4. `subsystems/xxx/XxxHardwareRev.java` or `XxxHardwareCTRE.java`: real motors. Inversion, current
   limits, gear ratio, idle mode as constants. CAN IDs come in through the constructor.
5. `subsystems/xxx/XxxSubsystem.java`: preset enum, `currentMode`, dashboard builder, `periodic()`
   reading sensors only (no allocation), command factories (`idleCommand`, `presetCommand`, `homeCommand`,
   and any manual/override command), `atGoal()`/`atSpeed()`-style triggers.
6. `testbots/XxxTestbot.java`: own CAN ID constants, one button per preset, one for home, idle default.
7. `RobotContainer.java`: CAN ID constants, sim/real selection, default command, operator bindings.
   Ask before choosing buttons if the operator layout isn't decided.

## Step 3: Verify

- `./gradlew build` must pass (the hook also compiles after each edit; fix warnings it prints).
  **Files written from the shell bypass the Edit/Write hook**: run `.claude/hooks/check-frc-patterns.sh` and
  `.claude/hooks/validate-build.sh` by hand on each new file before reporting clean.
- **Unit test the logic with fake hardware** (`src/test/java/.../XxxSubsystemTest`): homing finds the stop and
  zeroes, homing timeout ends safe, NaN sensor stops the motor, disable during homing leaves it safe,
  soft limit clamps a goal. The sim run proves behavior; these prove the failure paths sim can't reach.
- Run `./gradlew simulateJava -Probot=XxxTestbot -Pheadless` and use the `frc-networktables` MCP tools to
  enable, run each preset, and confirm: reaches goal, no overshoot past limits, `Mode` updates, amps sane.
  If the MCP server is down, say so and list what still needs checking by hand.
- Self-review against "Common Mistakes" in `CLAUDE.md` before reporting done.

## Step 4: Report and log

- Tell the user what was built, what was verified in sim, and the **open hardware questions**
  (CAN IDs, inversion, gear ratio, zeroing) that must be confirmed on the real robot.
- Write the session log in `claude-docs/` and add it to the index in `CLAUDE.md`.
