// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import edu.wpi.first.wpilibj.RobotBase;

/**
 * <p>Entry point for the robot program.</p>
 *
 * <p>By default this starts the competition {@link Robot}. To run a testbot in
 * simulation instead, pass {@code -Probot=XxxTestbot} to Gradle; build.gradle
 * turns that into a {@code ROBOT_CLASS} environment variable which is read
 * here. For example:</p>
 *
 * <pre>./gradlew simulateJava -Probot=ArmTestbot</pre>
 */
public final class Main {

    private Main() {}

    public static void main(String... args) {

        String robotClass = System.getenv("ROBOT_CLASS");
        if (robotClass == null || robotClass.isBlank()) {
            RobotBase.startRobot(Robot::new);
            return;
        }

        System.out.println(">>> Starting robot class " + robotClass);
        RobotBase.startRobot(() -> {
            try {
                return (RobotBase) Class.forName(robotClass)
                        .getDeclaredConstructor()
                        .newInstance();
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Could not start robot class " + robotClass, e);
            }
        });
    }
}
