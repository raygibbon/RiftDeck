package org.riftdeck.app;

public final class ControllerProfilesTest {
    public static void main(String[] args) {
        if (ControllerProfiles.resolve(false, false, false) != ControllerProfiles.GLOBAL ||
            ControllerProfiles.resolve(false, true, false) != ControllerProfiles.GLOBAL ||
            ControllerProfiles.resolve(false, false, true) != ControllerProfiles.GAME ||
            ControllerProfiles.resolve(true, false, false) != ControllerProfiles.GLOBAL ||
            ControllerProfiles.resolve(true, false, true) != ControllerProfiles.GAME ||
            ControllerProfiles.resolve(true, true, false) != ControllerProfiles.PACK ||
            ControllerProfiles.resolve(true, true, true) != ControllerProfiles.PACK)
            throw new AssertionError("profile precedence");
        System.out.println("PASS: controller profile precedence");
    }
}
