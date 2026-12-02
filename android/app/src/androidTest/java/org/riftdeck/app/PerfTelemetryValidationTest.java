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
        assertTrue("Provide a readable test IWAD with -e iwad", iwad != null && new File(iwad).isFile());
        File isolated = new File(context.getCacheDir(), "perf-validation");
        File saves = new File(isolated, "saves");
        assertTrue(saves.isDirectory() || saves.mkdirs());
        Intent intent = new Intent(context, GameActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .putExtra("session", "perf-validation")
            .putExtra("iwad", iwad)
            .putExtra("config", new File(isolated, "uzdoom.ini").getAbsolutePath())
            .putExtra("saves", saves.getAbsolutePath());
        String map = InstrumentationRegistry.getArguments().getString("map");
        if (map != null && !map.isEmpty()) intent.putExtra("profile_options", new String[]{"+map", map});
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
