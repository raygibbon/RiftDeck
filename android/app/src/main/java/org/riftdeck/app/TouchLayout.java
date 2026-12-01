package org.riftdeck.app;

/** Normalized centers shared by the launcher editor and native CVAR names. */
final class TouchLayout {
    static final String[] NAMES = {"move", "fire", "altfire", "use", "jump", "crouch", "prev", "next", "pause", "menu", "strafe", "visibility"};
    static final String[] LABELS = {"MOVE", "FIRE", "ALT", "USE", "JUMP", "CROUCH", "PREV", "NEXT", "PAUSE", "MENU", "STRAFE", "VISIBILITY"};
    static final int[] DEFAULT_X = {150, 880, 960, 700, 880, 780, 720, 810, 960, 960, 150, 500};
    static final int[] DEFAULT_Y = {600, 680, 500, 680, 360, 500, 180, 180, 100, 230, 370, 100};
    final int[] x = DEFAULT_X.clone(), y = DEFAULT_Y.clone();
    final int[] scale = new int[NAMES.length], opacity = new int[NAMES.length];
    final boolean[] enabled = new boolean[NAMES.length];
    TouchLayout() { java.util.Arrays.fill(scale, 100); java.util.Arrays.fill(opacity, 100); java.util.Arrays.fill(enabled, true); }
    void reset(int i) { x[i] = DEFAULT_X[i]; y[i] = DEFAULT_Y[i]; scale[i] = opacity[i] = 100; enabled[i] = true; }
    void resetAll() { for (int i = 0; i < NAMES.length; i++) reset(i); }
    static int clamp(int value) { return Math.max(0, Math.min(1000, value)); }
    String[] arguments() {
        String[] args = new String[NAMES.length * 10];
        for (int i = 0; i < NAMES.length; i++) {
            args[i * 10] = "+touch_" + NAMES[i] + "_x"; args[i * 10 + 1] = Float.toString(clamp(x[i]) / 1000f);
            args[i * 10 + 2] = "+touch_" + NAMES[i] + "_y"; args[i * 10 + 3] = Float.toString(clamp(y[i]) / 1000f);
            args[i * 10 + 4] = "+touch_" + NAMES[i] + "_scale"; args[i * 10 + 5] = Float.toString(Math.max(50, Math.min(200, scale[i])) / 100f);
            args[i * 10 + 6] = "+touch_" + NAMES[i] + "_opacity"; args[i * 10 + 7] = Float.toString(Math.max(5, Math.min(100, opacity[i])) / 100f);
            args[i * 10 + 8] = "+touch_" + NAMES[i] + "_enabled"; args[i * 10 + 9] = enabled[i] ? "true" : "false";
        }
        return args;
    }
    boolean canPlace(int selected, int newX, int newY) {
        for (int i = 0; i < NAMES.length; i++) if (i != selected) {
            long dx = (long)clamp(newX) - x[i], dy = (long)clamp(newY) - y[i];
            if (dx * dx + dy * dy < 2500) return false;
        }
        return true;
    }
}
