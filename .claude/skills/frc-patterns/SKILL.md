---
name: frc-patterns
description: Team 3373 code templates and conventions for robot code - subsystem/hardware/sim templates, command factories and composition, trigger bindings, autos, RobotContainer wiring, dashboard telemetry, testbots, Util/Field/Trapezoid helpers, debugging. Load before writing or reviewing any Java under src/main/java.
---

# FRC Code Patterns (Team 3373)

The rules live in `CLAUDE.md`. This skill holds the worked examples. Read only the file you need:

| You are about to... | Read |
|---|---|
| Design a subsystem, add Config values, convert units, check naming/style | [architecture.md](architecture.md) |
| Write `XxxSubsystem`, `XxxHardware`, `XxxHardwareSim` | [subsystems.md](subsystems.md) |
| Write command factories or command classes, compose commands, bind triggers, write an auto, wire `RobotContainer` | [commands.md](commands.md) |
| Publish dashboard values or write a testbot | [dashboard-and-testbots.md](dashboard-and-testbots.md) |
| Use `Util`, `Field`, `Trapezoid`, `TeleopInput`, `CommandLogger`, `PowerLog`, `DigitBoard` | [utilities.md](utilities.md) |
| Debug a build, sim or on-robot problem | [debugging.md](debugging.md) |

## 2027 caveat

Examples were written against WPILib 2026 (`edu.wpi.first.*`, roboRIO). After the 2027 upgrade the
packages are `org.wpilib.*` and the controller is SystemCore; translate imports and check that any
hardware feature you use (SPI, relays, analog gyro, counters, interrupts were removed) still exists.
If the code in `src/` and these examples disagree, **the code in `src/` wins**; then fix the example.
