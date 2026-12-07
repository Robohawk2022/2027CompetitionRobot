---
name: tune
description: Guided, safe tuning session for a mechanism's gains (flywheel/shooter velocity, arm/elevator/turret position, swerve auto gains) - characterize feedforward first, then kP, kD only if needed, never kI; verify under real load; save values into Config.java. Use when the user wants to tune, fix oscillation/overshoot/slow response, or set gains for a mechanism.
argument-hint: <mechanism, e.g. shooter | arm | elevator | swerve-heading>
---

# Tune: $ARGUMENTS

Tuning happens at the robot, with a human. You are the coach: you read the code, pick the starting
values, say exactly what to change next and what to watch, and record the result. Background:
`claude-docs/pid-tuning-guide.md` (read it; its examples are 2026, the method is unchanged).

## 0. Before touching anything

1. Find the mechanism's subsystem, its `Config` interface (gains are `pref(...)`, so they can be
   changed live from the dashboard), and whether the loop runs **in our Java** (position
   mechanisms with `Trapezoid` + PID) or **on the motor controller** (SPARK/TalonFX velocity via
   `PIDFConfig`). That decides *when* a new value takes effect (every loop vs the next command start).
2. Read the dashboard keys it publishes (`CurrentRpm`/`DesiredRpm`/`ErrorRpm`, `AngleCurrent`/
   `AngleDesired`, `Mode`, `AtGoal?`). If something needed to see the response isn't published,
   add it first; you can't tune what you can't see.
3. Ask the human for the **safety checklist** and wait for confirmation (don't skip, even if they say
   it's quick): mentor/experienced student present; robot on blocks or mechanism has clear travel;
   someone's hand on the disable key (spacebar); battery charged (> 12.3 V resting); current gains
   written down so they can be restored; mechanical limits/soft limits confirmed working.
4. Write the current values to the session log *now*. They are the rollback.

## 1. Recipe by control type

**Always:** change one gain at a time; small steps (×2 up or ×0.5 down); write down every value
tried and what happened; **kI stays 0** (windup); re-run after any mechanical change.

### Velocity (flywheel, roller, shooter)
1. kP = kD = 0. Estimate kV = 12 V / free speed (NEO 5676 RPM → ≈ 0.0021 V/RPM; Kraken X60
   6000 RPM → 0.12 V per rev/s). Add **kS** (volts to start moving) if low speeds stall.
2. Command a mid speed. Raise kV until steady speed is 90-95% of goal. Feedforward should do
   ≥ 90% of the work; if P is doing most of it, kV is too low.
3. Add kP from tiny (REV gains are very small: 0.0001) and double until it reaches the goal and holds
   without buzzing. Back off one step from the first oscillation.
4. kD only if kP overshoots at the best settling speed.
5. **Test the real use:** shoot a string of game pieces and confirm it recovers speed between
   shots (`AtSpeed?` returns true before the next feed). Check at the lowest and highest speeds.
6. Hand-check mechanics first if behavior changes day to day (belt tension, bearing drag, jams).

### Position (arm, elevator, turret, wrist)
1. Verify **homing/zeroing and soft limits first**. Command nothing open-loop near a hard stop.
2. Gravity: set kG so the mechanism **holds still** unpowered by feedback (arm: kG·cos θ).
   Add kS for stiction. kV from free speed. These make the profile followable.
3. Set `Trapezoid` max velocity/acceleration **conservatively** (≈ 50% of what the mechanism can do),
   raise later. A profile it can't follow causes "tuning" problems that aren't gain problems.
4. kP from small; raise until the mechanism tracks the profile with little lag and no oscillation
   at the goal. kD to damp overshoot at the end of motion.
5. Verify at **both ends of travel and with game piece loaded**; gravity load changes with angle/payload.
6. Confirm hold: command a goal, wait 5 s, error stays within tolerance without current creeping up.

### Swerve auto gains (`Config.SwerveAuto`: heading, translation)
Run `SwerveTestbot` sequences. Tune heading kP first (turn 90°, no swing past), then translation
kP (drive 3 ft). Drive/steer motor gains in `SwerveHardwareConfig` are tuned; **leave them alone
unless the user says otherwise.** Drivetrain characterization: `SysIdTestbot` (real robot only).

## 2. Run the session

For each step give the human: the exact Preference name and new value, the button/command to
trigger, what the numbers should do, and what to report back ("settles in < 1 s", "bounces ±100").
Interpret their report with this table; don't guess beyond it:

| Symptom | Likely cause | Next step |
|---|---|---|
| Stops a fixed amount short | kV/kP low | raise kV, then kP |
| Bounces around goal, buzzing | kP too high | halve kP (add tiny kD only if now too slow) |
| Overshoots, then settles | kP or kV a bit high | lower kV slightly, then kP |
| Slow to arrive | gains low overall | raise kV, then kP |
| Nothing changed | command not restarted, or key isn't a Preference | restart the command; check where the loop runs |
| Different from yesterday | battery/mechanical | charge battery; check friction/belts/jams |

Stop and ask the human if current climbs and stays high, the mechanism hits a limit, anything
smells/sounds wrong, or the response is getting *worse* for two steps in a row.

## 3. Save it

- Put final values in `Config.java` (`PIDFConfig` argument order is **kP, kI, kIZone, kD, kV**; kV is last),
  with a comment on conditions (battery, load, date).
- **Preferences persist on the robot**: a saved value overrides the new default. Tell the human to
  delete the key in the dashboard's Preferences table and restart robot code so the committed default
  takes effect, and to do the same on every robot/practice bot.
- Commit message states what was tuned and how it behaved. Log the session: starting values,
  every trial, final values, test conditions, anything left unverified (e.g. "not tested with a loaded hopper").
- If the mechanism is used in autos, say so: re-run those autos after the gain change.
