---
name: match-debug
description: Diagnose what went wrong in a match or practice run from the robot's .wpilog (and .hoot) files - brownouts and battery sag, CAN problems, stalled or over-current mechanisms, commands that never ended or got interrupted, mode/connection glitches. Use when the robot died, browned out, stalled, behaved unexpectedly, or the user brings a log file or asks "what happened in that match?".
argument-hint: "<path to .wpilog> [what the driver saw, e.g. 'died at about 1:10 in teleop']"
---

# Match Debug: $ARGUMENTS

Work like an investigator: **timeline first, then hypotheses, then evidence.** Never state a cause
the log doesn't support; say "consistent with" and what would confirm it.

## 0. Get the data

- Ask for the `.wpilog` (robot: `/home/lvuser/logs` or the USB stick; Driver Station laptop also
  writes one) and the **driver's account with times** (match time or wall clock). Also ask which
  match/robot/battery and whether anything was changed since the previous match.
- CTRE `.hoot` files hold full-rate TalonFX supply/stator current and need **Tuner X** (or CTRE's
  converter to wpilog); this tool reads wpilogs only. If current at the motor matters, ask the user
  to open the `.hoot` in Tuner X and tell you the numbers, or export it.
- Put logs in a scratch/untracked place; **don't commit logs** (`*.wpilog`, `*.hoot` are git-ignored).

## 1. Read it with `tools/wpilog.py`

```bash
P=.mcp-server/venv/bin/python
$P tools/wpilog.py summary FILE                         # duration, modes, battery, brownouts, CAN, console errors
$P tools/wpilog.py entries FILE --grep <word>           # find real entry names (they vary)
$P tools/wpilog.py console FILE --grep 'error|warn|\[CMD\]'   # messages and command start/end with times
$P tools/wpilog.py around FILE --at <sec> --span 1.0    # what swung most around a moment (e.g. a brownout)
$P tools/wpilog.py series FILE <entry> --from a --to b --every 5   # one value over a window
```
Times are seconds from the start of the log. Convert the driver's "1:10 left in teleop" to log time
using the `DS:enabled`/`DS:autonomous` transitions from `summary` (teleop = 2:20 in 2026; check the manual).

## 2. Build the timeline

Mode changes, enables/disables, connection drops, brownouts, console errors, command interrupts.
Place the driver's reported symptom on it. Establish: **when did it first go wrong, and what changed
just before?**

## 3. Hypotheses by symptom (check the evidence that discriminates)

| Symptom | Look for | Typical cause / next step |
|---|---|---|
| Robot died / rebooted | `/power/brownedOut`, battery min, `rioInput` dips | **Brownout** (battery < ~6.8 V on roboRIO; SystemCore thresholds differ: check docs). See below |
| Slow / sluggish late in match | battery sag trend, high currents from several mechanisms | Weak battery; too many mechanisms at once; current limits too high |
| Lost comms (DS shows disconnect) but power fine | `DS:dsAttached`, `DS:fmsAttached`, radio/ethernet in console | Radio power/cable, brownout of radio, loose Ethernet, CAN-bus-off |
| One mechanism stopped | its current spiking then flat; `ErrorX` large and not closing; command interrupted/never finished | Jam/stall (needs current limit + stall detection + reverse), unplugged/CAN device lost, a command holding the requirement |
| Wrong auto / auto did nothing | `[CMD]` lines in auto, selected program value, console errors | Selector mismatch, command with no timeout stuck early, wrong start pose |
| Robot drove the wrong way / drifted | pose vs vision acceptance, heading jumps | Gyro not zeroed, alliance flip, bad vision estimates accepted |
| CAN errors / device missing | `/can/*`, console CAN timeouts, device ID | Loose connector, too much bus use, ID conflict |
| Command loop overruns | console "overrun"/"loop time" | Allocation or heavy work in `periodic`/`execute` |

**Brownout deep-dive:** `summary` for count/times → `around FILE --at <t> --span 1` to see which
currents/voltages moved at that moment. Distinguish *battery weakness* (voltage falls gradually
across the match, sag under any load) from *draw spikes* (several mechanisms or the drivetrain peaking
at once, battery otherwise healthy). Quantify: min voltage, time below 8 V, who peaked. Fixes are specific: lower
supply/stator limits, ramp rates, stagger mechanisms, check battery age/cabling, never "disable the brownout".

## 4. Report

```
Match <id>, robot <x>, battery <y>
Timeline: <3-8 key events with log times>
Most likely cause: <statement> (confidence: high/medium/low)
Evidence: <the numbers and lines that support it, each with the time>
Ruled out: <what you checked that doesn't fit>
Not determinable from this log: <what's missing, e.g. motor current needs the .hoot>
Fix / next step: <specific code change, config value, hardware check, or logging to add>
```
If a missing log entry blocked the diagnosis, **add the logging now** (small change, PR) so the
next failure is diagnosable: e.g. enable `PowerLog`, publish the stalled mechanism's amps/Mode.
Log the session in `claude-docs/` with the evidence (file name, times, numbers), not the log itself.
