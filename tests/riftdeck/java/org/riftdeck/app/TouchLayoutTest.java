package org.riftdeck.app;
public final class TouchLayoutTest {
    public static void main(String[] args) {
        TouchLayout layout = new TouchLayout();
        String[] tokens = layout.arguments();
        int weapon = java.util.Arrays.asList(TouchLayout.NAMES).indexOf("next");
        if (weapon < 0 || java.util.Arrays.asList(TouchLayout.NAMES).contains("prev") ||
            !TouchLayout.LABELS[weapon].equals("WEAPON") || !tokens[weapon * 10].equals("+touch_next_x") ||
            !tokens[weapon * 10 + 8].equals("+touch_next_enabled")) throw new AssertionError("single weapon control and existing profile keys");
        if (tokens.length != 110 || !tokens[0].equals("+touch_move_x") || !tokens[1].equals("0.15") ||
            !tokens[82].equals("+touch_menu_y") || !tokens[92].equals("+touch_strafe_y") || !tokens[100].equals("+touch_visibility_x") || !tokens[4].equals("+touch_move_scale")) throw new AssertionError("layout tokens");
        if (layout.canPlace(0, layout.x[1], layout.y[1])) throw new AssertionError("overlap accepted");
        layout.x[0] = -200; layout.y[0] = 1200;
        if (!layout.arguments()[1].equals("0.0") || !layout.arguments()[3].equals("1.0")) throw new AssertionError("bounds");
        layout.scale[0] = 500; layout.opacity[0] = 0;
        if (!layout.arguments()[5].equals("2.0") || !layout.arguments()[7].equals("0.05")) throw new AssertionError("style bounds");
        layout.enabled[0] = false; if (!layout.arguments()[9].equals("false")) throw new AssertionError("enabled flag");
        layout.reset(0); if (layout.x[0] != TouchLayout.DEFAULT_X[0] || layout.opacity[0] != 100 || !layout.enabled[0]) throw new AssertionError("individual reset");
        layout.x[1] = 0; layout.enabled[1] = false; layout.resetAll();
        if (layout.x[1] != TouchLayout.DEFAULT_X[1] || !layout.enabled[1]) throw new AssertionError("full reset");
        System.out.println("PASS: touch layout bounds, overlap and argument names");
    }
}
