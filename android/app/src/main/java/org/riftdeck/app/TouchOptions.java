package org.riftdeck.app;

/** Numeric launcher settings translated to individual engine arguments. */
final class TouchOptions {
    private static int clamp(int value, int low, int high) { return Math.max(low, Math.min(high, value)); }
    static String[] arguments(int opacity, int size, int sensitivity, int visibility) {
        return new String[]{"+touch_opacity", Float.toString(clamp(opacity, 5, 100) / 100f),
            "+touch_size", Float.toString(clamp(size, 50, 200) / 100f),
            "+touch_sensitivity", Float.toString(clamp(sensitivity, 5, 400) / 100f),
            "+touch_visibility", Integer.toString(clamp(visibility, 0, 2))};
    }
}
