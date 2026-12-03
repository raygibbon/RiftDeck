package org.riftdeck.app;

import java.util.HashMap;
import java.util.Map;

public final class GamePackLibraryTest {
    public static void main(String[] args) {
        String a = "11111111-1111-1111-1111-111111111111", b = "22222222-2222-2222-2222-222222222222";
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("pack.ids.base", a + "\n" + b + "\n" + a + "\n../bad");
        prefs.put("pack.name.base." + a, "Horde");
        prefs.put("mods.base." + a, "first/a.pk3\nsecond/b.pk3");
        java.util.ArrayList<GamePackLibrary.Pack> packs = GamePackLibrary.forBase("base", prefs);
        if (packs.size() != 2 || !packs.get(0).id.equals(a) || !packs.get(0).name.equals("Horde") ||
            !packs.get(0).mods.equals(java.util.Arrays.asList("first/a.pk3", "second/b.pk3")))
            throw new AssertionError("pack identity, deduplication or load order changed");
        if (!GamePackLibrary.shown(0, true) || GamePackLibrary.shown(1, true) || GamePackLibrary.shown(2, false))
            throw new AssertionError("library filtering");
        if (GamePackLibrary.packSaveNamespace("base", packs.get(0).mods, a).equals(
            GamePackLibrary.packSaveNamespace("base", packs.get(0).mods, b)))
            throw new AssertionError("different pack IDs share saves");
        if (!GamePackLibrary.forBase("missing", prefs).isEmpty()) throw new AssertionError("unexpected pack");
        System.out.println("PASS: existing pack records, order, filtering and save isolation");
    }
}
