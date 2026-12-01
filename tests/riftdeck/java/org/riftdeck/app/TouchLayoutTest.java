package org.riftdeck.app;
public final class TouchLayoutTest {
    public static void main(String[] args) {
        TouchLayout layout = new TouchLayout();
        String[] tokens = layout.arguments();
        if (tokens.length != 44 || !tokens[0].equals("+touch_move_x") || !tokens[1].equals("0.15") ||
            !tokens[38].equals("+touch_menu_y") || !tokens[42].equals("+touch_strafe_y")) throw new AssertionError("layout tokens");
        if (layout.canPlace(0, layout.x[1], layout.y[1])) throw new AssertionError("overlap accepted");
        layout.x[0] = -200; layout.y[0] = 1200;
        if (!layout.arguments()[1].equals("0.0") || !layout.arguments()[3].equals("1.0")) throw new AssertionError("bounds");
        System.out.println("PASS: touch layout bounds, overlap and argument names");
    }
}
