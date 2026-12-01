package org.riftdeck.app;
import java.util.ArrayList;
import java.util.Arrays;

public final class ModSelectionTest {
    public static void main(String[] args) {
        ArrayList<String> ids = ModSelection.decode("");
        ModSelection.set(ids, "a/first mod.pk3", true);
        ModSelection.set(ids, "b/雪.wad", true);
        ModSelection.set(ids, "a/first mod.pk3", false);
        ModSelection.set(ids, "a/first mod.pk3", true);
        if (!ids.equals(Arrays.asList("b/雪.wad", "a/first mod.pk3"))) throw new AssertionError(ids);
        if (!ids.equals(ModSelection.decode(ModSelection.encode(ids)))) throw new AssertionError("order lost");
        if (!ModSelection.profileId("game", new ArrayList<>()).equals("game")) throw new AssertionError("base profile changed");
        String first = ModSelection.profileId("game", ids);
        ArrayList<String> reversed = new ArrayList<>(ids); java.util.Collections.reverse(reversed);
        if (first.equals(ModSelection.profileId("game", reversed))) throw new AssertionError("order shares profile");
        if (!first.equals(ModSelection.profileId("game", ModSelection.decode(ModSelection.encode(ids))))) throw new AssertionError("profile unstable");
        try { ModSelection.encode(Arrays.asList("bad\nentry")); throw new AssertionError("invalid id accepted"); }
        catch (IllegalArgumentException expected) { }
        System.out.println("PASS: mod selection ordering and persistence encoding");
    }
}
