# Debugging and Hardware Ecosystem

## Debugging Tips

### Build Failures

```bash
./gradlew build --stacktrace  # Show full error trace
./gradlew clean build         # Clean rebuild
```

### Simulation Issues

- Check that `XxxHardwareSim` implements all `XxxHardware` methods
- Verify `Util.DT` is used for simulation updates
- Check dashboard for `currentMode` to see command state
- With the simulator running, the `frc-networktables` MCP server can read any NetworkTables value, drive the robot, and change robot mode (see `.mcp-server/README.md`)

### Runtime Issues

- Set `verboseLogging = true` in the subsystem (locally; commit it back as false)
- Check `currentMode` on dashboard to verify command execution
- Watch motor amps for stalls or unexpected loads
- Verify PID parameters in Preferences/NetworkTables
- Turn on `Logging/VerboseEnabled?` plus `Logging/Commands?` or `Logging/Controller?` in Preferences to see command and button activity in the console
- After a brownout, read the `.wpilog` (and `.hoot` if using CTRE) in AdvantageScope; `Robot` starts both logs at boot

---


## Hardware & Software Ecosystem

### Hardware

- **roboRIO**: Main controller (ARM Linux)
- **CAN bus**: Motor controllers, sensors communicate via CAN
- **NetworkTables**: Real-time data sharing with dashboard
- **Limelight**: AprilTag-based vision for pose estimation (used in 2026)
- **QuestNav**: Meta Quest headset for pose estimation (vendordep carried over, optional)
- **REV DigitBoard**: Hardware auto-program picker (driver in `util/`)
- **VH-109 radio**: See `claude-docs/radio-guide.md`

### Motor Controllers

- REV SparkMax/SparkFlex (NEO motors)
- CTRE TalonFX (Falcon / Kraken motors), used for swerve in 2026
- Both support onboard PID ("hardware PID")

### Dashboard Tools

- Elastic (real-time telemetry, what the drive team uses)
- AdvantageScope (log replay, pose visualization)
- Shuffleboard (WPILib standard)
