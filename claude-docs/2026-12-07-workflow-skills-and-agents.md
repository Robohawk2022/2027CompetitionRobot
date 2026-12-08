# Session: Workflow skills, agents, and the wpilog reader (phase 3 of kickoff prep)

**Date**: 2026-12-07
**Duration**: ~45 minutes

## Summary

Added the build-season and competition workflow skills and two read-only agents, plus a small
`.wpilog` reader so `/match-debug` can work from a real log.

## Changes Made

### Files Created
- `tools/wpilog.py` - `entries | summary | series | around | console` over a `.wpilog`, using
  `wpiutil` from the MCP venv (`.mcp-server/venv/bin/python tools/wpilog.py ...`)
- `.claude/skills/tune/SKILL.md` - guided tuning: safety checklist, velocity/position/swerve recipes
  (feedforward first, no kI), symptom table, saving to `Config.java`, the Preferences-persist trap
- `.claude/skills/auto/SKILL.md` - requirements from the rules, drive-to-pose vs PathPlanner,
  mandatory timeouts, cleanup, alliance-aware poses, selector + fallback, sim test on both alliances
- `.claude/skills/sim-test/SKILL.md` - plan checks first, headless sim + `frc-networktables` MCP tools,
  limits/disable/both-alliance/timeout checks, evidence table report, known sim limits
- `.claude/skills/pit-check/SKILL.md` - GO/NO-GO: git/build state, safety scan, preference drift,
  deploy record, human-at-robot checklist, UNVERIFIED rule
- `.claude/skills/match-debug/SKILL.md` - timeline-first log diagnosis, symptom table, brownout
  deep-dive, report format, "add the missing logging" rule
- `.claude/agents/frc-reviewer.md` - read-only reviewer: safety, correctness, team rules, competition
- `.claude/agents/sim-verifier.md` - independent sim verification returning PASS/FAIL/INCONCLUSIVE

### Files Modified
- `CLAUDE.md` - skills table, agents note, `tools/` in structure, index line

## Testing Done

- [x] `tools/wpilog.py` against a synthetic wpilog (hand-built v1.0 file; wpiutil's Python can read
      logs but not write them): summary, entries, series, around, console all produce correct output.
      **Not tested on a real robot log yet.** Entry names in `summary` (`/power/batteryVolts`,
      `DS:enabled`, `console`, `systemStats/batteryVoltage`) are best guesses; the first real log may
      need `entries` to find the right names.
- [x] Headless sim starts in this container (`./gradlew simulateJava -Pheadless`, NT port 5810 up in
      ~10 s) and a Python `ntcore` client connects. Sim prints stale-CAN and joystick warnings (noted in skill).
- [ ] `frc-networktables` MCP tools were NOT exercised: the server failed to connect at session start
      (sim wasn't running). `/sim-test` has not been run end to end.
- [ ] None of the skills/agents have been exercised on a real task yet

## Findings worth a follow-up

- **(Fixed in PR #11, 2026-12-07.) `PowerLog.start()` / `PowerLog.update()` were commented out in `Robot.java`.** Battery, brownout,
  and CAN history are therefore not in the wpilog, which weakens `/match-debug` (and `/pit-check` flags it).
  Left as is: the reason isn't recorded (possibly API differences on the new controller). Decide
  at the SystemCore upgrade.
- `.hoot` (CTRE) logs need Tuner X; no converter is wired in.

## Next

1. Dry run of `/new-subsystem` on a fake mechanism, then `frc-reviewer` and `sim-verifier` on it
2. Re-check the WPILib 2027 docs once published and update hooks/skills for SystemCore and `org.wpilib`
3. Run `/match-debug` on the first real log from the new robot and fix `wpilog.py` entry names
