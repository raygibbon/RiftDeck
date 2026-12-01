package org.riftdeck.app;

import android.content.ContentResolver;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.system.ErrnoException;
import android.system.Os;
import android.system.OsConstants;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/** Maps private, empty path markers to documents for one engine process. */
final class DocumentSession implements Closeable {
    private final ContentResolver resolver;
    private final File directory;
    private final HashMap<String, Uri> documents = new HashMap<>();
    private final List<File> markers = new ArrayList<>(), parents = new ArrayList<>();

    DocumentSession(ContentResolver resolver, File cache) throws IOException {
        this.resolver = resolver;
        File temp = File.createTempFile("documents-", ".session", cache);
        if (!temp.delete() || !temp.mkdir()) throw new IOException("Cannot create document session");
        directory = temp;
    }
    String open(Uri uri, String name) throws IOException {
        if (uri == null || !"content".equals(uri.getScheme())) throw new IOException("Expected a document URI");
        if (name == null || name.isEmpty() || name.equals(".") || name.equals("..") ||
            name.indexOf('/') >= 0 || name.indexOf('\\') >= 0 || name.indexOf('\0') >= 0)
            throw new IOException("Invalid document name");
        // Validate independently opened descriptors and fail early for streaming providers.
        try (ParcelFileDescriptor first = openSeekable(uri); ParcelFileDescriptor second = openSeekable(uri)) {
            try {
                long original = Os.lseek(first.getFileDescriptor(), 0, OsConstants.SEEK_CUR);
                Os.lseek(second.getFileDescriptor(), original == 0 ? 1 : 0, OsConstants.SEEK_SET);
                if (Os.lseek(first.getFileDescriptor(), 0, OsConstants.SEEK_CUR) != original)
                    throw new IOException("Provider cannot supply independent readers: " + name);
            } catch (ErrnoException e) { throw new IOException("Provider cannot seek: " + name, e); }
        }
        File parent = new File(directory, Integer.toString(markers.size()));
        File marker = new File(parent, name);
        if (!parent.mkdir()) throw new IOException("Cannot create document marker directory");
        if (!marker.createNewFile()) { parent.delete(); throw new IOException("Cannot create document marker"); }
        documents.put(marker.getAbsolutePath(), uri); markers.add(marker); parents.add(parent);
        return marker.getAbsolutePath();
    }
    private ParcelFileDescriptor openSeekable(Uri uri) throws IOException {
        ParcelFileDescriptor pfd = resolver.openFileDescriptor(uri, "r");
        if (pfd == null) throw new IOException("Provider could not open document");
        try { Os.lseek(pfd.getFileDescriptor(), 0, OsConstants.SEEK_CUR); return pfd; }
        catch (ErrnoException e) { pfd.close(); throw new IOException("Provider does not support seeking", e); }
    }
    /** -2 means an ordinary filesystem path; -1 means a registered document failed. */
    int openDescriptor(String path) {
        Uri uri = documents.get(path);
        if (uri == null) return -2;
        try { return openSeekable(uri).detachFd(); }
        catch (IOException | SecurityException e) { android.util.Log.e("Unbound", "Cannot reopen content document", e); return -1; }
    }
    @Override public void close() {
        documents.clear();
        for (File marker : markers) marker.delete();
        for (File parent : parents) parent.delete();
        directory.delete(); markers.clear(); parents.clear();
    }
}
