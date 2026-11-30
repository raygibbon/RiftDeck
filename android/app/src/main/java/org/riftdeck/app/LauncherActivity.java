package org.riftdeck.app;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Locale;

/** Select a user-owned game directory via Android's document provider. */
public final class LauncherActivity extends Activity {
    private static final int SELECT_FOLDER = 0x5244;
    private static final String PREFS = "game_folder";
    private static final String[] NAMES = {"DOOM.WAD", "DOOM2.WAD", "TNT.WAD", "PLUTONIA.WAD"};
    private static final String[] TITLES = {"The Ultimate Doom", "Doom II", "Final Doom: TNT", "Final Doom: Plutonia"};
    private final ArrayList<Uri> games = new ArrayList<>();
    private final ArrayList<String> labels = new ArrayList<>();
    private TextView status;
    private Spinner selector;
    private Button choose, play;
    private Uri tree;
    private boolean busy;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int)(24 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);
        status = new TextView(this);
        status.setTextSize(18);
        layout.addView(status);
        choose = new Button(this);
        choose.setText("Choose Doom game folder");
        choose.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            try { startActivityForResult(intent, SELECT_FOLDER); }
            catch (Exception e) { status.setText("Cannot open folder picker: " + e.getMessage()); }
        });
        layout.addView(choose);
        selector = new Spinner(this);
        layout.addView(selector);
        play = new Button(this);
        play.setText("Play");
        play.setOnClickListener(v -> startSelectedGame());
        layout.addView(play);
        setContentView(layout);
        String saved = getSharedPreferences(PREFS, MODE_PRIVATE).getString("tree", null);
        if (saved != null) { tree = Uri.parse(saved); scanFolder(); }
        else showGames("Choose the folder containing your Doom WAD files.");
    }

    private void showGames(String message) {
        status.setText(message);
        selector.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, labels));
        choose.setEnabled(!busy);
        play.setEnabled(!busy && !games.isEmpty());
    }

    private void scanFolder() {
        busy = true; showGames("Looking for Doom games…");
        Uri currentTree = tree;
        new Thread(() -> {
            Uri[] found = new Uri[NAMES.length];
            String error = null;
            try {
                String root = DocumentsContract.getTreeDocumentId(currentTree);
                Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(currentTree, root);
                String[] columns = {DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME};
                try (Cursor cursor = getContentResolver().query(children, columns, null, null, null)) {
                    if (cursor == null) throw new IOException("Folder could not be read");
                    while (cursor.moveToNext()) {
                        String id = cursor.getString(0), name = cursor.getString(1);
                        if (name == null || id == null) continue;
                        for (int i = 0; i < NAMES.length; i++) {
                            if (NAMES[i].equals(name.toUpperCase(Locale.ROOT)))
                                found[i] = DocumentsContract.buildDocumentUriUsingTree(currentTree, id);
                        }
                    }
                }
            } catch (Exception e) { error = e.getMessage() == null ? e.toString() : e.getMessage(); }
            final String problem = error;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                games.clear(); labels.clear();
                for (int i = 0; i < found.length; i++) if (found[i] != null) { games.add(found[i]); labels.add(TITLES[i]); }
                busy = false;
                showGames(problem != null ? "Cannot read folder: " + problem : games.isEmpty()
                    ? "No supported Doom IWADs found in this folder." : "Choose a game to play.");
            });
        }, "iwad-scan").start();
    }

    private void startSelectedGame() {
        int selected = selector.getSelectedItemPosition();
        if (busy || selected < 0 || selected >= games.size()) return;
        Uri source = games.get(selected);
        String title = labels.get(selected);
        busy = true; showGames("Preparing " + title + "…");
        new Thread(() -> {
            String error = null;
            File tmp = new File(getFilesDir(), "selected-iwad.importing");
            File destination = new File(getFilesDir(), "selected-iwad.wad");
            try {
                for (String name : getAssets().list("engine")) {
                    try (InputStream in = getAssets().open("engine/" + name);
                         FileOutputStream out = new FileOutputStream(new File(getFilesDir(), name))) { copy(in, out); }
                }
                try (InputStream in = getContentResolver().openInputStream(source);
                     FileOutputStream out = new FileOutputStream(tmp)) {
                    if (in == null) throw new IOException("Cannot open selected game");
                    byte[] signature = new byte[4];
                    int count = 0, n;
                    while (count < 4 && (n = in.read(signature, count, 4 - count)) > 0) count += n;
                    if (count != 4 || signature[0] != 'I' || signature[1] != 'W' || signature[2] != 'A' || signature[3] != 'D')
                        throw new IOException("Selected file is not an IWAD");
                    out.write(signature); copy(in, out); out.getFD().sync();
                }
                if (!tmp.renameTo(destination)) throw new IOException("Cannot save selected game");
            } catch (Exception e) { tmp.delete(); error = e.getMessage() == null ? e.toString() : e.getMessage(); }
            final String problem = error;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                busy = false;
                showGames(problem == null ? "Choose a game to play." : "Cannot prepare game: " + problem);
                if (problem == null) startActivity(new Intent(this, GameActivity.class));
            });
        }, "iwad-import").start();
    }

    private void copy(InputStream in, FileOutputStream out) throws IOException {
        byte[] buffer = new byte[65536]; int n; long total = 0;
        while ((n = in.read(buffer)) != -1) {
            total += n;
            if (total > 4L * 1024 * 1024 * 1024 || getFilesDir().getUsableSpace() < n + 16L * 1024 * 1024)
                throw new IOException("File is too large or storage is full");
            out.write(buffer, 0, n);
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != SELECT_FOLDER || result != RESULT_OK || data == null || data.getData() == null) return;
        Uri selected = data.getData();
        try {
            getContentResolver().takePersistableUriPermission(selected, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            tree = selected;
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString("tree", tree.toString()).apply();
            scanFolder();
        } catch (SecurityException e) { showGames("Cannot retain access to folder: " + e.getMessage()); }
    }
}
