package frc.robot.util;

import java.io.File;
import java.io.FileReader;
import java.io.Reader;
import java.util.Properties;

import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.Filesystem;
import edu.wpi.first.wpilibj.RobotBase;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;

/**
 * <p>Reports which commit is running on the robot, read from the
 * {@code deploy-info.properties} file that {@code gradle/deploy-gate.gradle} writes on
 * every deploy.</p>
 *
 * <p>Publishes {@code DeployInfo/*} to the dashboard. After a pit deploy (unreviewed
 * commits deployed with no internet at a competition), it also sends a warning to the
 * Driver Station on every boot, so the drive team knows and the commits get a pull
 * request.</p>
 */
public final class DeployInfo {

    static final String FILE_NAME = "deploy-info.properties";

    private DeployInfo() { }

    /** Reads the deploy info file and publishes it; never throws, so it can't stop the robot from starting */
    public static void report() {
        if (RobotBase.isSimulation()) {
            SmartDashboard.putString("DeployInfo/Commit", "simulation");
            SmartDashboard.putBoolean("DeployInfo/PitDeploy?", false);
            return;
        }

        try {
            File file = new File(Filesystem.getDeployDirectory(), FILE_NAME);
            if (!file.exists()) {
                // deployed by a build without the deploy gate (e.g. before it existed)
                publish("unknown", "unknown", "unknown", "unknown", false);
                DriverStation.reportWarning("DeployInfo: no " + FILE_NAME + " on the robot; "
                        + "this code was not deployed through the deploy gate", false);
                return;
            }

            Properties info = new Properties();
            try (Reader reader = new FileReader(file)) {
                info.load(reader);
            }

            String commit = info.getProperty("commit", "unknown");
            boolean pit = "pit".equals(info.getProperty("mode"));

            publish(commit.length() > 8 ? commit.substring(0, 8) : commit,
                    info.getProperty("branch", "unknown"),
                    info.getProperty("deployedBy", "unknown"),
                    info.getProperty("deployedAt", "unknown"),
                    pit);

            Util.log("Running commit %s from %s, deployed by %s at %s%s",
                    commit, info.getProperty("branch"), info.getProperty("deployedBy"),
                    info.getProperty("deployedAt"), pit ? " (PIT DEPLOY)" : "");

            if (pit) {
                DriverStation.reportWarning("PIT DEPLOY: code not yet reviewed on GitHub is on the robot ("
                        + info.getProperty("pitTag", "") + ", reason: " + info.getProperty("pitReason", "")
                        + ", reviewer: " + info.getProperty("pitReviewer", "")
                        + "). Open a pull request for it when you have internet.", false);
            }
        } catch (Exception e) {
            // a missing or garbled file must never keep the robot from starting
            publish("unreadable", "unknown", "unknown", "unknown", false);
            DriverStation.reportWarning("DeployInfo: could not read " + FILE_NAME + ": " + e, false);
        }
    }

    private static void publish(String commit, String branch, String deployedBy, String deployedAt, boolean pit) {
        SmartDashboard.putString("DeployInfo/Commit", commit);
        SmartDashboard.putString("DeployInfo/Branch", branch);
        SmartDashboard.putString("DeployInfo/DeployedBy", deployedBy);
        SmartDashboard.putString("DeployInfo/DeployedAt", deployedAt);
        SmartDashboard.putBoolean("DeployInfo/PitDeploy?", pit);
    }
}
