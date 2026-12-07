---
name: auto
description: Design and build an autonomous routine - requirements from the game manual, a command sequence with timeouts and cleanup, drive-to-pose vs PathPlanner choice, alliance-aware poses, selection via DigitBoardProgramPicker, simulation test, and a fallback. Use when the user wants a new auto, to change an auto, or asks what autos to build first.
argument-hint: <what the auto should do, e.g. "score preload then collect from depot and score again">
---

# Auto: $ARGUMENTS

An auto's job is **reliable points**, not impressive paths. The best auto is the simplest one that
scores the available points and never breaks a rule. Load the `frc-patterns` skill (`commands.md`,
"Common Autonomous Patterns") and read `SwerveToPoseCommand` / `SwerveToHeadingCommand` and
`DigitBoardProgramPicker` before designing.

## 1. Requirements (write them down, cite rules)

- AUTO length and what scores in AUTO (from `game/manual.txt` or `game/analysis.md`; don't assume 15 s).
- Rules that bind autos: field-crossing limits, who may touch what, preload limits, game-piece
  starting locations. Use `/rule-check` for anything ambiguous. A foul in auto is a bad trade.
- Start pose(s). Ask which positions the drive team can reliably place the robot at; support
  **more than one** start (also needed so field gates can open, per the manual's G303-style rule).
- What the mechanisms can actually do today. Don't design around a subsystem that isn't built.
- Expected points of this auto, and what it risks (collision with alliance partners, rule limits).

## 2. Choose the simplest tool

| Need | Use |
|---|---|
| Score preload, maybe leave | Subsystem commands + a timed `SwerveToPoseCommand` or short drive |
| A few straight-ish moves between known poses | Sequence of `SwerveToPoseCommand` (poses from `Field`, alliance-aware) |
| Curved paths, many moves, or visual editing needed | PathPlanner (`src/main/deploy/pathplanner/`), mirrored per the field symmetry rule |

Default to drive-to-pose. Move to PathPlanner only when a sequence needs continuous curved motion
or the team wants to edit paths visually. Don't add it for its own sake (in 2026 gains were hardcoded
while autos were tuned; see `claude-docs/pid-tuning-guide.md`).

## 2b. Build rules

- Where it lives: a factory in an `Autos`-style class or the relevant subsystem for short ones; a command
  class under `commands/auto/` if long. One method per named auto.
- Compose with `Commands.sequence/parallel/deadline/race` (see `CLAUDE.md` composition table).
  **Every step that can fail to finish has a `withTimeout(...)`.** A stuck step that blocks the rest
  of the auto is the most common failure.
- **Interlocks and ordering:** spin up shooters/arm positioning in parallel with driving
  (`deadline`/`alongWith`), score only once `atGoal()/atSpeed()` are true (with a timeout fallback so a
  broken sensor doesn't freeze the auto).
- **Clean up:** `.finallyDo(interrupted -> { stop everything })` on the whole auto, so teleop starts
  with nothing running and nothing extended illegally.
- **Alliance-aware:** every field pose comes from `Field` (which uses `Util.isRedAlliance()` and the
  chosen mirror/rotate symmetry). No hardcoded blue-only numbers.
- **Start pose:** reset odometry to the chosen start pose at the beginning (or use vision at
  start); log it so a wrong start position is visible on the dashboard.
- **Hard limits in code** for rule lines (e.g. clip the target pose so BUMPERS can't cross a line
  that is a foul in AUTO).
- Whole auto wrapped with a timeout at the AUTO length minus a small margin.

## 3. Selection

Register it with `DigitBoardProgramPicker` (short code on the DigitBoard in the pits/at the driver
station, dashboard chooser in sim). Names must be unique and describe start + goal ("Center-ScoreDepot").
Add a **fallback** auto (score what's preloaded / drive off the line) and make it the default, so a
bad selection never leaves us with nothing.

## 4. Verify in simulation (required)

Use the `/sim-test` procedure: run the auto on **both alliances and every supported start pose**. Check
poses on the field widget, command order in `CommandLogger` output, that it finishes before the AUTO
time, and that nothing is left running at teleop. Also test the degraded case: block a step (e.g.
never report `atSpeed`) and confirm the timeout fallback fires and the auto continues.
Real-robot-only checks (odometry drift, gamepiece handling, field carpet) go in the report.

## 5. Report and log

Report: points expected, rules relied on, start poses, which steps have timeouts and why, what was
**not** verified (needs the robot), and the tuning knobs to adjust (`Config` keys). Log the session.
Suggest the next auto to build, in order of points per risk.
