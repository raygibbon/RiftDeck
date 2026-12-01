package org.riftdeck.app;
import java.util.Arrays;

public final class NativeLaunchTest {
    public static void main(String[] args) {
        String[] expected = {"-iwad", "/games/雪 game.wad", "-config", "/cfg/one.ini",
            "-savedir", "/saves", "-file", "/mods/first file.pk3", "/mods/😀.wad"};
        String[] actual = NativeLaunch.buildArgs(expected[1], new String[]{expected[7], expected[8]}, expected[3], expected[5]);
        if (!Arrays.equals(expected, actual)) throw new AssertionError(Arrays.toString(actual));
        String[] patches = NativeLaunch.buildArgs("/game.wad", new String[]{"/mods/one.pk3", "/mods/two.BEX"}, "/cfg", "/saves");
        if (!Arrays.equals(patches, new String[]{"-iwad", "/game.wad", "-config", "/cfg", "-savedir", "/saves", "-file", "/mods/one.pk3", "-deh", "/mods/two.BEX"})) throw new AssertionError(Arrays.toString(patches));
        try { NativeLaunch.buildArgs("", new String[0], "/cfg", "/saves"); throw new AssertionError("empty IWAD accepted"); }
        catch (IllegalArgumentException expectedError) { }
        System.out.println("PASS: JNI ordered launch arguments and Unicode roundtrip");
    }
}
