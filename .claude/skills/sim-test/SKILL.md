---
name: sim-test
description: Run the robot (or a testbot) headless in simulation and verify behavior through the frc-networktables MCP server - enable/disable, drive, run an auto or a mechanism preset, read dashboard values, check limits and timing, and report pass/fail with evidence. Use to prove a change works before a PR, to test an auto on both alliances, or whenever the user asks to test/simulate/verify behavior.
argument-hint: "<what to verify, e.g. 'shooter presets' | 'auto Center-ScoreDepot both alliances' | 'swerve teleop'>"
---

# Sim Test: $ARGUMENTS

Goal: **evidence**, not a feeling. Every claim in the report is backed by a value you read from the
running simulation. If you can't observe it, say so; don't infer it from the code.

## 0. Plan the checks first

Write the checks as a short list *before* running anything: `action → what you will read → pass
criterion (a number or state)`. Examples: "enable teleop, hold preset HIGH → `AngleCurrent` within
1° of `AngleGoal` in < 2 s, never above max angle"; "auto on red → ends within 20 s, pose within
0.25 m of the goal pose, no command left in `get_active_commands`".

## 1. Start the sim

```bash
./gradlew build                                                  # must pass first
./gradlew simulateJava -Pheadless                                # whole robot
./gradlew simulateJava -Pheadless -Probot=XxxTestbot             # one mechanism
```
Run it in the background (`run_in_background`) and wait until it's up. Headless means WebSocket on
port 3300 and NetworkTables on 5810; no GUI. Never run a second sim while one is running (port clash).
Startup takes ~10 s (NetworkTables port 5810 opens). Expected sim noise you can ignore: repeated
"CAN message is stale" lines from the CTRE devices and "Joystick ... not available" warnings until a
controller is initialized with `set_joystick_input`. Real errors are exceptions and `ERROR` lines.

Then call the MCP tools (load their schemas with ToolSearch if needed):
- `connection_status` / `reconnect` / `scan_for_servers`: if the MCP server shows as failed or
  disconnected, say so, try `reconnect`, and if it still can't connect, report that the verification
  couldn't be done instead of guessing. (Session start can fail with "Connection closed" when the
  sim isn't running yet; start the sim, then reconnect.)
- `simulation_control_status`: confirm sim control works.

## 2. Drive the checks

| To do | Tool |
|---|---|
| Alliance and station | `set_alliance` (test **red and blue**) |
| Enable / disable / mode (teleop, auto, test) | `set_robot_mode` |
| Move the robot / press buttons | `drive_robot` (timed joystick) and `set_joystick_input` (axes, buttons, POV) |
| Read pose, velocity, heading | `get_robot_pose`, `get_robot_state`, `get_swerve_status` |
| Read subsystem dashboard values (`Mode`, `...Current/Desired/Goal/Error`, `AtGoal?`) | `get_subsystem_status`, `get_networktables_value`, `list_networktables` |
| What commands are running | `get_active_commands` |
| Preferences (gains, speeds) | `get_preference`, `list_preferences` |
| Vision/odometry health | `get_vision_status`, `get_odometry_diagnostics` |

Method for each check: set up state → trigger action → **poll** the value over time (don't read once)
→ compare to the criterion. Sample at least at the start, middle, and end of a motion, and look for
overshoot past limits, not just the final value.

Always test, in addition to the happy path:
- **Limits:** command beyond the soft limit; it must stop at the limit.
- **Disable mid-motion:** `set_robot_mode(enabled=false)`: outputs go to zero, nothing keeps moving.
- **Re-enable and re-run:** state resets cleanly (PID reset, profile restart).
- **Both alliances** for anything using `Field` or poses.
- **Timeouts/fallbacks:** for autos, make a precondition false and confirm the timeout path.

## 3. Report

```
Sim test: <what> @ <git short sha> (build: pass/fail)
| # | Check | Observed | Criterion | Result |
...
Not verified (needs real robot): <current draw, real friction, vision on real tags, latency, ...>
Problems found: <what, where, evidence>
```
Overall verdict: **PASS / FAIL / INCONCLUSIVE** (inconclusive = a tool or the sim wasn't available).
Stop the background sim when done (kill the gradle process) so ports are free. If you found a bug,
offer to fix it; if you fixed it, re-run the failing check. Log the session if code changed.

## Known limits

Sim does not model real motor current/brownout, belt or game-piece jams, wheel slip beyond the
CTRE sim, vision latency/noise on real cameras, or field carpet. A passing sim test means the
**logic** is sound, not that the mechanism is tuned. Gains and constants still need the real robot.
