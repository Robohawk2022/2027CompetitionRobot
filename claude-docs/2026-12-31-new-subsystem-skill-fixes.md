# 2026-12-31: /new-subsystem skill fixes from the PracticeArm dry run

## Summary
Applied the nine gaps found in the dry run (see `2026-12-08-new-subsystem-dry-run-practice-arm.md`) to
`.claude/skills/new-subsystem/SKILL.md`, on `fix/new-subsystem-skill` branched from `main`. The dry-run branch
(`dryrun/practice-arm`) stays unmerged.

## Files changed
- `.claude/skills/new-subsystem/SKILL.md`: brief now requires hardware-constant soft limits with margin and a
  homing-direction-vs-inversion check; placeholder-CAN-ID mechanisms stay out of RobotContainer; defaults add
  auto-home (first enable + auto start) with stall grace and timeout, NaN/stale-sensor fault handling, SPARK
  persist/reset-safe config, Trapezoid allocation note, verboseLogging false; units rule reconciled
  (feet/degrees at hardware/Config/dashboard boundary, meters/radians internally); Step 3 requires fake-hardware
  unit tests for homing/timeout/NaN/disable-during-homing and notes shell-written files bypass the hook.
- `claude-docs/systemcore-upgrade-checklist.md`: note that `Dash.putSendable` (Mechanism2d) needs a 2027 replacement.

## Testing done
Docs-only change; no Java touched. Not run through a second dry run.

## Open issues / notes for next session
- Gap 1 says soft limits are hardware constants; `frc-patterns` templates may still show them in Config. Check and align.
- Re-run the skill on a throwaway mechanism to confirm the new steps produce the expected files.
- Reconnect the frc-networktables MCP server (failed again 2026-12-31).
