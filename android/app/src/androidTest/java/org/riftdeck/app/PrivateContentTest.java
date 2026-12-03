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
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        File root = new File(context.getCacheDir(), "private-content-test-" + UUID.randomUUID());
        assertTrue(root.mkdirs());
        try {
            String hash = ManagedGames.hash(new java.io.ByteArrayInputStream(PrivateContentTestProvider.DATA));
            File copy = PrivateContent.materialize(context, root, SOURCE, "test.pk3", hash, null);
            assertEquals(hash, ManagedGames.hash(copy));
            assertEquals(copy, PrivateContent.materialize(context, root, MISSING, "test.pk3", hash, null));
            try (FileOutputStream out = new FileOutputStream(copy)) { out.write(1); }
            assertEquals(hash, ManagedGames.hash(PrivateContent.materialize(context, root, SOURCE, "test.pk3", hash, null)));
            try {
                PrivateContent.materialize(context, root, SOURCE, "mismatch.pk3", "0000000000000000000000000000000000000000000000000000000000000000", null);
                fail("A fingerprint mismatch must fail");
            } catch (IOException expected) { assertTrue(expected.getMessage().contains("fingerprint")); }
            try {
                PrivateContent.materialize(context, root, MISSING, "missing.pk3", hash, null);
                fail("An unavailable source must fail");
            } catch (IOException expected) { /* no provider-backed fallback */ }
            try {
                PrivateContent.materialize(context, root, SOURCE, "../bad.pk3", hash, null);
                fail("Invalid names must fail");
            } catch (IOException expected) { /* rejected */ }
        } finally { deleteTree(root); }
    }
    private static void deleteTree(File path) {
        File[] children = path.listFiles();
        if (children != null) for (File child : children) deleteTree(child);
        path.delete();
    }
}
