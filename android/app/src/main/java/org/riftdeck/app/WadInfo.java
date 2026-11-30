package org.riftdeck.app;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Conservative Doom-family identification using UZDoom's IWADINFO lump rules. */
final class WadInfo {
    final String name;
    final long size;
    private WadInfo(String name, long size) { this.name = name; this.size = size; }
    private static long littleInt(RandomAccessFile f) throws IOException {
        return Integer.toUnsignedLong(Integer.reverseBytes(f.readInt()));
    }
    private static boolean has(Set<String> lumps, String... names) {
        for (String n : names) if (!lumps.contains(n)) return false;
        return true;
    }
    static WadInfo read(File file) throws IOException {
        long size = file.length();
        if (size < 12 || size > 0xffffffffL) throw new IOException("Invalid WAD file size");
        Set<String> lumps = new HashSet<>();
        try (RandomAccessFile in = new RandomAccessFile(file, "r")) {
            byte[] magic = new byte[4]; in.readFully(magic);
            if (!"IWAD".equals(new String(magic, StandardCharsets.US_ASCII)))
                throw new IOException("Not an IWAD (PWADs belong in the mod library)");
            long count = littleInt(in), directory = littleInt(in);
            if (count == 0 || count > 2000000 || directory > size || count > (size - directory) / 16)
                throw new IOException("WAD directory is outside the file");
            in.seek(directory);
            for (long i = 0; i < count; i++) {
                long offset = littleInt(in), length = littleInt(in);
                byte[] raw = new byte[8]; in.readFully(raw);
                if (offset > size || length > size - offset) throw new IOException("WAD lump is outside the file");
                int end = 0; while (end < 8 && raw[end] != 0) end++;
                lumps.add(new String(raw, 0, end, StandardCharsets.US_ASCII).toUpperCase(Locale.ROOT));
            }
        }
        String name;
        if (has(lumps,"MAP01","FREEDM")) name = "FreeDM";
        else if (has(lumps,"MAP01","FREEDOOM")) name = "Freedoom: Phase 2";
        else if (has(lumps,"E1M1","E2M1","E3M1","FREEDOOM")) name = "Freedoom: Phase 1";
        else if (has(lumps,"E1M1","FREEDOOM")) name = "Freedoom: Demo";
        else if (has(lumps,"MAP01","REDTNT2")) name = "Final Doom: TNT";
        else if (has(lumps,"MAP01","CAMO1")) name = "Final Doom: Plutonia";
        else if (has(lumps,"MAP01")) name = "Doom II family";
        else if (has(lumps,"E1M1","E2M1","E3M1","E4M2")) name = "The Ultimate Doom family";
        else if (has(lumps,"E1M1","E2M1","E3M1")) name = "Doom registered family";
        else if (has(lumps,"E1M1")) name = "Doom shareware family";
        else throw new IOException("IWAD is not a supported Doom-family game");
        // This is a preliminary family check. UZDoom's complete IWADINFO rules decide at launch.
        return new WadInfo(name, size);
    }
}
