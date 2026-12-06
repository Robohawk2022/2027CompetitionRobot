// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import edu.wpi.first.cameraserver.CameraServer;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.wpilibj.Preferences;
import edu.wpi.first.wpilibj.RobotBase;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import frc.robot.subsystems.limelight.LimelightSubsystem;
import frc.robot.subsystems.swerve.SwerveSubsystem;
import frc.robot.subsystems.swerve.TunerConstants;
import frc.robot.util.CommandLogger;

/**
 * <p>Wiring for the competition robot: creates the controllers and subsystems,
 * picks real or simulated hardware, and binds controls to commands.</p>
 *
 * <p>CAN and PWM IDs for the competition robot are constants in this class.
 * Software-tunable values go in {@link Config}; hardware constants (motor
 * inversion, current limits, gear ratios) go in the hardware class. See
 * CLAUDE.md for the full set of conventions.</p>
 */
public class RobotContainer {

    // flip this to reset all preferences once the robot starts up
    public static boolean RESET_PREFS = false;

//region Hardware IDs ----------------------------------------------------------

    // public static final int EXAMPLE_CAN_ID = 10;
    // public static final int EXAMPLE_PWM_PORT = 0;

//endregion

    public final GameController driver;
    public final SwerveSubsystem swerve;
    public final LimelightSubsystem limelight;

    public RobotContainer() {

        if (RESET_PREFS) {
            Preferences.removeAll();
        }

        driver = new GameController(0);
        CommandLogger.addController("Driver", driver);

        // swerve drive (default command is driving in teleop mode). the CTRE
        // drivetrain handles sim vs real hardware itself; CAN IDs and module
        // geometry come from TunerConstants and SwerveHardwareConfig
        swerve = new SwerveSubsystem(TunerConstants.createDrivetrain());
        swerve.setDefaultCommand(swerve.teleopCommand(driver));

        // limelight feeds vision pose estimates into the swerve odometry
        limelight = new LimelightSubsystem(swerve);

        // TODO create game-specific subsystems here, choosing simulated or real
        // hardware with RobotBase.isSimulation(), and set their default commands:
        //
        //   arm = new ArmSubsystem(RobotBase.isSimulation()
        //           ? new ArmHardwareSim()
        //           : new ArmHardwareRev(ARM_CAN_ID));
        //   arm.setDefaultCommand(arm.idleCommand());

        if (!RobotBase.isSimulation()) {
            CameraServer.startAutomaticCapture();
        }

        configureBindings();
    }

    /**
     * @return the command to run during the autonomous period (null for none)
     */
    public Command getAutonomousCommand() {
        return Commands.print("no autonomous command configured yet");
    }

    private void configureBindings() {

        // sticks drive; left/right bumpers are sniper/turbo (see TeleopInput)

        // start turns the robot to face the driver
        driver.start().whileTrue(swerve.driveToHeadingCommand(Rotation2d.k180deg));

        // d-pad resets pose: up zeroes it, down snaps to the vision estimate
        driver.povUp().onTrue(swerve.zeroPoseCommand());
        driver.povDown().onTrue(limelight.resetPoseFromVisionCommand());

        // TODO bind game-specific controls, e.g.
        //   driver.a().whileTrue(arm.presetCommand(ArmPreset.HIGH));
    }
}
