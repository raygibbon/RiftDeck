package org.riftdeck.app;

import android.content.ContentResolver;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.system.ErrnoException;
import android.system.Os;
import android.system.OsConstants;
import java.io.Closeable;
import java.io.File;
import java.io.FileDescriptor;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Owns seekable document descriptors and reopenable path aliases for one engine process. */
final class DocumentSession implements Closeable {
    private final ContentResolver resolver;
    private final File directory;
    private final List<ParcelFileDescriptor> descriptors = new ArrayList<>();
    private final List<File> aliases = new ArrayList<>();
    private final List<File> parents = new ArrayList<>();

    DocumentSession(ContentResolver resolver, File cache) throws IOException {
        this.resolver = resolver;
        File temp = File.createTempFile("documents-", ".session", cache);
        if (!temp.delete() || !temp.mkdir()) throw new IOException("Cannot create document session");
        directory = temp;
    }

    /** The returned alias contains no content and remains valid only until close(). */
    String open(Uri uri, String name) throws IOException {
        if (uri == null || !"content".equals(uri.getScheme())) throw new IOException("Expected a document URI");
        if (name == null || name.isEmpty() || name.equals(".") || name.equals("..") ||
            name.indexOf('/') >= 0 || name.indexOf('\\') >= 0 || name.indexOf('\0') >= 0)
            throw new IOException("Invalid document name");
        ParcelFileDescriptor pfd = resolver.openFileDescriptor(uri, "r");
        if (pfd == null) throw new IOException("Provider could not open " + name);
        File parent = new File(directory, Integer.toString(descriptors.size()));
        File alias = new File(parent, name);
        boolean success = false;
        try {
            if (!parent.mkdir()) throw new IOException("Cannot create document alias directory");
            String target = "/proc/self/fd/" + pfd.getFd();
            Os.symlink(target, alias.getAbsolutePath());
            // Reopening must work for UZDoom's independent archive readers. Test both
            // descriptors, not just the provider descriptor: pipes and providers that
            // cannot reopen through procfs are explicitly unsupported.
            FileDescriptor reopened = Os.open(alias.getAbsolutePath(), OsConstants.O_RDONLY | OsConstants.O_CLOEXEC, 0);
            try {
                long original = Os.lseek(pfd.getFileDescriptor(), 0, OsConstants.SEEK_CUR);
                Os.lseek(reopened, original == 0 ? 1 : 0, OsConstants.SEEK_SET);
                if (Os.lseek(pfd.getFileDescriptor(), 0, OsConstants.SEEK_CUR) != original)
                    throw new IOException("Provider cannot supply independent random-access readers: " + name);
                Os.lseek(reopened, 0, OsConstants.SEEK_SET);
            } finally { Os.close(reopened); }
            descriptors.add(pfd); aliases.add(alias); parents.add(parent);
            success = true;
            return alias.getAbsolutePath();
        } catch (ErrnoException e) {
            throw new IOException("Provider cannot supply reopenable seekable access: " + name, e);
        } finally {
            if (!success) { alias.delete(); parent.delete(); pfd.close(); }
        }
    }
    @Override public void close() throws IOException {
        IOException error = null;
        for (File alias : aliases) alias.delete();
        for (ParcelFileDescriptor pfd : descriptors) try { pfd.close(); } catch (IOException e) { if (error == null) error = e; }
        for (File parent : parents) parent.delete();
        directory.delete();
        aliases.clear(); descriptors.clear(); parents.clear();
        if (error != null) throw error;
    }
}
