# Session: Senior-engineer Claude configuration (phase 1 of kickoff prep)

**Date**: 2026-12-07
**Duration**: ~40 minutes

## Summary

Reconfigured Claude for the 2027 season: a senior FRC software engineer role, a protocol that turns
plain-language requests into an Engineering Brief before substantial work, default robotics
engineering principles, and SystemCore-aware upgrade notes. `CLAUDE.md` went from ~1,200 to ~240
lines; the templates and reference moved word for word into skills that load on demand.

## Changes Made

### Files Created
- `.claude/skills/frc-patterns/` - `SKILL.md` index plus `architecture.md`, `subsystems.md`,
  `commands.md`, `dashboard-and-testbots.md`, `utilities.md`, `debugging.md` (moved from CLAUDE.md)
- `.claude/skills/new-subsystem/SKILL.md` - `/new-subsystem <name> <type>`: brief, control recipe
  per mechanism type (elevator, arm, flywheel, roller, climber, turret), file order, sim verification

### Files Modified
- `CLAUDE.md` - rewritten: Role, Request → Engineering Brief, Robotics Engineering Principles, Skills
  table, SystemCore upgrade steps (org.wpilib packages, removed hardware features, re-add deploy gate),
  condensed architecture/critical rules, added Deploy gate to the index
- `claude-docs/README.md` - now holds the session log template (moved from CLAUDE.md)

## Decisions

- Briefs only for substantial work (new mechanism, autos, swerve/vision/safety, multi-file);
  trivial/small requests are done directly with a one-line restatement.
- User is the only Claude user for now (mentor), and SystemCore hardware is on order.

## Testing Done

- [x] Checked every heading from the old CLAUDE.md is in a skill file or condensed into the new rules
- [ ] Skills not yet exercised; the first real use will be `/new-subsystem` (dry run planned before kickoff)
- No Java changed, so no build impact

## Next (approved plan)

1. Kickoff skills: `/game-analysis`, `/rule-check`, `/field-setup` (manual PDF goes in the repo on Jan 9)
2. `/tune`, `/auto`, `/sim-test`; competition skills `/pit-check`, `/match-debug`
3. Agents: `frc-reviewer`, `sim-verifier`
4. Dry run of `/new-subsystem` on a fake mechanism before January 9, 2027
5. SystemCore upgrade when WPILib 2027 ships; update `frc-patterns` examples and hooks to `org.wpilib`
