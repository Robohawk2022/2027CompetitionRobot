# 2027CompetitionRobot

FRC Team 3373 (RoboHawks) robot code for the 2027 season. Java, WPILib command-based framework, Gradle build.

## Getting started

```bash
./gradlew build          # compile + unit tests
./gradlew simulateJava   # run the robot in the WPILib simulator
./gradlew deploy         # deploy to the roboRIO (robot network required)
```

Open the folder in VS Code with the WPILib extension installed. `.vscode/launch.json` has "WPILib Desktop Debug" and "WPILib roboRIO Debug" configurations.

## Season setup (do this once at kickoff)

This repo was scaffolded in December 2026 on the **2026** WPILib toolchain because the 2027 release does not exist yet. When WPILib 2027 ships in January:

1. Install WPILib 2027 from https://github.com/wpilibsuite/allwpilib/releases
2. In VS Code run **WPILib: Import a WPILib 2026 Gradle project** on this folder. It rewrites `build.gradle`, `settings.gradle`, and the Gradle wrapper for 2027 and leaves `src/` alone.
3. Re-add vendor libraries with **WPILib: Manage Vendor Libraries** once CTRE, REV, and PathPlanner publish their 2027 JSON files. Delete the 2026 files in `vendordeps/` that are replaced.
4. Confirm `.wpilib/wpilib_preferences.json` says `"projectYear": "2027"`.
5. Build and run the simulator.

## Where things live

- `src/main/java/frc/robot/` - robot code (`Config`, `Robot`, `RobotContainer`, `GameController`, `subsystems/`, `commands/`, `util/`, `testbots/`)
- `src/main/deploy/` - files copied to the roboRIO (PathPlanner paths go here)
- `claude-docs/` - session logs and guides written by and for the AI coding assistant, plus human-readable guides (PID tuning, radio)
- `.claude/`, `.mcp.json`, `.mcp-server/` - Claude Code hooks and MCP servers (see `.mcp-server/README.md`)
- `CLAUDE.md` - coding conventions and architecture. Read it before writing code, human or AI.

## Inherited from 2026

The build setup, Claude Code tooling, controller abstraction, `Config`/Preferences pattern, `Util`, `Trapezoid`, `CommandLogger`, `Field`, and the DigitBoard program picker all came from the [2026CompetitionRobot](https://github.com/Robohawk2022/2026CompetitionRobot) repo. Subsystems and commands were not carried over; the 2027 game needs new ones.
