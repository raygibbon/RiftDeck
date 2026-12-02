package org.riftdeck.app;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import java.io.File;
import static org.junit.Assert.assertTrue;

/** Isolated telemetry transport validation; does not use a user profile or save directory. */
public final class PerfTelemetryValidationTest {
    @Test public void startIsolatedEngine() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String iwad = InstrumentationRegistry.getArguments().getString("iwad");
        String iwadUri = InstrumentationRegistry.getArguments().getString("iwad_uri");
        assertTrue("Provide a readable test IWAD or document URI", (iwad != null && new File(iwad).isFile()) || (iwadUri != null && !iwadUri.isEmpty()));
        File isolated = new File(context.getCacheDir(), "perf-validation");
        File saves = new File(isolated, "saves");
        assertTrue(saves.isDirectory() || saves.mkdirs());
        String configName = InstrumentationRegistry.getArguments().getString("config_name", "uzdoom.ini");
        assertTrue("Config name must be local to the test directory", !configName.contains("/") && !configName.contains(".."));
        Intent intent = new Intent(context, GameActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .putExtra("session", "perf-validation")
            .putExtra("iwad", iwad)
            .putExtra("config", new File(isolated, configName).getAbsolutePath())
            .putExtra("saves", saves.getAbsolutePath());
        if (iwadUri != null && !iwadUri.isEmpty()) intent.putExtra("iwad_uri", iwadUri).putExtra("iwad_name", "DOOM2.WAD");
        String modUri = InstrumentationRegistry.getArguments().getString("mod_uri");
        if (modUri != null && !modUri.isEmpty()) intent.putExtra("mod_uris", new String[]{modUri}).putExtra("mod_names", new String[]{"brutal22test6.pk3"}).putExtra("mods", new String[]{"brutal22test6.pk3"});
        String mod = InstrumentationRegistry.getArguments().getString("mod");
        if (mod != null && !mod.isEmpty()) {
            assertTrue("Test mod must exist", new File(mod).isFile());
            intent.putExtra("mods", new String[]{mod});
        }
        java.util.ArrayList<String> options = new java.util.ArrayList<>();
        String backend = InstrumentationRegistry.getArguments().getString("backend");
        if (backend != null && !backend.isEmpty()) { options.add("+vid_preferbackend"); options.add(backend); }
        String map = InstrumentationRegistry.getArguments().getString("map");
        if (map != null && !map.isEmpty()) { options.add("+map"); options.add(map); }
        intent.putExtra("profile_options", options.toArray(new String[0]));
        context.startActivity(intent);
        Thread.sleep(8000);
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        boolean engineRunning = false;
        for (ActivityManager.RunningAppProcessInfo process : manager.getRunningAppProcesses()) {
            if ((context.getPackageName() + ":engine").equals(process.processName)) engineRunning = true;
        }
        assertTrue("Isolated engine exited before telemetry validation", engineRunning);
        String duration = InstrumentationRegistry.getArguments().getString("duration_ms", "30000");
        Thread.sleep(Math.max(0, Long.parseLong(duration) - 8000));
    }
}
