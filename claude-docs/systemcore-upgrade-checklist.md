# SystemCore / WPILib 2027 Upgrade Checklist

Written 2026-12-08 from WPILib's 2027 changelog and removed-features pages and a scan of this repo.
**The source docs described the 2027 alpha**; re-read them when the release ships
(https://docs.wpilib.org/en/latest/docs/yearly-overview/yearly-changelog.html and `.../removed-features.html`)
and fix this file where they differ. Vendor libraries (CTRE, REV, PathPlanner, Limelight) were all alpha too.

## Done ahead of time (on 2026 tooling)

- [x] **All dashboard publishing goes through `frc.robot.util.Dash`.** SmartDashboard, Sendable and SendableChooser are
      removed in 2027 (replaced by Telemetry/Tunables APIs and a `Selectable` chooser). The 2027 port is a rewrite of
      `Dash.java`'s `Adapter`, not of the 15 files that publish. The pattern hook warns on direct `SmartDashboard` use.
      Left on purpose: `SendableChooser` in `DigitBoardProgramPicker` and `Field2d` in `SysIdTestbot`.
- [x] Testbots use constructors, not `robotInit()` (removed in 2027).
- [ ] `Preferences` (the package moves in 2027) is used in only two places: `Util.pref(...)` and `Preferences.removeAll()` in
      `RobotContainer`. Nothing to do now; fix both imports at upgrade time.

## What changes, and where it hits us

| Change in 2027 | Our code | Action |
|---|---|---|
| Java 25, Gradle 9.4.1 (we are on Java 17) | `build.gradle`; **`.devcontainer/devcontainer.json` (image, `java.import.gradle.java.home`), `.devcontainer/verify.sh` (`EXPECTED_JAVA_MAJOR`), `.github/workflows/build.yml` (JDK 17)** | The importer fixes `build.gradle` only. Update the other three by hand; check a Java 25 devcontainer image exists |
| `edu.wpi.first` → `org.wpilib` (new subpackages) | 33 files | VS Code importer; then fix leftovers; update examples in `.claude/skills/frc-patterns/` and hooks |
| `Preferences` moved packages | `Util.java`, `RobotContainer.java` (`Config.java` only mentions it in Javadoc) | import fix in both |
| `MathUtil.clamp` → `Math.clamp` | `Util.clampVolts`, `Util.applyClamp`, `TeleopInput` | replace |
| `robotInit()` removed; "Test" mode renamed "Utility" | `Robot.testInit/testPeriodic` | rename; Utility mode is also where `SysIdTestbot`-style work lives |
| Clock renamed (FPGA → monotonic); `RobotController.getTime` now integer **nanoseconds** | `Timer.getFPGATimestamp()` in `CommandLogger`, `LimelightSubsystem`, `LimelightSim` | check the replacement name and the units; seconds-based `Timer` use should be unaffected |
| AprilTag library moved to a vendordep; `AprilTagFields` is part of a `Fields` class | `Field.java`, `/field-setup` skill | rewrite the layout loading |
| Multiple CAN buses; CAN device classes take a `CANPort`; REV constructors take a bus | `PowerLog` (`getCANStatus`), `TunerConstants` (`new CANBus("")`), any REV hardware class | **regenerate `TunerConstants` with Tuner X**; adapt `PowerLog` rather than commenting it out |
| Removed hardware: relay, analog out, SPI (+ADIS IMUs), analog gyro, DMA, counter, interrupts, servo, ultrasonic, digital glitch filter | none found, **except the DigitBoard** | see below |
| **REV DigitBoard** (I2C on MXP, DIO 19/20, analog pot) | `DigitBoard`, `DigitBoardProgramPicker` | **Likely does not fit SystemCore (no MXP port): confirm with REV.** Fallback is the dashboard chooser the picker already uses in sim |
| `Command.schedule()` deprecated; Commands v3 added (optional); PIDCommand/ProfiledPIDCommand/TrapezoidProfileCommand removed | none used | stay on Commands v2 for 2027 |
| NetworkTables 3 removed | MCP server uses NT4 | recheck `pyntcore` version and the HALSim WebSocket port (3300) after the upgrade |
| Shuffleboard, SmartDashboard tools removed; Elastic/AdvantageScope kept | we use Elastic | none |
| PathPlanner lagging on 2027 | vendordep present, **no Java imports** | do not use it for 2027 unless it is ready; `/auto` defaults to drive-to-pose |
| `Rotation2d.getDegrees()/getRadians()` now return wrapped angles; `Translation2d.getAngle()` optional; `Pose2d.exp(Twist)` → `plus(Twist.exp())`; `MathUtil.interpolate` → `lerp` | not found in our code (checked `exp(` and `getAngle()`); `getDegrees()`/`getRadians()` appear 19 times in 9 files, mostly `SwerveToHeadingCommand` and `SwerveToPoseCommand`: re-read any heading math that assumed an unwrapped angle | review during the upgrade |
| Gamepad classes changed (face buttons renamed `faceUp/Down/Left/Right`) | `GameController` wraps controllers | check its base class after the upgrade |
| `gradle/deploy-gate.gradle` hooks deploy tasks | it matches any task whose name starts with `deploy` and contains `frcStaticFileDeploy`, so a SystemCore task may still match | after the upgrade run `./gradlew tasks --all`, confirm the SystemCore static-file deploy task name matches, and re-test `./gradlew writeDeployInfo` plus a dry-run deploy; its comments still say "roboRIO" |
| `Util.poseLoggingPrefix` is the literal NetworkTables path `"SmartDashboard/SwervePoses/"` | `Util.java` (publishes poses straight to NT, bypassing `Dash`) | it is only a table name, so it keeps working, but dashboard layouts and AdvantageScope views depend on it; decide whether to rename it |

## Added after the PracticeArm dry run

- `Dash.putSendable` is used by sim classes to publish `Mechanism2d` widgets. It is an escape hatch that
  needs a real 2027 replacement (or `Mechanism2d` publishing through the new telemetry API) before the upgrade.

## Unverified notes from the 2026-12-31 agent review (confirm against 2027 docs)

- `new SparkMax(canId, MotorType.kBrushless)` may take a CAN bus argument, which would change hardware constructors and the `RobotContainer`/testbot call sites.
- `Mechanism2d`, `MechanismRoot2d` and `MechanismLigament2d` (under `edu.wpi.first.wpilibj.smartdashboard`) may move or be renamed; they are used by sim hardware classes.
- `Util.applyClamp`/`MathUtil.clamp` call sites may change with a `Math.clamp` move.

## Order of operations at upgrade time

1. Branch `upgrade/2027`. Install WPILib 2027, run the VS Code **Import a WPILib 2026 Gradle project** on the folder.
2. Re-add `-Pheadless`, `-Probot`, and the deploy gate; update the devcontainer and CI to JDK 25 (table above).
3. Vendor libraries one at a time via **Manage Vendor Libraries**; regenerate `TunerConstants` in Tuner X; replace `LimelightHelpers.java` with the vendor's 2027 file (do not hand-merge).
4. Fix imports and the small renames in the table; rewrite `Dash.Adapter` for the new telemetry API.
5. `./gradlew build`, `./gradlew simulateJava`; compare the dashboard key list against the pre-upgrade list (the check used for the `Dash` change: subscribe to `/SmartDashboard/` and diff the topic names).
6. First boot of the SystemCore: flash the image, set the team number in its web page, update `claude-docs/radio-guide.md`, then deploy and drive the swerve on blocks first.
7. Update `CLAUDE.md`, the hooks, and the skills (`frc-patterns` examples, `/field-setup`, `/pit-check`, `/match-debug` thresholds) and log it.
