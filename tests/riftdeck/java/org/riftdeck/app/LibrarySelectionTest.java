package org.riftdeck.app;

import java.util.Arrays;
import java.util.Collections;

public final class LibrarySelectionTest {
    public static void main(String[] args) {
        String a = "hash-a/doom.wad", b = "hash-b/doom2.wad";
        if (!b.equals(LibrarySelection.reconcile(b, Arrays.asList(a, b)))) throw new AssertionError("lost selection");
        if (!b.equals(LibrarySelection.reconcile(b, Arrays.asList(b, a)))) throw new AssertionError("reordered selection");
        if (!a.equals(LibrarySelection.reconcile(b, Arrays.asList(a)))) throw new AssertionError("missing selection fallback");
        if (LibrarySelection.reconcile(a, Collections.emptyList()) != null) throw new AssertionError("empty library");
        System.out.println("PASS: stable library selection");
    }
}
