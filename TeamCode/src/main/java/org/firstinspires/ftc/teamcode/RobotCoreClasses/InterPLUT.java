package org.firstinspires.ftc.teamcode.RobotCoreClasses;

import java.util.TreeMap;

/**
 * InterPLUT (Interpolated Lookup Table)
 *
 * Utility class for FTC teams to map key-value pairs (e.g. distance -> shooter velocity/hood position)
 * and perform automatic linear interpolation for any queried key.
 */
public class InterPLUT {
    private final TreeMap<Double, Double> table = new TreeMap<>();

    public InterPLUT() {
    }

    /**
     * Adds a key-value pair to the lookup table.
     *
     * @param x Key (e.g. Distance in inches)
     * @param y Value (e.g. Target Velocity in RPM or Hood Servo Position)
     * @return this InterPLUT instance for builder-style chaining
     */
    public InterPLUT add(double x, double y) {
        table.put(x, y);
        return this;
    }

    /**
     * Retrieves the linearly interpolated value for key x.
     * Clamps to the minimum/maximum bounds if x is out of range.
     *
     * @param x Target key (e.g. current distance)
     * @return Interpolated target value
     */
    public double get(double x) {
        if (table.isEmpty()) return 0.0;

        if (table.containsKey(x)) {
            Double val = table.get(x);
            return val != null ? val : 0.0;
        }

        Double floorKey = table.floorKey(x);
        Double ceilingKey = table.ceilingKey(x);

        // Lower bound clamping
        if (floorKey == null) {
            Double firstVal = table.get(ceilingKey);
            return firstVal != null ? firstVal : 0.0;
        }

        // Upper bound clamping
        if (ceilingKey == null) {
            Double lastVal = table.get(floorKey);
            return lastVal != null ? lastVal : 0.0;
        }

        Double y1 = table.get(floorKey);
        Double y2 = table.get(ceilingKey);

        if (y1 == null || y2 == null) return 0.0;

        double span = ceilingKey - floorKey;
        if (span <= 0.0) return y1;

        double ratio = (x - floorKey) / span;
        return y1 + ratio * (y2 - y1);
    }

    /**
     * Clears all entries in the lookup table.
     */
    public void clear() {
        table.clear();
    }

    /**
     * Returns the number of points in the table.
     */
    public int size() {
        return table.size();
    }
}
