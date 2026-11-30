package org.riftdeck.app;
final class NativeLaunch {
    static { System.loadLibrary("riftlaunch"); }
    static native String[] buildArgs(String iwad, String[] mods, String config, String saves);
}
