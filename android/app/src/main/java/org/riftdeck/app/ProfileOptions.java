package org.riftdeck.app;

/** Per-pack audio levels and frame cap translated to engine CVAR arguments. */
final class ProfileOptions {
    private static int clamp(int value) { return Math.max(0, Math.min(100, value)); }
    static String[] arguments(int master, int effects, int music, int frameCap) {
        int fps = frameCap == 1 ? 60 : frameCap == 2 ? 30 : 500;
        return new String[]{"+snd_mastervolume", Float.toString(clamp(master) / 100f),
            "+snd_sfxvolume", Float.toString(clamp(effects) / 100f),
            "+snd_musicvolume", Float.toString(clamp(music) / 100f),
            "+vid_maxfps", Integer.toString(fps)};
    }
}
