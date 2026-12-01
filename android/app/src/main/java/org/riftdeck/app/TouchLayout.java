package org.riftdeck.app;

/** Normalized centers shared by the launcher editor and native CVAR names. */
final class TouchLayout {
    static final String[] NAMES = {"move", "fire", "altfire", "use", "jump", "crouch", "prev", "next", "pause", "menu", "strafe"};
    static final String[] LABELS = {"MOVE", "FIRE", "ALT", "USE", "JUMP", "CROUCH", "PREV", "NEXT", "PAUSE", "MENU", "STRAFE"};
    static final int[] DEFAULT_X = {150, 880, 960, 700, 880, 780, 720, 810, 960, 960, 500};
    static final int[] DEFAULT_Y = {600, 680, 500, 680, 360, 500, 180, 180, 100, 230, 680};
    final int[] x = DEFAULT_X.clone(), y = DEFAULT_Y.clone();
    final int[] scale = new int[NAMES.length], opacity = new int[NAMES.length];
    TouchLayout() { java.util.Arrays.fill(scale, 100); java.util.Arrays.fill(opacity, 100); }
    static int clamp(int value) { return Math.max(0, Math.min(1000, value)); }
    String[] arguments() {
        String[] args = new String[NAMES.length * 8];
        for (int i = 0; i < NAMES.length; i++) {
            args[i * 8] = "+touch_" + NAMES[i] + "_x"; args[i * 8 + 1] = Float.toString(clamp(x[i]) / 1000f);
            args[i * 8 + 2] = "+touch_" + NAMES[i] + "_y"; args[i * 8 + 3] = Float.toString(clamp(y[i]) / 1000f);
            args[i * 8 + 4] = "+touch_" + NAMES[i] + "_scale"; args[i * 8 + 5] = Float.toString(Math.max(50, Math.min(200, scale[i])) / 100f);
            args[i * 8 + 6] = "+touch_" + NAMES[i] + "_opacity"; args[i * 8 + 7] = Float.toString(Math.max(5, Math.min(100, opacity[i])) / 100f);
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
