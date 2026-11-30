package org.riftdeck.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.IOException;

/** Minimal debug launcher: imports a user-selected IWAD into private storage. */
public final class LauncherActivity extends Activity {
    private static final int IMPORT_IWAD = 1;
    private TextView status;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int)(24 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);
        status = new TextView(this);
        status.setTextSize(20);
        status.setText("Import a game IWAD to begin.");
        layout.addView(status);
        Button pick = new Button(this);
        pick.setText("Import game");
        pick.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            startActivityForResult(intent, IMPORT_IWAD);
        });
        layout.addView(pick);
        Button play = new Button(this);
        play.setText("Play");
        play.setOnClickListener(v -> {
            if (!new File(getFilesDir(), "iwad.wad").isFile()) {
                status.setText("Import a game IWAD first."); return;
            }
            try {
                for (String name : getAssets().list("engine")) copyAsset(name);
                startActivity(new Intent(this, GameActivity.class));
            } catch (IOException e) { status.setText("Cannot prepare engine resources: " + e.getMessage()); }
        });
        layout.addView(play);
        setContentView(layout);
    }
    private void copyAsset(String name) throws IOException {
        File target = new File(getFilesDir(), name);
        try (InputStream in = getAssets().open("engine/" + name); FileOutputStream out = new FileOutputStream(target)) {
            byte[] buffer = new byte[65536]; int n;
            while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
        }
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != IMPORT_IWAD || result != RESULT_OK || data == null || data.getData() == null) return;
        File tmp = new File(getFilesDir(), "iwad.importing");
        try (InputStream in = getContentResolver().openInputStream(data.getData()); FileOutputStream out = new FileOutputStream(tmp)) {
            if (in == null) throw new IOException("Cannot open selected file");
            byte[] buffer = new byte[65536]; int n; long total = 0;
            while ((n = in.read(buffer)) != -1) {
                total += n;
                if (total > 4L * 1024 * 1024 * 1024 || getFilesDir().getUsableSpace() < n + 16L * 1024 * 1024)
                    throw new IOException("File is too large or storage is full");
                out.write(buffer, 0, n);
            }
            out.getFD().sync();
        } catch (IOException e) { tmp.delete(); status.setText("Import failed: " + e.getMessage()); return; }
        if (!tmp.renameTo(new File(getFilesDir(), "iwad.wad"))) { tmp.delete(); status.setText("Import could not be saved."); return; }
        status.setText("Game imported. Press Play.");
    }
}
