// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import edu.wpi.first.wpilibj.Preferences;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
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

    public RobotContainer() {

        if (RESET_PREFS) {
            Preferences.removeAll();
        }

        driver = new GameController(0);
        CommandLogger.addController("Driver", driver);

        // TODO create subsystems here, choosing simulated or real hardware with
        // RobotBase.isSimulation(), and set their default commands. For example:
        //
        //   arm = new ArmSubsystem(RobotBase.isSimulation()
        //           ? new ArmHardwareSim()
        //           : new ArmHardwareRev(ARM_CAN_ID));
        //   arm.setDefaultCommand(arm.idleCommand());

        configureBindings();
    }

    /**
     * @return the command to run during the autonomous period (null for none)
     */
    public Command getAutonomousCommand() {
        return Commands.print("no autonomous command configured yet");
    }

    private void configureBindings() {
        // TODO bind driver controls, e.g.
        //   driver.a().whileTrue(arm.presetCommand(ArmPreset.HIGH));
    }
}
