package frc.robot.util;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

import edu.wpi.first.util.sendable.Sendable;
import edu.wpi.first.util.sendable.SendableBuilder;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;

/**
 * <p>The one place robot code talks to the dashboard.</p>
 *
 * <p>WPILib 2027 removes {@code SmartDashboard}, {@code Sendable}, and
 * {@code SendableChooser} in favor of new Telemetry and Tunables APIs. Everything
 * in this codebase publishes through this class (and its own small {@link Builder}),
 * so the 2027 migration is a rewrite of this file, not of every subsystem. Do not
 * call {@code SmartDashboard} from anywhere else (the pattern hook warns about it).</p>
 *
 * <p>Keys follow the {@code CategoryQualifier} convention from CLAUDE.md
 * ({@code AngleCurrent}, {@code AngleGoal}) so related values sort together.</p>
 */
public final class Dash {

    private Dash() {
    }

    /**
     * The values a table can publish. Deliberately small: add a method here (and
     * to {@link #putData}) only when a real need shows up.
     */
    public interface Builder {

        /** Publishes a read-only number */
        void addDouble(String key, DoubleSupplier getter);

        /** Publishes a read-only integer */
        void addInteger(String key, LongSupplier getter);

        /** Publishes a read-only boolean */
        void addBoolean(String key, BooleanSupplier getter);

        /** Publishes a read-only string */
        void addString(String key, Supplier<String> getter);

        /**
         * Publishes a boolean the dashboard can also write (a button or toggle)
         * @param key the key
         * @param getter the current value
         * @param setter called when the dashboard writes a value
         */
        void addBooleanSettable(String key, BooleanSupplier getter, Consumer<Boolean> setter);
    }

    /**
     * Publishes a table of values that are read live from the suppliers.
     * @param name the table name (usually {@code getName()} of a subsystem)
     * @param init adds the values to the table
     */
    public static void putData(String name, Consumer<Builder> init) {
        Objects.requireNonNull(init);
        SmartDashboard.putData(name, (Sendable) sb -> init.accept(new Adapter(sb)));
    }

    /**
     * Publishes something WPILib already knows how to draw (a {@code Field2d}, for
     * example). This is an escape hatch that will need a real replacement in 2027.
     * @param name the key
     * @param sendable the object to publish
     */
    public static void putSendable(String name, Sendable sendable) {
        SmartDashboard.putData(name, sendable);
    }

    /** Publishes a single number */
    public static void putNumber(String key, double value) {
        SmartDashboard.putNumber(key, value);
    }

    /** Publishes a single string */
    public static void putString(String key, String value) {
        SmartDashboard.putString(key, value);
    }

    /** Publishes a single boolean */
    public static void putBoolean(String key, boolean value) {
        SmartDashboard.putBoolean(key, value);
    }

//region Implementation --------------------------------------------------------

    /** Adapts {@link Builder} to the 2026 {@link SendableBuilder}; replaced in 2027 */
    private record Adapter(SendableBuilder sb) implements Builder {

        @Override
        public void addDouble(String key, DoubleSupplier getter) {
            sb.addDoubleProperty(key, getter, null);
        }

        @Override
        public void addInteger(String key, LongSupplier getter) {
            sb.addIntegerProperty(key, getter, null);
        }

        @Override
        public void addBoolean(String key, BooleanSupplier getter) {
            sb.addBooleanProperty(key, getter, null);
        }

        @Override
        public void addString(String key, Supplier<String> getter) {
            sb.addStringProperty(key, getter, null);
        }

        @Override
        public void addBooleanSettable(String key, BooleanSupplier getter, Consumer<Boolean> setter) {
            sb.addBooleanProperty(key, getter, setter::accept);
        }
    }

//endregion
}
