package org.riftdeck.app;

/** Normalized centers shared by the launcher editor and native CVAR names. */
final class TouchLayout {
    static final String[] NAMES = {"move", "fire", "altfire", "use", "jump", "crouch", "prev", "next", "pause", "menu", "strafe"};
    static final String[] LABELS = {"MOVE", "FIRE", "ALT", "USE", "JUMP", "CROUCH", "PREV", "NEXT", "PAUSE", "MENU", "STRAFE"};
    static final int[] DEFAULT_X = {150, 880, 960, 700, 880, 780, 240, 340, 960, 960, 560};
    static final int[] DEFAULT_Y = {640, 820, 640, 880, 500, 640, 880, 880, 120, 260, 880};
    final int[] x = DEFAULT_X.clone(), y = DEFAULT_Y.clone();
    static int clamp(int value) { return Math.max(0, Math.min(1000, value)); }
    String[] arguments() {
        String[] args = new String[NAMES.length * 4];
        for (int i = 0; i < NAMES.length; i++) {
            args[i * 4] = "+touch_" + NAMES[i] + "_x"; args[i * 4 + 1] = Float.toString(clamp(x[i]) / 1000f);
            args[i * 4 + 2] = "+touch_" + NAMES[i] + "_y"; args[i * 4 + 3] = Float.toString(clamp(y[i]) / 1000f);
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
