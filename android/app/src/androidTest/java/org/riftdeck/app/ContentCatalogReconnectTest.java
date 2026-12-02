package org.riftdeck.app;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import java.io.File;
import java.util.UUID;
import static org.junit.Assert.assertEquals;

public final class ContentCatalogReconnectTest {
    @Test public void reconnectMergesOldReferencesAndKeepsThemUnavailableUntilRescanned() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "content-catalog-reconnect-" + UUID.randomUUID() + ".db";
        File databaseFile = context.getDatabasePath(databaseName);
        Uri oldTree = Uri.parse("content://provider/tree/old");
        Uri newTree = Uri.parse("content://provider/tree/new");
        String oldContent = "content://provider/tree/old/document/game";
        String newContent = "content://provider/tree/new/document/game";
        ContentCatalog catalog = new ContentCatalog(context, databaseName);
        try {
            catalog.addFolder(oldTree, ContentCatalog.GAMES);
            catalog.addFolder(newTree, ContentCatalog.GAMES);
            SQLiteDatabase db = catalog.getWritableDatabase();
            insertReference(db, oldTree.toString(), oldContent, "old-game-id", "old-game");
            insertReference(db, newTree.toString(), newContent, "new-game-id", "new-game");

            catalog.reconnectFolder(oldTree, newTree, ContentCatalog.GAMES);

            assertEquals(1, count(db, "folders"));
            assertEquals(newTree.toString(), scalar(db, "SELECT uri FROM folders"));
            assertEquals(2, count(db, "content"));
            assertEquals(0, scalarInt(db, "SELECT available FROM content WHERE document_uri=?",
                new String[]{oldContent}));
            assertEquals(1, scalarInt(db, "SELECT available FROM content WHERE document_uri=?",
                new String[]{newContent}));
            assertEquals("old-game-id", scalar(db,
                "SELECT canonical_id FROM content WHERE document_uri=?", new String[]{oldContent}));
            assertEquals("new-game-id", scalar(db,
                "SELECT canonical_id FROM content WHERE document_uri=?", new String[]{newContent}));
        } finally {
            catalog.close();
            delete(databaseFile);
            delete(new File(databaseFile.getPath() + "-journal"));
            delete(new File(databaseFile.getPath() + "-wal"));
            delete(new File(databaseFile.getPath() + "-shm"));
        }
    }

    private static void insertReference(SQLiteDatabase db, String folder, String uri,
                                        String canonicalId, String documentId) {
        db.execSQL(
            "INSERT INTO content(folder_uri,document_uri,document_id,name,size,modified,canonical_id,available) " +
            "VALUES(?,?,?,?,?,?,?,1)",
            new Object[]{folder, uri, documentId, documentId + ".wad", 1, 1, canonicalId});
    }

    private static int count(SQLiteDatabase db, String table) {
        return scalarInt(db, "SELECT COUNT(*) FROM " + table, null);
    }

    private static int scalarInt(SQLiteDatabase db, String query, String[] args) {
        try (Cursor cursor = db.rawQuery(query, args)) {
            if (!cursor.moveToFirst()) throw new AssertionError("Query returned no rows");
            return cursor.getInt(0);
        }
    }

    private static String scalar(SQLiteDatabase db, String query) {
        return scalar(db, query, null);
    }

    private static String scalar(SQLiteDatabase db, String query, String[] args) {
        try (Cursor cursor = db.rawQuery(query, args)) {
            if (!cursor.moveToFirst()) throw new AssertionError("Query returned no rows");
            return cursor.getString(0);
        }
    }

    private static void delete(File file) {
        if (file.exists() && !file.delete()) throw new AssertionError("Could not delete test file " + file.getName());
    }
}
