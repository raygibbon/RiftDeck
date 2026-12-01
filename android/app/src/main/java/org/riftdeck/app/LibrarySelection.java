package org.riftdeck.app;

import java.util.List;

/** Keeps an existing selection across reordering; falls back only when it disappears. */
final class LibrarySelection {
    private LibrarySelection() { }
    static String reconcile(String current, List<String> available) {
        if (current != null && available.contains(current)) return current;
        return available.isEmpty() ? null : available.get(0);
    }
}
