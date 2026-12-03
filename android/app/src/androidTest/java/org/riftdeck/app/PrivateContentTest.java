package org.riftdeck.app;

import android.content.Context;
import android.net.Uri;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.UUID;
import static org.junit.Assert.*;

public final class PrivateContentTest {
    private static final Uri SOURCE = Uri.parse("content://org.riftdeck.app.test.privatecontent/source");
    private static final Uri MISSING = Uri.parse("content://org.riftdeck.app.test.privatecontent/missing");
    @Test public void copiesVerifiesReusesAndRejectsInvalidContent() throws Exception {
        Context application = InstrumentationRegistry.getInstrumentation().getTargetContext();
        PrivateContentTestProvider provider = new PrivateContentTestProvider();
        provider.attachInfo(application, null);
        android.content.ContentResolver resolver = android.content.ContentResolver.wrap(provider);
        Context context = new android.content.ContextWrapper(application) {
            @Override public android.content.ContentResolver getContentResolver() { return resolver; }
        };
        File root = new File(context.getCacheDir(), "private-content-test-" + UUID.randomUUID());
        assertTrue(root.mkdirs());
        try {
            String hash = ManagedGames.hash(new java.io.ByteArrayInputStream(PrivateContentTestProvider.DATA));
            File copy = PrivateContent.materialize(context, root, SOURCE, "test.pk3", hash, null);
            assertEquals(hash, ManagedGames.hash(copy));
            assertTrue(PrivateContent.hasLocalCopy(root, "test.pk3", hash));
            assertEquals(copy, PrivateContent.verifiedCopy(root, "test.pk3", hash, null));
            assertEquals(copy, PrivateContent.materialize(context, root, MISSING, "test.pk3", hash, null));
            try (FileOutputStream out = new FileOutputStream(copy)) { out.write(1); }
            assertNull(PrivateContent.verifiedCopy(root, "test.pk3", hash, null));
            try {
                PrivateContent.materialize(context, root, MISSING, "test.pk3", hash, null);
                fail("A corrupt local copy and unavailable source must not launch");
            } catch (IOException expected) { /* no provider-backed fallback */ }
            assertEquals(hash, ManagedGames.hash(PrivateContent.materialize(context, root, SOURCE, "test.pk3", hash, null)));
            File alias = PrivateContent.verifiedCopy(root, "renamed.pk3", hash, null);
            assertEquals(copy, alias);
            File duplicate = new File(copy.getParentFile(), "duplicate.pk3");
            try (FileOutputStream out = new FileOutputStream(duplicate)) { out.write(PrivateContentTestProvider.DATA); }
            PrivateContent.verifiedCopy(root, "test.pk3", hash, null);
            assertFalse(duplicate.exists());
            assertEquals(hash, ManagedGames.hash(copy));
            try {
                PrivateContent.materialize(context, root, SOURCE, "mismatch.pk3", "0000000000000000000000000000000000000000000000000000000000000000", null);
                fail("A fingerprint mismatch must fail");
            } catch (IOException expected) { assertTrue(expected.getMessage().contains("fingerprint")); }
            try {
                PrivateContent.materialize(context, root, MISSING, "missing.pk3", "1111111111111111111111111111111111111111111111111111111111111111", null);
                fail("An unavailable source must fail");
            } catch (IOException expected) { /* no provider-backed fallback */ }
            try {
                PrivateContent.materialize(context, root, SOURCE, "../bad.pk3", hash, null);
                fail("Invalid names must fail");
            } catch (IOException expected) { /* rejected */ }
            File sentinel = new File(root, "profile-sentinel");
            assertTrue(sentinel.createNewFile());
            boolean listed = false;
            for (LocalResourceStorage.Item item : LocalResourceStorage.list(root)) if (hash.equals(item.hash)) listed = true;
            assertTrue(listed);
            try { LocalResourceStorage.remove(root, "../profile-sentinel"); fail("Invalid identity must fail"); }
            catch (IOException expected) { /* no traversal */ }
            try (EngineLock held = EngineLock.acquire(root, 0)) {
                try (EngineLock ignored = EngineLock.acquire(root, 0)) { fail("A running engine must block removal"); }
                catch (IOException expected) { assertTrue(copy.exists()); }
            }
            LocalResourceStorage.remove(root, hash);
            assertFalse(copy.exists());
            assertTrue(sentinel.exists());
        } finally { deleteTree(root); }
    }
    private static void deleteTree(File path) {
        File[] children = path.listFiles();
        if (children != null) for (File child : children) deleteTree(child);
        path.delete();
    }
}
