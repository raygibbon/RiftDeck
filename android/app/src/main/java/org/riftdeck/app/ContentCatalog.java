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

/** Persistent SAF references. No document bytes are read or copied during a scan. */
final class ContentCatalog extends SQLiteOpenHelper {
    interface Progress { void update(int directories, int files); }
    static final String GAMES = "games", MODS = "mods";
    private final ContentResolver resolver;

    ContentCatalog(Context context) {
        super(context, "content-catalog.db", null, 1);
        resolver = context.getApplicationContext().getContentResolver();
    }
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE folders (uri TEXT PRIMARY KEY, category TEXT NOT NULL, available INTEGER NOT NULL DEFAULT 1)");
        db.execSQL("CREATE TABLE content (folder_uri TEXT NOT NULL, document_uri TEXT NOT NULL, document_id TEXT NOT NULL, name TEXT NOT NULL, size INTEGER, modified INTEGER, available INTEGER NOT NULL DEFAULT 1, PRIMARY KEY(folder_uri, document_uri), FOREIGN KEY(folder_uri) REFERENCES folders(uri))");
        db.execSQL("CREATE INDEX content_document ON content(document_uri)");
    }
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new IllegalStateException("Unsupported catalogue upgrade");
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
            db.execSQL("UPDATE folders SET available=1 WHERE uri=?", new Object[]{folder});
            db.setTransactionSuccessful();
        } catch (SecurityException e) {
            throw new IOException("Folder permission was revoked; reconnect it", e);
        } catch (OperationCanceledException e) {
            throw new IOException("Scan cancelled", e);
        } catch (RuntimeException e) {
            throw new IOException("Cannot scan folder", e);
        } finally { db.endTransaction(); }
    }
}
