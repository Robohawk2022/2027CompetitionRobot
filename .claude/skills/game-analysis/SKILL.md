---
name: game-analysis
description: Kickoff-day analysis of the new FRC game from the game manual - scoring math, ranking points, robot constraints, cycle-time estimates, robot archetype recommendation, mechanism candidates, software plan. Writes game/analysis.md as a draft for the team strategy meeting. Use after the 2027 game manual is in game/.
argument-hint: "[focus, e.g. 'endgame' or 'auto only'; empty = full analysis]"
---

# Game Analysis $ARGUMENTS

Produce `game/analysis.md`: the strongest draft a senior engineer could hand the team at the start
of the kickoff strategy meeting. **Every number and constraint cites a rule or section** of the
manual. Mark estimates as estimates. Humans make the strategy call; this makes the call informed.

## 0. Inputs

- `game/manual.txt` must exist (else: `bash game/update-manual.sh`; no PDF → stop and say how to add it).
- The manual is long (~150+ pages). Read it in sections by line range; don't skip the scoring tables,
  the match-period rules, the robot construction (R) limits, or the glossary.
- If the user gives extra inputs (reveal video notes, field drawings, team constraints such as
  budget, build space, or "we must reuse the swerve"), use them and say so.
- With a focus argument, do only those sections, at the same rigor.

## 1. Extract the facts (sections 1-4 of the output)

1. **Game in one paragraph**: objective, game pieces, field elements, alliance interaction.
2. **Match timeline**: auto/teleop/endgame durations and anything that changes between them
   (e.g. scoring locations that open/close, human player phases).
3. **Scoring table**: every action, points in auto vs teleop, with rule/section refs.
   **Ranking points** and what earns each. Tiebreakers.
4. **Robot constraints**: frame perimeter, height (start and extended), extension limits,
   weight, bumper rules, game-piece possession limits, energy/air limits, anything surprising.
   One row each, rule-cited.

## 2. Do the math (section 5)

- For each scoring method: points per piece, **estimated cycle time** (drive distance from field
  dimensions ÷ realistic speed ~3-4 m/s, plus intake/score time), and points per match
  for a weak / average / strong robot. Show the arithmetic.
- Auto: what a 15 s routine can realistically score with our swerve (one, two, three pieces).
- Endgame: points vs time needed; when it beats one more cycle.
- RP: which ranking points are achievable by a single robot, which need the alliance.

## 3. Recommend (sections 6-8)

6. **Priority list** (must / should / could / won't), with the math above as justification.
   Default bias: **do fewer things reliably**; a consistent simple robot beats a fragile ambitious one.
7. **Robot archetype**: the one you recommend (plus one alternative), the mechanisms it needs,
   each mapped to a `/new-subsystem` type (elevator, arm, flywheel, roller, climber, turret), and
   the riskiest mechanism to prototype first.
8. **Software plan**:
   - AprilTag use (which tags, what they're on) and what goes into `Field.java` (`/field-setup`).
   - Auto routines worth building first; PathPlanner vs simple drive-to-pose.
   - Driver/operator control concept (who does what), automation that would cut cycle time
     (auto-align, auto-intake, shot calculation).
   - Rule-driven interlocks to code (extension limits, auto-only/endgame-only actions).
   - What can start **this week** in sim before any mechanism is designed.

## 4. Close out (sections 9-10)

9. **Open questions**: ambiguous rules (run `/rule-check` on each, or draft a Q&A question),
   and facts the manual doesn't give (field element tolerances, game piece behavior).
10. **Sources**: manual version, sections read.

Format: Markdown, tables for scoring and constraints, under ~400 lines. Lead with a 5-bullet
**TL;DR**. Then tell the user the 3 most important findings in chat, plus the file path, and log the
session in `claude-docs/`. Offer to publish the analysis as a shareable page for the team.
