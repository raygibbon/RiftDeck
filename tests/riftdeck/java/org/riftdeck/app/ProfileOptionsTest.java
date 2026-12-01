package org.riftdeck.app;
import java.util.Arrays;
public final class ProfileOptionsTest {
    public static void main(String[] args) {
        String[] actual = ProfileOptions.arguments(-5, 200, 75, 1);
        String[] expected = {"+snd_mastervolume", "0.0", "+snd_sfxvolume", "1.0", "+snd_musicvolume", "0.75", "+vid_maxfps", "60"};
        if (!Arrays.equals(actual, expected)) throw new AssertionError(Arrays.toString(actual));
        if (!ProfileOptions.arguments(50, 100, 100, 9)[7].equals("500")) throw new AssertionError("default frame cap");
        System.out.println("PASS: bounded profile audio and frame-cap arguments");
    }
}
