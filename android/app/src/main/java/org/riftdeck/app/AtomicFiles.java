package org.riftdeck.app;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/** Stage replacement in the destination directory, then atomically rename it. */
final class AtomicFiles {
    static void copy(InputStream in, File target) throws IOException {
        File parent = target.getAbsoluteFile().getParentFile();
        if (parent == null || !parent.isDirectory()) throw new IOException("Destination directory is unavailable");
        File temp = File.createTempFile(".riftdeck-", ".tmp", parent);
        try {
            try (FileOutputStream out = new FileOutputStream(temp)) {
                byte[] buffer = new byte[65536]; int n;
                while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
                out.getFD().sync();
            }
            if (!temp.renameTo(target)) throw new IOException("Cannot replace " + target.getName());
        } finally {
            if (temp.exists()) temp.delete();
        }
    }
}
