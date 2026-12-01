package org.riftdeck.app;
public final class TouchLayoutTest {
    public static void main(String[] args) {
        TouchLayout layout = new TouchLayout();
        String[] tokens = layout.arguments();
        if (tokens.length != 88 || !tokens[0].equals("+touch_move_x") || !tokens[1].equals("0.15") ||
            !tokens[74].equals("+touch_menu_y") || !tokens[82].equals("+touch_strafe_y") || !tokens[4].equals("+touch_move_scale")) throw new AssertionError("layout tokens");
        if (layout.canPlace(0, layout.x[1], layout.y[1])) throw new AssertionError("overlap accepted");
        layout.x[0] = -200; layout.y[0] = 1200;
        if (!layout.arguments()[1].equals("0.0") || !layout.arguments()[3].equals("1.0")) throw new AssertionError("bounds");
        layout.scale[0] = 500; layout.opacity[0] = 0;
        if (!layout.arguments()[5].equals("2.0") || !layout.arguments()[7].equals("0.05")) throw new AssertionError("style bounds");
        System.out.println("PASS: touch layout bounds, overlap and argument names");
    }
}
