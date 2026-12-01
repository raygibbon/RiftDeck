package org.riftdeck.app;
import java.util.Arrays;
public final class TouchOptionsTest {
    public static void main(String[] args) {
        String[] actual = TouchOptions.arguments(-5, 250, 100, 9);
        String[] expected = {"+touch_opacity", "0.05", "+touch_size", "2.0", "+touch_sensitivity", "1.0", "+touch_visibility", "2"};
        if (!Arrays.equals(actual, expected)) throw new AssertionError(Arrays.toString(actual));
        System.out.println("PASS: bounded touch settings and tokenized arguments");
    }
}
