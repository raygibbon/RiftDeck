package org.riftdeck.app;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Read existing per-game pack records without altering or migrating them. */
final class GamePackLibrary {
    static final class Pack {
        final String base, id, name;
        final ArrayList<String> mods;
        Pack(String base, String id, String name, ArrayList<String> mods) {
            this.base = base; this.id = id; this.name = name; this.mods = mods;
        }
    }
    private GamePackLibrary() { }
    static boolean validId(String id) {
        return id != null && id.matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");
    }
    static ArrayList<Pack> forBase(String base, Map<String, ?> values) {
        ArrayList<Pack> packs = new ArrayList<>();
        Object encoded = values.get("pack.ids." + base);
        if (!(encoded instanceof String)) return packs;
        for (String id : ModSelection.decode((String)encoded)) {
            if (!validId(id)) continue;
            Object name = values.get("pack.name." + base + "." + id);
            Object mods = values.get("mods." + base + "." + id);
            packs.add(new Pack(base, id, name instanceof String && !((String)name).isEmpty() ? (String)name : "Unnamed pack",
                ModSelection.decode(mods instanceof String ? (String)mods : "")));
        }
        return packs;
    }
    static boolean shown(int filter, boolean pack) {
        return filter == 0 || (filter == 1 && !pack) || (filter == 2 && pack);
    }
    static String packSaveNamespace(String base, List<String> mods, String id) {
        return ModSelection.packProfileId(base, mods, id);
    }
}
