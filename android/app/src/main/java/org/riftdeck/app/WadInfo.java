package org.riftdeck.app;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;

/** Structural WAD validation. UZDoom identifies games at launch. */
final class WadInfo {
    final String name;
    final long size;
    private WadInfo(String name, long size) { this.name = name; this.size = size; }
    private static long littleInt(RandomAccessFile f) throws IOException {
        return Integer.toUnsignedLong(Integer.reverseBytes(f.readInt()));
    }
    static WadInfo read(File file) throws IOException {
        long size = file.length();
        if (size < 12 || size > 0xffffffffL) throw new IOException("Invalid WAD file size");
        try (RandomAccessFile in = new RandomAccessFile(file, "r")) {
            byte[] magic = new byte[4]; in.readFully(magic);
            String signature = new String(magic, StandardCharsets.US_ASCII);
            if (!"IWAD".equals(signature) && !"PWAD".equals(signature))
                throw new IOException("Invalid WAD signature");
            long count = littleInt(in), directory = littleInt(in);
            if (count > 2000000 || directory > size || count > (size - directory) / 16)
                throw new IOException("WAD directory is outside the file");
            in.seek(directory);
            for (long i = 0; i < count; i++) {
                long offset = littleInt(in), length = littleInt(in);
                byte[] raw = new byte[8]; in.readFully(raw);
                if (offset > size || length > size - offset) throw new IOException("WAD lump is outside the file");
            }
        }
        return new WadInfo("Game (identified by UZDoom)", size);
    }
}
