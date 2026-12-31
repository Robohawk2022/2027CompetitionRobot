# 2026-12-08: /new-subsystem dry run (PracticeArm)

## Summary
Ran the `/new-subsystem` skill end to end on a throwaway arm (1x NEO/SPARK MAX, 100:1, 0.5 m, 3 kg, 0-110 deg,
home on hard stop) on branch `dryrun/practice-arm`. **Not for merge.** Purpose: find where the skill is weak before kickoff.

## Files changed (branch only, uncommitted)
Config.java (`PracticeArm` interface), RobotContainer.java, subsystems/practicearm/* (Hardware, Sim, Rev, Subsystem),
commands/practicearm/PracticeArmHomeCommand.java, testbots/PracticeArmTestbot.java.

## Testing done
- `./gradlew build` passes. Hook script run by hand on each new file (shell writes bypass the Edit/Write hook): clean.
- Headless sim via a Python ntcore + HALSim WebSocket driver (the frc-networktables MCP server failed to connect this session).
- Verified: preset ignored while unhomed (Mode NeedsHoming); homing from power-up and from 78 deg (stall detected, ~17.5 A at the stop);
  STOW/INTAKE/SCORE each reach goal with no overshoot (peak ~173 dps, limit 180); release mid-motion holds position;
  disable/enable holds; Mode/Homed?/AtGoal? update correctly. Gains needed no tuning in sim.
- Not tested: homing timeout, NaN sensor, disable during homing, soft-limit hit on real hardware.

## frc-reviewer verdict: BLOCK for real hardware (fine as sim)
Blockers: NaN angle reaches the motor; homing can zero at the wrong stop if INVERTED is wrong; soft limits are Preferences equal to the hard stops
(should be hardware constants with margin); SPARK config not persisted (brownout reverts to coast/default limit).
Also: throwaway wired into RobotContainer with placeholder CAN ID; no auto-home; Trapezoid.sample allocates per loop; no stall startup grace;
verboseLogging left true; no unit tests.

## Skill gaps to fix (proposed, not yet done)
1. Travel limits and home position are hardware constants with margin, not Config.
2. Add NaN/stale-sensor handling and "verify homing direction vs inversion" to safety requirements.
3. Auto-home on first enable and at start of auto.
4. SPARK: persist config, re-apply after reset. REVLib 2026 uses top-level `ResetMode`/`PersistMode`.
5. Don't wire placeholder-CAN-ID mechanisms into RobotContainer.
6. Note Trapezoid.sample allocation; default verboseLogging false.
7. Step 3 must cover homing timeout, NaN, disable during homing; require a fake-hardware unit test for the homing logic.
8. State that shell-written files bypass the compile hook; run it by hand.
9. Units: reconcile "degrees in method names" with CLAUDE.md "radians internal".

## Open hardware questions (for a real mechanism)
CAN ID, inversion, gear ratio, homing current/velocity thresholds, whether an absolute encoder is available.

## Notes for next session
Apply the skill fixes in a separate branch/PR from `main` (dry-run branch stays unmerged). Add `Mechanism2d`/`Dash.putSendable`
to the 2027 upgrade checklist. Reconnect the frc-networktables MCP server (failed at session start).

## Update 2026-12-31
All nine skill gaps above were applied (see `2026-12-31-new-subsystem-skill-fixes.md`); the `frc-patterns` templates were aligned and a REV
SPARK MAX template added. The `dryrun/practice-arm` branch itself stays unmerged and is deleted once this log is on `main`.
