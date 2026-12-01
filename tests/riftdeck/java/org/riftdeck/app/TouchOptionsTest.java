package org.riftdeck.app;
import java.util.Arrays;
public final class TouchOptionsTest {
    public static void main(String[] args) {
        String[] actual = TouchOptions.arguments(-5, 250, 100, 9, 8, 500, -1, 100, 80, 95);
        String[] expected = {"+touch_opacity", "0.05", "+touch_size", "2.0", "+touch_sensitivity", "1.0", "+touch_visibility", "2", "+touch_move_mode", "1", "+touch_turn_speed", "4.0", "+touch_deadzone", "0.0", "+touch_move_sensitivity", "1.0", "+touch_run_on", "0.8", "+touch_run_off", "0.8"};
        if (!Arrays.equals(actual, expected)) throw new AssertionError(Arrays.toString(actual));
        System.out.println("PASS: bounded touch settings and tokenized arguments");
    }
}
