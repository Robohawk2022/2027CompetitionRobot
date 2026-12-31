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

## Follow-up: frc-patterns templates aligned
`architecture.md` (soft limits are hardware constants; Config example no longer uses a MaxAngle limit; hardware
interfaces use degrees/feet), `subsystems.md` (verboseLogging false, `isHomed` gate, NaN fault handling, goal clamped to
hardware soft limits, interface gains `getMin/MaxLimitDegrees`, NaN-valid note), `debugging.md` (verboseLogging is a local toggle).
Added a REV SPARK MAX + NEO `XxxHardwareRev` template to `subsystems.md` (persisted config, reset-safe only in
constructor, `hasReset` handling). Its REVLib calls were compile-checked in a scratch class (removed); the template itself
is a snippet. **Unverified on hardware:** that `getWarnings().hasReset` clears after `clearFaults()`.

## Testing done
Docs-only change; no Java touched. Not run through a second dry run.

## Open issues / notes for next session
- Re-run the skill on a throwaway mechanism to confirm the new steps produce the expected files.
- Reconnect the frc-networktables MCP server (failed again 2026-12-31).
