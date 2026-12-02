package org.riftdeck.app;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;

public final class LibrarySelectionTest {
    public static void main(String[] args) {
        String a = "hash-a/doom.wad", b = "hash-b/doom2.wad";
        if (!b.equals(LibrarySelection.reconcile(b, Arrays.asList(a, b)))) throw new AssertionError("lost selection");
        if (!b.equals(LibrarySelection.reconcile(b, Arrays.asList(b, a)))) throw new AssertionError("reordered selection");
        if (!a.equals(LibrarySelection.reconcile(b, Arrays.asList(a)))) throw new AssertionError("missing selection fallback");
        if (LibrarySelection.reconcile(a, Collections.emptyList()) != null) throw new AssertionError("empty library");
        String stable = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
        if (!stable.equals(LibrarySelection.reconcile(stable + "/old-name.wad", Arrays.asList(stable)))) throw new AssertionError("legacy selection not migrated");
        if (!stable.equals(LibrarySelection.reconcile(stable, Arrays.asList(stable)))) throw new AssertionError("renamed game lost selection");
        ManagedGames.Game missing = new ManagedGames.Game(new File("doom.wad"), WadInfo.reference(128),
            "legacy-document-id", null, "content://provider/document/missing", false);
        ManagedGames.Game local = new ManagedGames.Game(new File("doom.wad"), WadInfo.reference(128),
            stable, stable, null, true);
        if (!LibrarySelection.availableGames(Arrays.asList(missing, local)).equals(Arrays.asList(local)))
            throw new AssertionError("unavailable legacy reference remained playable beside available content");
        if (!LibrarySelection.availableGames(Collections.singletonList(missing)).isEmpty())
            throw new AssertionError("unavailable content remained in the playable library");
        System.out.println("PASS: stable library selection");
    }
}
