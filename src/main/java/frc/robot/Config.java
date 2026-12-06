package frc.robot;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;

import static frc.robot.util.Util.pref;

/**
 * <p>Software-tunable values, backed by WPILib Preferences so they can be
 * changed from the dashboard at runtime and persist across restarts.</p>
 *
 * <p>Add one nested interface per subsystem. Only put values here that a
 * person might want to tune without redeploying: PID gains, speeds,
 * tolerances, feature flags. Hardware constants (CAN IDs, motor inversion,
 * current limits, gear ratios) do not belong here; see CLAUDE.md.</p>
 */
public interface Config {

//region Logging ---------------------------------------------------------------

    interface Logging {

        /** Master switch for all verbose logging (overrides individual settings when false) */
        BooleanSupplier verboseEnabled = pref("Logging/VerboseEnabled?", false);

        /** Log controller button presses and stick values */
        BooleanSupplier controllerLogging = pref("Logging/Controller?", false);

        /** Log command scheduling and lifecycle events */
        BooleanSupplier commandLogging = pref("Logging/Commands?", false);

        /** Log every command execute call (very verbose, use sparingly) */
        BooleanSupplier commandExecuteLogging = pref("Logging/CommandExecute?", false);

        /**
         * Check if a specific logging category is enabled.
         * Respects the master switch.
         */
        static boolean isEnabled(BooleanSupplier category) {
            return verboseEnabled.getAsBoolean() && category.getAsBoolean();
        }
    }

//endregion

//region Swerve (Teleop) -------------------------------------------------------

    /**
     * Driver input conditioning and speed limits. Used by
     * {@link GameController} and {@link frc.robot.util.TeleopInput} even
     * before a drivetrain exists, so this section is here from the start.
     */
    interface SwerveTeleop {

        /** Maximum speeds */
        DoubleSupplier maxTranslate = pref("SwerveTeleop/MaxTranslateFPS", 10.0);
        DoubleSupplier maxRotate = pref("SwerveTeleop/MaxRotateDPS", 160.0);
        DoubleSupplier maxOrbit = pref("SwerveTeleop/MaxOrbitFPS", 15.0);

        /** Speed mode factors (turbo/sniper) */
        DoubleSupplier sniperFactor = pref("SwerveTeleop/SniperFactor", 0.25);
        DoubleSupplier turboFactor = pref("SwerveTeleop/TurboFactor", 1.5);
        BooleanSupplier applySniperToRotation = pref("SwerveTeleop/SniperRotation?", true);

        /** Driver relative mode */
        BooleanSupplier driverRelative = pref("SwerveTeleop/DriverRelative?", true);

        /** Joystick deadband & exponent */
        DoubleSupplier deadband = pref("SwerveTeleop/Deadband", 0.1);
        DoubleSupplier exponent = pref("SwerveTeleop/Exponent", 2.0);

        /** Use XBox mapping (false = 8BitDo DirectInput mapping) */
        BooleanSupplier useXboxMapping = pref("SwerveTeleop/UseXboxMapping?", true);

    }

//endregion

//region Swerve (Auto) ---------------------------------------------------------

    /**
     * Limits and gains for the robot-driven swerve commands
     * ({@link frc.robot.commands.swerve.SwerveToPoseCommand},
     * {@link frc.robot.commands.swerve.SwerveToHeadingCommand}).
     */
    interface SwerveAuto {

        /** Maximum translation velocity in feet per second */
        DoubleSupplier maxTranslationVelocity = pref("SwerveAuto/MaxTranslationFPS", 7.0);

        /** Maximum translation acceleration in feet per second squared */
        DoubleSupplier maxTranslationAcceleration = pref("SwerveAuto/MaxTranslationFPSS", 7.0);

        /** Proportional gain for translation feedback (units: 1/sec) */
        DoubleSupplier translationKp = pref("SwerveAuto/TranslationKp", 1.0);

        /** Tolerance for position commands in feet */
        DoubleSupplier positionTolerance = pref("SwerveAuto/PositionToleranceFeet", 0.1);

        /** Maximum rotation velocity in degrees per second */
        DoubleSupplier maxRotationVelocity = pref("SwerveAuto/MaxRotationDPS", 360.0);

        /** Maximum rotation acceleration in degrees per second squared */
        DoubleSupplier maxRotationAcceleration = pref("SwerveAuto/MaxRotationDPSS", 720.0);

        /** Proportional gain for rotation feedback (units: 1/sec) */
        DoubleSupplier rotationKp = pref("SwerveAuto/RotationKp", 1.0);

        /** Tolerance for heading commands in degrees */
        DoubleSupplier headingTolerance = pref("SwerveAuto/HeadingToleranceDeg", 2.0);

    }

//endregion

//region Limelight -------------------------------------------------------------

    interface Limelight {

        /** Name of the Limelight in NetworkTables */
        String limelightName = "limelight";

        /** Master enable/disable for Limelight */
        BooleanSupplier enabled = pref("Limelight/Enabled?", true);

        /** "Close" range for pose confidence (in feet) */
        DoubleSupplier closeRange = pref("Limelight/CloseRange", 10.0);

        /** Maximum yaw rate for MegaTag2 estimates (degrees per second) */
        DoubleSupplier maxYawRate = pref("Limelight/MaxYawRate", 720.0);

        /** Maximum pose jump (vision corrections larger than this are rejected) */
        DoubleSupplier maxPoseJumpFeet = pref("Limelight/MaxPoseJumpFeet", 2.0);
    }

//endregion

//region Shared helpers --------------------------------------------------------

    /**
     * A bundle of PIDF gains under one Preferences path, for motors that run
     * closed-loop on the motor controller (SPARK, TalonFX).
     */
    class PIDFConfig {

        public final DoubleSupplier p;
        public final DoubleSupplier i;
        public final DoubleSupplier iz;
        public final DoubleSupplier d;
        public final DoubleSupplier v;

        public PIDFConfig(String name,
                          double defaultP,
                          double defaultI,
                          double defaultIZone,
                          double defaultD,
                          double defaultV) {
            p = pref(name+"/kP", defaultP);
            i = pref(name+"/kI", defaultI);
            iz = pref(name+"/kIZone", defaultIZone);
            d = pref(name+"/kD", defaultD);
            v = pref(name+"/kV", defaultV);
        }

    }

//endregion

//region Subsystems ------------------------------------------------------------

    // add one interface per subsystem as they are built, for example:
    //
    // interface Arm {
    //     PIDFConfig pid = new PIDFConfig("ArmSubsystem/Motor", 0.1, 0.0, 0.0, 0.01, 0.0);
    //     DoubleSupplier maxAngle = pref("Arm/MaxAngle", 90.0);
    //     BooleanSupplier enabled = pref("Arm/Enabled?", true);
    // }

//endregion

}
