# Session: Scaffold 2027 Project from 2026 Robot

**Date**: 2026-12-06
**Duration**: ~45 minutes

## Summary

Created the 2027CompetitionRobot project by carrying over the build system, Claude Code tooling, coding conventions, and reusable utilities from 2026CompetitionRobot. No subsystems or commands were carried over; the 2027 game needs new ones. The project builds and tests pass on the 2026 WPILib toolchain.

## Why the 2026 toolchain

WPILib 2027 does not exist yet (checked the Gradle plugin portal on 2026-12-06: newest GradleRIO is 2026.2.1). It normally ships the first week of January. The upgrade steps are in CLAUDE.md under "Season Setup" and in README.md. Short version: run the WPILib VS Code importer on this folder, then re-add the `-Pheadless` / `-Probot` blocks to `build.gradle` and refresh vendordeps.

## Changes Made

### Copied unchanged from 2026
- `build.gradle`, `settings.gradle`, `gradle.properties`, `gradlew`, `gradlew.bat`, `gradle/wrapper/*`
- `.gitignore` (WPILib version, replaces the GitHub Java stub)
- `.wpilib/wpilib_preferences.json` (team 3373)
- `vendordeps/*.json` (Phoenix6 26.3.0, REVLib 2026.0.5, PathPlanner 2026.1.2, QuestNav 2026-1.0.0, WPILibNewCommands). All 2026 versions; replace at kickoff.
- `.vscode/settings.json`, `.github/workflows/build.yml`
- `.claude/settings.json`, `.claude/hooks/*.sh`
- `.mcp.json`, `.mcp-server/` (NetworkTables and FRC docs MCP servers; run `.mcp-server/setup.sh` once to create the venv)
- `src/main/deploy/example.txt`
- `src/main/java/frc/robot/Robot.java`, `GameController.java`
- `src/main/java/frc/robot/util/`: `Util`, `Trapezoid`, `CommandLogger`, `TeleopInput`, `PowerLog`, `DigitBoard`, `DigitBoardProgramPicker`
- `src/test/java/frc/robot/util/UtilTest.java`, `TrapezoidTest.java`
- `claude-docs/README.md`, `radio-guide.md`

### Created or adapted
- `CLAUDE.md` - 2026 version with: new Season Setup section, generic project structure, 2026-specific examples trimmed, utilities table, fresh Session Documentation Index
- `README.md` - project README with build commands, kickoff upgrade steps, and layout (the 2026 README was a test plan)
- `src/main/java/frc/robot/Main.java` - now reads the `ROBOT_CLASS` env var that `build.gradle` sets from `-Probot`. In 2026 this flag was documented but `Main` ignored it and had to be hand-edited.
- `src/main/java/frc/robot/RobotContainer.java` - stripped to driver controller + CommandLogger registration + empty bindings, with TODO comments showing the pattern
- `src/main/java/frc/robot/Config.java` - kept `Logging`, `SwerveTeleop` (needed by `GameController` and `TeleopInput`), and `PIDFConfig`; removed every 2026 mechanism section
- `src/main/java/frc/robot/util/Field.java` - kept field layout, AprilTag lookups, boundary check; removed 2026 hub/zone code and left a TODO region
- `.vscode/launch.json` - `projectName` changed to `2027CompetitionRobot`
- `.claude/hooks/move-docs.sh`, `check-docs-reminder.sh` - fixed paths that said `.claude-docs/` while CLAUDE.md says `claude-docs/`
- `.claude/settings.local.json` - fresh permissions (gradle build/test/sim, FRC doc domains, MCP servers enabled); dropped the one-off git commit permission from 2026
- `claude-docs/pid-tuning-guide.md` - copied with a header noting the examples refer to 2026 mechanisms

### Deliberately not carried over
- `subsystems/` (swerve, limelight, shooter, ballpath, led, power, auto), `commands/`, `testbots/` - game-specific. The 2026 repo stays the reference: https://github.com/Robohawk2022/2026CompetitionRobot
- `src/main/deploy/pathplanner/` - 2026 field
- `all_logs.json`, `dashboard.txt`, `simgui-ds.json` - stray files tracked in the 2026 repo
- `claude-docs/launcher-guide.md` and all 2026 session logs

## Config Changes

- Kept `Logging/*` and `SwerveTeleop/*` preferences with 2026 defaults. `SwerveTeleop/MaxOrbitFPS` was dropped (only the orbit command used it).

## Testing Done

- [x] `./gradlew build` - passed (compile + UtilTest + TrapezoidTest) on WPILib 2026 / GradleRIO 2026.2.1
- [ ] Simulation - not run; there is nothing to drive yet
- [ ] Real hardware - n/a

## Known Issues / TODO

- [ ] **Kickoff**: upgrade to WPILib 2027 (see CLAUDE.md "Season Setup")
- [ ] Decide which vendordeps the 2027 robot needs and remove the rest
- [ ] `Robot.java` starts Phoenix `SignalLogger`; if CTRE hardware is not used in 2027, remove it along with the Phoenix6 vendordep
- [ ] `.claude/settings.local.json` is tracked in git, matching 2026. If people want machine-local permissions, add it to `.gitignore`
- [ ] Run `.mcp-server/setup.sh` on each dev machine that wants the MCP servers

## Notes for Next Session

Start with the swerve drivetrain; it was the first thing built in 2026 and everything else (auto, aiming, vision) depends on it. The 2026 swerve code (`CommandSwerveDrivetrain`, `SwerveSubsystem`, `SwerveHardwareConfig`, `TunerConstants`, `commands/swerve/*`) is a good starting point once the 2027 chassis is known, but re-run CTRE Tuner X swerve generation for the new robot rather than copying `TunerConstants` blindly.
