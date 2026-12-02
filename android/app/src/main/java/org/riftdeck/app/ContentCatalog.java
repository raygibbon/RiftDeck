package org.riftdeck.app;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;
import android.os.CancellationSignal;
import android.os.OperationCanceledException;
import android.provider.DocumentsContract;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Locale;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Persistent SAF references. No document bytes are read or copied during a scan. */
final class ContentCatalog extends SQLiteOpenHelper {
    interface Progress { void update(int directories, int files); }
    static final String GAMES = "games", MODS = "mods";
    static final class Folder {
        final Uri uri; final String category; final int count; final boolean available;
        Folder(Uri uri, String category, int count, boolean available) { this.uri = uri; this.category = category; this.count = count; this.available = available; }
    }
    static final class Entry {
        final String id, uri, folder, name, category;
        final long size, modified;
        final boolean available;
        Entry(String id, String uri, String folder, String name, String category, long size, long modified, boolean available) {
            this.id = id; this.uri = uri; this.folder = folder; this.name = name; this.category = category;
            this.size = size; this.modified = modified; this.available = available;
        }
    }
    private final ContentResolver resolver;
    private final Context resolverContext;
    private static String identity(String category, String authority, String documentId) {
        try {
            MessageDigest hash = MessageDigest.getInstance("SHA-256");
            // Length prefixes avoid ambiguity without reading document contents.
            for (String value : new String[]{category, authority, documentId}) {
                byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
                hash.update(new byte[]{(byte)(bytes.length >>> 24), (byte)(bytes.length >>> 16), (byte)(bytes.length >>> 8), (byte)bytes.length});
                hash.update(bytes);
            }
            StringBuilder out = new StringBuilder();
            for (byte b : hash.digest()) out.append(String.format(Locale.ROOT, "%02x", b & 255));
            return out.toString();
        } catch (NoSuchAlgorithmException e) { throw new AssertionError(e); }
    }
    /** One logical document per category, preferring an available tree grant. */
    ArrayList<Entry> entries(String category) {
        if (!GAMES.equals(category) && !MODS.equals(category)) throw new IllegalArgumentException("Invalid category");
        LinkedHashMap<String, Entry> result = new LinkedHashMap<>();
        try (Cursor c = getReadableDatabase().rawQuery(
            "SELECT c.document_uri,c.folder_uri,c.document_id,c.name,c.size,c.modified,c.available,f.available " +
            "FROM content c JOIN folders f ON f.uri=c.folder_uri WHERE f.category=? ORDER BY c.name COLLATE NOCASE,c.document_uri", new String[]{category})) {
            while (c.moveToNext()) {
                String uri = c.getString(0), authority = Uri.parse(uri).getAuthority();
                if (authority == null) continue;
                String id = identity(category, authority, c.getString(2));
                boolean available = c.getInt(6) != 0 && c.getInt(7) != 0;
                Entry entry = new Entry(id, uri, c.getString(1), c.getString(3), category,
                    c.isNull(4) ? -1 : c.getLong(4), c.isNull(5) ? -1 : c.getLong(5), available);
                Entry prior = result.get(id);
                if (prior == null || (!prior.available && available)) result.put(id, entry);
            }
        }
        try (Cursor c = getReadableDatabase().rawQuery("SELECT uri,document_id,name,size FROM individual WHERE category=? ORDER BY name COLLATE NOCASE", new String[]{category})) {
            while (c.moveToNext()) {
                String uri = c.getString(0), authority = Uri.parse(uri).getAuthority();
                if (authority == null) continue;
                String id = identity(category, authority, c.getString(1));
                Entry entry = new Entry(id, uri, null, c.getString(2), category, c.isNull(3) ? -1 : c.getLong(3), -1, true);
                Entry prior = result.get(id);
                if (prior == null || !prior.available) result.put(id, entry);
            }
        }
        return new ArrayList<>(result.values());
    }
    ArrayList<Uri> folders() {
        ArrayList<Uri> result = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery("SELECT uri FROM folders ORDER BY uri", null)) {
            while (c.moveToNext()) result.add(Uri.parse(c.getString(0)));
        }
        return result;
    }

    ArrayList<Folder> folderDetails() {
        ArrayList<Folder> result = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery("SELECT f.uri,f.category,f.available,COUNT(c.document_uri) FROM folders f LEFT JOIN content c ON c.folder_uri=f.uri GROUP BY f.uri,f.category,f.available ORDER BY f.uri", null)) {
            while (c.moveToNext()) result.add(new Folder(Uri.parse(c.getString(0)), c.getString(1), c.getInt(3), c.getInt(2) != 0));
        }
        return result;
    }
    void removeFolder(Uri uri) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("content", "folder_uri=?", new String[]{uri.toString()});
            db.delete("folders", "uri=?", new String[]{uri.toString()});
            db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
    }

    ContentCatalog(Context context) {
        super(context, "content-catalog.db", null, 2);
        resolverContext = context.getApplicationContext();
        resolver = resolverContext.getContentResolver();
    }
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE folders (uri TEXT PRIMARY KEY, category TEXT NOT NULL, available INTEGER NOT NULL DEFAULT 1)");
        db.execSQL("CREATE TABLE content (folder_uri TEXT NOT NULL, document_uri TEXT NOT NULL, document_id TEXT NOT NULL, name TEXT NOT NULL, size INTEGER, modified INTEGER, available INTEGER NOT NULL DEFAULT 1, PRIMARY KEY(folder_uri, document_uri), FOREIGN KEY(folder_uri) REFERENCES folders(uri))");
        db.execSQL("CREATE INDEX content_document ON content(document_uri)");
        createIndividuals(db);
    }
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion == 1 && newVersion == 2) { createIndividuals(db); return; }
        throw new IllegalStateException("Unsupported catalogue upgrade");
    }
    private static void createIndividuals(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE individual (uri TEXT NOT NULL, category TEXT NOT NULL, document_id TEXT NOT NULL, name TEXT NOT NULL, size INTEGER, PRIMARY KEY(uri, category))");
    }
    void addFile(Uri uri, String category, String name, long size) throws IOException {
        if ((!GAMES.equals(category) && !MODS.equals(category)) || !supports(name, category)) throw new IOException("Unsupported content filename");
        if (!DocumentsContract.isDocumentUri(resolverContext, uri)) throw new IOException("Selected item is not a document");
        String id;
        try { id = DocumentsContract.getDocumentId(uri); }
        catch (IllegalArgumentException e) { throw new IOException("Document has no stable identifier", e); }
        getWritableDatabase().execSQL("INSERT OR REPLACE INTO individual(uri,category,document_id,name,size) VALUES(?,?,?,?,?)",
            new Object[]{uri.toString(), category, id, name, size < 0 ? null : size});
    }
    static boolean supports(String name, String category) {
        if (name == null) return false;
        String n = name.toLowerCase(Locale.ROOT);
        return n.endsWith(".wad") || n.endsWith(".iwad") || n.endsWith(".pk3") || n.endsWith(".ipk3") ||
            (MODS.equals(category) && (n.endsWith(".deh") || n.endsWith(".bex")));
    }
    void addFolder(Uri tree, String category) {
        if (!GAMES.equals(category) && !MODS.equals(category)) throw new IllegalArgumentException("Invalid category");
        SQLiteDatabase db = getWritableDatabase();
        // A tree has one explicit category; do not silently recategorize existing assignments.
        db.execSQL("INSERT OR IGNORE INTO folders(uri,category) VALUES (?,?)", new Object[]{tree.toString(), category});
        try (Cursor c = db.rawQuery("SELECT category FROM folders WHERE uri=?", new String[]{tree.toString()})) {
            if (!c.moveToFirst() || !category.equals(c.getString(0))) throw new IllegalArgumentException("Folder already has a different category");
        }
    }
    /** All-or-nothing scan: an interrupted or failed provider query never marks entries missing. */
    void scan(Uri tree, CancellationSignal cancel, Progress progress) throws IOException {
        SQLiteDatabase db = getWritableDatabase();
        String folder = tree.toString(), category;
        try (Cursor c = db.rawQuery("SELECT category FROM folders WHERE uri=?", new String[]{folder})) {
            if (!c.moveToFirst()) throw new IOException("Folder is not registered");
            category = c.getString(0);
        }
        String[] columns = {DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE, DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED};
        ArrayDeque<String> pending = new ArrayDeque<>();
        HashSet<String> visited = new HashSet<>();
        pending.add(DocumentsContract.getTreeDocumentId(tree));
        int directories = 0, files = 0;
        boolean failed = false;
        db.beginTransaction();
        try {
            db.execSQL("UPDATE content SET available=0 WHERE folder_uri=?", new Object[]{folder});
            while (!pending.isEmpty()) {
                cancel.throwIfCanceled();
                String parent = pending.removeFirst();
                if (!visited.add(parent)) continue;
                Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, parent);
                try (Cursor c = resolver.query(children, columns, null, null, null, cancel)) {
                    if (c == null) throw new IOException("Provider did not return folder contents");
                    while (c.moveToNext()) {
                        cancel.throwIfCanceled();
                        String id = c.getString(0), name = c.getString(1), mime = c.getString(2);
                        if (id == null || name == null) continue;
                        if (DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)) { pending.add(id); continue; }
                        if (!supports(name, category)) continue;
                        String uri = DocumentsContract.buildDocumentUriUsingTree(tree, id).toString();
                        Object size = c.isNull(3) ? null : c.getLong(3);
                        Object modified = c.isNull(4) ? null : c.getLong(4);
                        db.execSQL("INSERT OR IGNORE INTO content(folder_uri,document_uri,document_id,name,size,modified,available) VALUES(?,?,?,?,?,?,1)",
                            new Object[]{folder, uri, id, name, size, modified});
                        db.execSQL("UPDATE content SET document_id=?,name=?,size=?,modified=?,available=1 WHERE folder_uri=? AND document_uri=?",
                            new Object[]{id, name, size, modified, folder, uri});
                        files++;
                    }
                }
                progress.update(++directories, files);
            }
            // Some providers temporarily omit accessible children from a listing.
            // Validate only previously known, unseen documents before marking them
            // unavailable; opening a descriptor does not copy or hash contents.
            try (Cursor unseen = db.rawQuery("SELECT document_uri FROM content WHERE folder_uri=? AND available=0", new String[]{folder})) {
                while (unseen.moveToNext()) {
                    cancel.throwIfCanceled();
                    String document = unseen.getString(0);
                    try (android.os.ParcelFileDescriptor fd = resolver.openFileDescriptor(Uri.parse(document), "r")) {
                        if (fd != null) db.execSQL("UPDATE content SET available=1 WHERE folder_uri=? AND document_uri=?", new Object[]{folder, document});
                    } catch (IOException | SecurityException ignored) {
                        // A removed or inaccessible document remains unavailable.
                    }
                }
            }
            db.execSQL("UPDATE folders SET available=1 WHERE uri=?", new Object[]{folder});
            db.setTransactionSuccessful();
        } catch (SecurityException e) {
            failed = true;
            throw new IOException("Folder permission was revoked; reconnect it", e);
        } catch (OperationCanceledException e) {
            throw new IOException("Scan cancelled", e);
        } catch (RuntimeException e) {
            failed = true;
            throw new IOException("Cannot scan folder", e);
        } catch (IOException e) {
            failed = true;
            throw e;
        } finally {
            db.endTransaction();
            if (failed) db.execSQL("UPDATE folders SET available=0 WHERE uri=?", new Object[]{folder});
        }
    }
}
