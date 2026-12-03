package org.riftdeck.app;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import java.io.File;
import java.util.UUID;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class ContentCatalogMigrationTest {
    @Test public void v4UpgradePreservesCatalogueAndCreatesBackup() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "content-catalog-migration-" + UUID.randomUUID() + ".db";
        File databaseFile = context.getDatabasePath(databaseName);
        File backupFile = new File(new File(context.getFilesDir(), "catalogue-backups"),
            databaseName.substring(0, databaseName.length() - 3) + ".pre-v4.db");
        seedVersionFourCatalogue(databaseFile);

        ContentCatalog catalog = new ContentCatalog(context, databaseName);
        try {
            SQLiteDatabase migrated = catalog.getReadableDatabase();
            assertEquals(7, migrated.getVersion());
            assertEquals(1, count(migrated, "folders"));
            assertEquals(1, count(migrated, "content"));
            assertEquals(1, count(migrated, "individual"));
            assertEquals(2, count(migrated, "canonical"));
            assertEquals("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
                scalar(migrated, "SELECT canonical_id FROM content"));
            assertEquals(1, scalarInt(migrated, "SELECT available FROM individual"));
            assertTrue(backupFile.isFile());

            SQLiteDatabase backup = SQLiteDatabase.openDatabase(
                backupFile.getPath(), null, SQLiteDatabase.OPEN_READONLY);
            try {
                assertEquals(4, backup.getVersion());
                assertEquals(1, count(backup, "folders"));
                assertEquals(1, count(backup, "content"));
                assertEquals(1, count(backup, "individual"));
                assertEquals(2, count(backup, "canonical"));
                assertFalse(hasColumn(backup, "canonical", "sha256"));
            } finally {
                backup.close();
            }
        } finally {
            catalog.close();
            delete(databaseFile);
            delete(new File(databaseFile.getPath() + "-journal"));
            delete(new File(databaseFile.getPath() + "-wal"));
            delete(new File(databaseFile.getPath() + "-shm"));
            delete(backupFile);
            delete(new File(backupFile.getPath() + "-journal"));
        }
    }

    private static void seedVersionFourCatalogue(File file) {
        SQLiteDatabase db = SQLiteDatabase.openOrCreateDatabase(file.getPath(), null);
        try {
            db.execSQL("CREATE TABLE folders (uri TEXT PRIMARY KEY, category TEXT NOT NULL, available INTEGER NOT NULL DEFAULT 1)");
            db.execSQL("CREATE TABLE content (folder_uri TEXT NOT NULL, document_uri TEXT NOT NULL, document_id TEXT NOT NULL, name TEXT NOT NULL, size INTEGER, modified INTEGER, canonical_id TEXT NOT NULL, available INTEGER NOT NULL DEFAULT 1, PRIMARY KEY(folder_uri,document_uri))");
            db.execSQL("CREATE TABLE individual (uri TEXT NOT NULL, category TEXT NOT NULL, document_id TEXT NOT NULL, name TEXT NOT NULL, size INTEGER, canonical_id TEXT NOT NULL, PRIMARY KEY(uri,category))");
            db.execSQL("CREATE TABLE canonical (id TEXT PRIMARY KEY, category TEXT NOT NULL, authority TEXT NOT NULL, document_id TEXT NOT NULL, name TEXT NOT NULL, size INTEGER, modified INTEGER, UNIQUE(category,authority,document_id))");
            db.execSQL("INSERT INTO folders(uri,category,available) VALUES('content://provider/tree/root','games',1)");
            db.execSQL("INSERT INTO canonical(id,category,authority,document_id,name,size,modified) VALUES('aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa','games','provider','game','game.wad',3,1)");
            db.execSQL("INSERT INTO canonical(id,category,authority,document_id,name,size,modified) VALUES('bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb','mods','provider','mod','mod.pk3',5,1)");
            db.execSQL("INSERT INTO content(folder_uri,document_uri,document_id,name,size,modified,canonical_id,available) VALUES('content://provider/tree/root','content://provider/document/game','game','game.wad',3,1,'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa',1)");
            db.execSQL("INSERT INTO individual(uri,category,document_id,name,size,canonical_id) VALUES('content://provider/document/mod','mods','mod','mod.pk3',5,'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb')");
            db.setVersion(4);
        } finally {
            db.close();
        }
    }

    private static int count(SQLiteDatabase db, String table) {
        return scalarInt(db, "SELECT COUNT(*) FROM " + table);
    }

    private static int scalarInt(SQLiteDatabase db, String query) {
        try (Cursor c = db.rawQuery(query, null)) {
            assertTrue(c.moveToFirst());
            return c.getInt(0);
        }
    }

    private static String scalar(SQLiteDatabase db, String query) {
        try (Cursor c = db.rawQuery(query, null)) {
            assertTrue(c.moveToFirst());
            return c.getString(0);
        }
    }

    private static boolean hasColumn(SQLiteDatabase db, String table, String column) {
        try (Cursor c = db.rawQuery("PRAGMA table_info(" + table + ")", null)) {
            while (c.moveToNext()) if (column.equals(c.getString(1))) return true;
        }
        return false;
    }

    private static void delete(File file) {
        if (file.exists() && !file.delete()) throw new AssertionError("Could not delete test file " + file.getName());
    }
}
