package org.riftdeck.app;

/** Resolution policy shared by launcher profile selection and host tests. */
final class ControllerProfiles {
    static final int GLOBAL = 0, GAME = 1, PACK = 2;
    static int resolve(boolean hasPack, boolean packActive, boolean gameActive) {
        if (hasPack && packActive) return PACK;
        return gameActive ? GAME : GLOBAL;
    }
}
