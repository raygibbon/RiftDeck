package org.riftdeck.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.provider.OpenableColumns;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.EditText;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

/** App-private game library; originals remain in the user's document provider. */
public final class LauncherActivity extends Activity {
    private static final int SELECT_FOLDER = 0x5244, SELECT_FILES = 0x5245, SELECT_MODS = 0x5246, IMPORT_PACK = 0x5247, EXPORT_PACK = 0x5248, RUN_GAME = 0x5249;
    private static final String TAG = "Unbound";
    private final ArrayList<ManagedGames.Game> games = new ArrayList<>();
    private TextView status, launchSummary;
    private Spinner selector;
    private Button folder, rescan, files, modImport, modSelect, packButton, profileSettings, touchSettings, editLayout, play, cancel;
    private final AtomicBoolean cancelImport = new AtomicBoolean();
    private LinearLayout contentPanel, detailsPanel, gameGrid;
    private android.widget.ImageView detailsArtwork;
    private int currentSection;
    private final HashMap<String, android.graphics.Bitmap> artworkCache = new HashMap<>();
    private final ArrayList<Button> navigation = new ArrayList<>();
    private boolean busy;
    private boolean gameStarting;
    private String pendingExport;
    private File library() { return new File(getFilesDir(), "iwads"); }
    private File modLibrary() { return new File(getFilesDir(), "mods"); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) pendingExport = state.getString("pending_export");
        if (state != null) { gameStarting = state.getBoolean("game_starting"); busy = gameStarting; }
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int)(24 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);
        status = new TextView(this); status.setTextSize(18); layout.addView(status);
        folder = new Button(this); folder.setText("Import games from folder");
        folder.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            try { startActivityForResult(intent, SELECT_FOLDER); }
            catch (Exception e) { showGames("Cannot open folder picker: " + message(e)); }
        });
        layout.addView(folder);
        rescan = new Button(this); rescan.setText("Rescan saved folder");
        rescan.setOnClickListener(v -> {
            String saved = getPreferences(MODE_PRIVATE).getString("game_folder", null);
            if (saved != null) importSources(Uri.parse(saved), null, false);
        });
        layout.addView(rescan);
        files = new Button(this); files.setText("Import game files");
        files.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("*/*").putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            try { startActivityForResult(intent, SELECT_FILES); }
            catch (Exception e) { showGames("Cannot open file picker: " + message(e)); }
        });
        layout.addView(files);
        modImport = new Button(this); modImport.setText("Import mod files");
        modImport.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("*/*").putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            try { startActivityForResult(intent, SELECT_MODS); }
            catch (Exception e) { showGames("Cannot open mod picker: " + message(e)); }
        });
        layout.addView(modImport);
        touchSettings = new Button(this); touchSettings.setText("Touch controls");
        touchSettings.setOnClickListener(v -> showTouchSettings()); layout.addView(touchSettings);
        editLayout = new Button(this); editLayout.setText("Edit touch layout");
        editLayout.setOnClickListener(v -> showTouchLayout()); layout.addView(editLayout);
        packButton = new Button(this); packButton.setText("Game packs");
        packButton.setOnClickListener(v -> managePacks()); layout.addView(packButton);
        profileSettings = new Button(this); profileSettings.setText("Pack audio and frame cap");
        profileSettings.setOnClickListener(v -> showProfileSettings()); layout.addView(profileSettings);
        modSelect = new Button(this); modSelect.setText("Select mods for game or pack");
        modSelect.setOnClickListener(v -> selectMods()); layout.addView(modSelect);
        cancel = new Button(this); cancel.setText("Cancel import");
        cancel.setOnClickListener(v -> { cancelImport.set(true); cancel.setEnabled(false); status.setText("Cancelling import…"); });
        layout.addView(cancel);
        selector = new Spinner(this); layout.addView(selector);
        launchSummary = new TextView(this); layout.addView(launchSummary);
        selector.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) { updateLaunchSummary(); }
            public void onNothingSelected(android.widget.AdapterView<?> parent) { updateLaunchSummary(); }
        });
        play = new Button(this); play.setText("Play selected configuration");
        play.setOnClickListener(v -> startSelectedGame()); layout.addView(play);
        layout.removeAllViews();
        buildLauncher();
        refresh("Choose a game, or import game files.");
    }
    private int dp(float value) { return (int)(value * getResources().getDisplayMetrics().density + .5f); }
    private android.graphics.drawable.Drawable artwork(String path) {
        if (path.isEmpty()) return null;
        android.graphics.Bitmap bitmap = artworkCache.get(path);
        if (bitmap == null) {
            try (InputStream in = getAssets().open("unbound/" + path + ".png")) {
                bitmap = android.graphics.BitmapFactory.decodeStream(in);
                if (bitmap == null) return null;
                artworkCache.put(path, bitmap);
            } catch (IOException e) { Log.w(TAG, "Missing artwork: " + path, e); return null; }
        }
        return new android.graphics.drawable.BitmapDrawable(getResources(), bitmap);
    }
    private String coverName(ManagedGames.Game game) {
        String name = game.wad.getName().toLowerCase(java.util.Locale.ROOT);
        if (name.equals("doom.wad")) return "covers/games/doom";
        if (name.equals("doom2.wad")) return "covers/games/doom2";
        if (name.equals("tnt.wad")) return "covers/games/tnt";
        if (name.equals("plutonia.wad")) return "covers/games/plutonia";
        if (name.equals("heretic.wad")) return "covers/games/heretic";
        if (name.equals("hexen.wad")) return "covers/games/hexen";
        if (name.equals("strife1.wad")) return "covers/games/strife";
        if (name.equals("chex.wad")) return "covers/games/chex";
        return "";
    }
    private TextView label(String text, int size) {
        TextView view = new TextView(this); view.setText(text); view.setTextSize(size);
        view.setTextColor(android.graphics.Color.WHITE); view.setTypeface(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD);
        view.setPadding(dp(6), dp(4), dp(6), dp(4)); return view;
    }
    private void styleButton(Button button, boolean primary) {
        button.setTextColor(android.graphics.Color.WHITE); button.setTextSize(12);
        button.setAllCaps(true); button.setTypeface(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD);
        android.graphics.drawable.GradientDrawable normal = new android.graphics.drawable.GradientDrawable();
        normal.setColor(primary ? 0xff285b18 : 0xff292321); normal.setStroke(dp(2), primary ? 0xff93b96b : 0xff77635a); normal.setCornerRadius(dp(3));
        android.graphics.drawable.GradientDrawable focused = new android.graphics.drawable.GradientDrawable();
        focused.setColor(primary ? 0xff3c8124 : 0xff8a2016); focused.setStroke(dp(2), 0xffffb552); focused.setCornerRadius(dp(3));
        android.graphics.drawable.StateListDrawable states = new android.graphics.drawable.StateListDrawable();
        android.graphics.drawable.GradientDrawable disabled = new android.graphics.drawable.GradientDrawable(); disabled.setColor(0xff252321); disabled.setStroke(dp(1), 0xff514b46);
        states.addState(new int[]{-android.R.attr.state_enabled}, disabled);
        states.addState(new int[]{android.R.attr.state_selected}, focused); states.addState(new int[]{android.R.attr.state_pressed}, focused); states.addState(new int[]{android.R.attr.state_focused}, focused);
        android.graphics.drawable.Drawable texture = primary ? artwork("textures/green") : null;
        states.addState(new int[]{}, texture == null ? normal : texture);
        button.setBackground(states); button.setMinHeight(dp(40));
    }
    private void addButton(LinearLayout parent, Button button) {
        if (button.getParent() instanceof android.view.ViewGroup) ((android.view.ViewGroup)button.getParent()).removeView(button);
        styleButton(button, button == play); LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(42)); lp.setMargins(dp(3), dp(3), dp(3), dp(3)); parent.addView(button, lp);
    }
    private void buildLauncher() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackground(artwork("textures/stone"));
        android.widget.ImageView header = new android.widget.ImageView(this); header.setImageDrawable(artwork("branding/logo"));
        header.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP); root.addView(header, new LinearLayout.LayoutParams(-1, dp(88)));
        LinearLayout body = new LinearLayout(this); body.setOrientation(LinearLayout.HORIZONTAL); root.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout nav = new LinearLayout(this); nav.setOrientation(LinearLayout.VERTICAL); nav.setBackgroundColor(0xff211a18); body.addView(nav, new LinearLayout.LayoutParams(dp(106), -1));
        String[] sections = {"Library", "Mods", "Game Packs", "Settings", "About"};
        String[] icons = {"library", "mods", "packs", "settings", "about"};
        for (int i = 0; i < sections.length; i++) { final int section = i; Button b = new Button(this); b.setText(sections[i]); b.setOnClickListener(v -> showSection(section)); addButton(nav, b); navigation.add(b);
            android.graphics.drawable.Drawable icon = artwork("icons/" + icons[i]); if (icon != null) { icon.setBounds(0, 0, dp(24), dp(38)); b.setCompoundDrawables(icon, null, null, null); } }
        contentPanel = new LinearLayout(this); contentPanel.setOrientation(LinearLayout.VERTICAL); contentPanel.setPadding(dp(8), dp(4), dp(8), dp(4)); body.addView(contentPanel, new LinearLayout.LayoutParams(0, -1, 1));
        detailsPanel = new LinearLayout(this); detailsPanel.setOrientation(LinearLayout.VERTICAL); detailsPanel.setBackgroundColor(0xff211c19); detailsPanel.setPadding(dp(5), dp(4), dp(5), dp(4));
        body.addView(detailsPanel, new LinearLayout.LayoutParams(dp(205), -1));
        detailsArtwork = new android.widget.ImageView(this); detailsArtwork.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER); detailsPanel.addView(detailsArtwork, new LinearLayout.LayoutParams(-1, 0, 1));
        launchSummary.setTextColor(android.graphics.Color.WHITE); launchSummary.setTextSize(12); detailsPanel.addView(launchSummary);
        addButton(detailsPanel, play); addButton(detailsPanel, modSelect); addButton(detailsPanel, profileSettings);
        TextView hints = label("A SELECT    B BACK    D-PAD NAVIGATE", 10); hints.setBackgroundColor(0xff332b25); root.addView(hints);
        selector.setVisibility(android.view.View.GONE); root.addView(selector, new LinearLayout.LayoutParams(0, 0));
        setContentView(root);
    }
    private void showSection(int section) {
        currentSection = section; for (int i = 0; i < navigation.size(); i++) navigation.get(i).setSelected(i == section); contentPanel.removeAllViews();
        contentPanel.addView(label(new String[]{"GAME LIBRARY", "MOD LIBRARY", "GAME PACKS", "SETTINGS", "ABOUT"}[section], 18));
        ScrollView scroll = new ScrollView(this); contentPanel.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout panel = new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL); scroll.addView(panel);
        if (section == 0) {
            LinearLayout actions = new LinearLayout(this); panel.addView(actions);
            for (Button b : new Button[]{folder, rescan, files}) { if (b.getParent() instanceof android.view.ViewGroup) ((android.view.ViewGroup)b.getParent()).removeView(b); styleButton(b, false); actions.addView(b, new LinearLayout.LayoutParams(0, dp(44), 1)); }
            if (games.isEmpty()) panel.addView(label("Your library is empty. Import a game to begin.", 14));
            for (int i = 0; i < games.size(); i++) {
                final int index = i; ManagedGames.Game game = games.get(i);
                LinearLayout row = new LinearLayout(this); row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                android.widget.ImageView image = new android.widget.ImageView(this); image.setImageDrawable(artwork(coverName(game))); image.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER); row.addView(image, new LinearLayout.LayoutParams(dp(80), dp(80)));
                Button choose = new Button(this); choose.setText(game.wad.getName()); styleButton(choose, false); choose.setOnClickListener(v -> selector.setSelection(index)); row.addView(choose, new LinearLayout.LayoutParams(0, dp(55), 1)); panel.addView(row);
            }
        } else if (section == 1) { addButton(panel, modImport); Button chooseMods = new Button(this); chooseMods.setText("Select mods"); chooseMods.setOnClickListener(v -> selectMods()); addButton(panel, chooseMods); for (ManagedGames.Game mod : ManagedGames.listMods(modLibrary())) panel.addView(label(mod.wad.getName(), 14)); }
        else if (section == 2) { addButton(panel, packButton); Button options = new Button(this); options.setText("Pack audio and frame cap"); options.setOnClickListener(v -> showProfileSettings()); addButton(panel, options); panel.addView(label("Packs are saved per base game.", 14)); }
        else if (section == 3) { addButton(panel, touchSettings); addButton(panel, editLayout); Button options = new Button(this); options.setText("Pack audio and frame cap"); options.setOnClickListener(v -> showProfileSettings()); addButton(panel, options); }
        else panel.addView(label("UNBOUND\nPowered by UZDoom", 16));
        if (status.getParent() instanceof android.view.ViewGroup) ((android.view.ViewGroup)status.getParent()).removeView(status);
        status.setTextColor(0xffd9c9b8); status.setTextSize(12); panel.addView(status); addButton(panel, cancel);
    }
    private static String message(Exception e) { return e.getMessage() == null ? e.toString() : e.getMessage(); }
    private void showGames(String text) {
        status.setText(text); folder.setEnabled(!busy); files.setEnabled(!busy);
        rescan.setEnabled(!busy && getPreferences(MODE_PRIVATE).contains("game_folder"));
        cancel.setEnabled(busy && !cancelImport.get());
        selector.setEnabled(!busy && !games.isEmpty()); play.setEnabled(!busy && !games.isEmpty());
        touchSettings.setEnabled(!busy); editLayout.setEnabled(!busy);
        modImport.setEnabled(!busy); modSelect.setEnabled(!busy && !games.isEmpty());
        packButton.setEnabled(!busy && !games.isEmpty()); profileSettings.setEnabled(!busy && !games.isEmpty());
        updateLaunchSummary();
    }
    private void updateLaunchSummary() {
        if (launchSummary == null || selector == null) return;
        ManagedGames.Game game = selectedGame();
        if (game == null) { launchSummary.setText("No base game selected"); if (detailsArtwork != null) detailsArtwork.setImageDrawable(null); return; }
        launchSummary.setText(game.wad.getName() + "\nEngine: UZDoom\nProfile: " + currentPackName(game) + "\nActive mods: " + selectedMods(game).size());
        if (detailsArtwork != null) detailsArtwork.setImageDrawable(artwork(coverName(game)));
    }
    private void refresh(String text) {
        games.clear(); games.addAll(ManagedGames.list(library()));
        selector.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, games));
        showGames(text);
        if (contentPanel != null) showSection(currentSection);
    }
    private static final class Source {
        final Uri uri; final String name; final long size;
        Source(Uri uri, String name, long size) { this.uri = uri; this.name = name; this.size = size; }
    }
    private Source querySource(Uri uri) throws IOException {
        String[] projection = {OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
        try (Cursor c = getContentResolver().query(uri, projection, null, null, null)) {
            if (c == null || !c.moveToFirst()) throw new IOException("Cannot read selected document metadata");
            return new Source(uri, c.getString(0), c.isNull(1) ? -1 : c.getLong(1));
        }
    }
    private ArrayList<Source> folderSources(Uri tree) throws IOException {
        ArrayList<Source> result = new ArrayList<>();
        Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree));
        String[] columns = {DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_SIZE, DocumentsContract.Document.COLUMN_MIME_TYPE};
        try (Cursor c = getContentResolver().query(children, columns, null, null, null)) {
            if (c == null) throw new IOException("Cannot read selected folder");
            while (c.moveToNext()) {
                String id = c.getString(0), name = c.getString(1), type = c.getString(3);
                if (id != null && name != null && ManagedGames.supportedName(name) &&
                    !DocumentsContract.Document.MIME_TYPE_DIR.equals(type))
                    result.add(new Source(DocumentsContract.buildDocumentUriUsingTree(tree, id), name,
                        c.isNull(2) ? -1 : c.getLong(2)));
            }
        }
        return result;
    }
    private void importSources(Uri tree, ArrayList<Uri> selected, boolean mods) {
        cancelImport.set(false); busy = true; showGames("Reading selected documents…");
        new Thread(() -> {
            int imported = 0; ArrayList<String> errors = new ArrayList<>();
            try {
                ArrayList<Source> sources = new ArrayList<>();
                if (tree != null) sources.addAll(folderSources(tree));
                else for (Uri uri : selected) {
                    try { sources.add(querySource(uri)); } catch (Exception e) { errors.add(message(e)); }
                }
                if (sources.isEmpty()) errors.add("No WAD or PK3 game files found");
                for (Source source : sources) {
                    if (cancelImport.get()) { errors.add("Import cancelled"); break; }
                    try (InputStream in = getContentResolver().openInputStream(source.uri)) {
                        if (in == null) throw new IOException("Cannot open document");
                        final long[] last = {0};
                        ManagedGames.Progress progress = bytes -> {
                            if (cancelImport.get()) throw new InterruptedIOException("Import cancelled");
                            if (bytes - last[0] >= 1024 * 1024) {
                                last[0] = bytes;
                                runOnUiThread(() -> { if (!isDestroyed()) status.setText("Importing " + source.name + ": " + (bytes / 1048576) + " MB"); });
                            }
                        };
                        ManagedGames.Game game = mods ? ManagedGames.importMod(modLibrary(), source.name, in, source.size, progress)
                            : ManagedGames.importGame(library(), source.name, in, source.size, progress);
                        Log.i(TAG, "Imported " + game.wad.getName() + ", " + game.info.size + " bytes, preliminary identification " + game.info.name + ", SHA-256 " + game.hash);
                        imported++;
                    } catch (Exception e) { errors.add(source.name + ": " + message(e)); }
                    if (cancelImport.get()) break;
                }
            } catch (Exception e) { errors.add(message(e)); }
            final String result = "Imported or verified " + imported + (mods ? " mod(s)." : " game(s).") +
                (errors.isEmpty() ? "" : "\n" + android.text.TextUtils.join("\n", errors));
            runOnUiThread(() -> { if (!isDestroyed()) { busy = false; refresh(result); } });
        }, "iwad-import").start();
    }
    private SeekBar settingSlider(LinearLayout panel, String label, int min, int max, int value) {
        TextView title = new TextView(this); panel.addView(title);
        SeekBar slider = new SeekBar(this); slider.setMax(max - min); slider.setProgress(Math.max(0, Math.min(max - min, value - min)));
        slider.setTag(title);
        title.setText(label + ": " + (slider.getProgress() + min) + "%");
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) { title.setText(label + ": " + (progress + min) + "%"); }
            public void onStartTrackingTouch(SeekBar bar) { }
            public void onStopTrackingTouch(SeekBar bar) { }
        });
        panel.addView(slider); return slider;
    }
    private void showTouchSettings() {
        android.content.SharedPreferences prefs = getPreferences(MODE_PRIVATE);
        LinearLayout panel = new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL);
        int pad = (int)(16 * getResources().getDisplayMetrics().density); panel.setPadding(pad, 0, pad, 0);
        SeekBar opacity = settingSlider(panel, "Opacity", 5, 100, prefs.getInt("touch.opacity", 35));
        SeekBar size = settingSlider(panel, "Control size", 50, 200, prefs.getInt("touch.size", 100));
        SeekBar sensitivity = settingSlider(panel, "Aim sensitivity", 5, 400, prefs.getInt("touch.sensitivity", 100));
        SeekBar aimVertical = settingSlider(panel, "Vertical aim relative to horizontal", 5, 400, prefs.getInt("touch.aim_vertical", 100));
        SeekBar aimStart = settingSlider(panel, "Swipe area starts from left", 0, 100, prefs.getInt("touch.aim_start", 45));
        android.widget.CheckBox invertVertical = new android.widget.CheckBox(this); invertVertical.setText("Invert vertical swipe");
        invertVertical.setChecked(prefs.getBoolean("touch.invert_vertical", false)); panel.addView(invertVertical);
        android.widget.CheckBox floating = new android.widget.CheckBox(this); floating.setText("Floating movement stick");
        floating.setChecked(prefs.getBoolean("touch.floating", false)); panel.addView(floating);
        android.widget.CheckBox debugInput = new android.widget.CheckBox(this); debugInput.setText("Debug input trace (logcat)");
        debugInput.setChecked(prefs.getBoolean("touch.debug", false)); panel.addView(debugInput);
        SeekBar turnSpeed = settingSlider(panel, "Turn speed", 5, 400, prefs.getInt("touch.turn_speed", 100));
        SeekBar moveSpeed = settingSlider(panel, "Movement sensitivity", 5, 400, prefs.getInt("touch.move_sensitivity", 100));
        SeekBar runOn = settingSlider(panel, "Run starts", 1, 100, prefs.getInt("touch.run_on", 80));
        SeekBar runOff = settingSlider(panel, "Run stops", 0, 100, prefs.getInt("touch.run_off", 72));
        SeekBar deadzone = settingSlider(panel, "Stick deadzone", 0, 85, prefs.getInt("touch.deadzone", 15));
        TextView modeTitle = new TextView(this); modeTitle.setText("Movement mode"); panel.addView(modeTitle);
        Spinner mode = new Spinner(this);
        mode.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
            new String[]{"Classic: move and turn", "Modern: move and strafe"}));
        mode.setSelection(Math.max(0, Math.min(1, prefs.getInt("touch.mode", 0)))); panel.addView(mode);
        TextView skinTitle = new TextView(this); skinTitle.setText("Overlay skin"); panel.addView(skinTitle);
        Spinner skin = new Spinner(this);
        skin.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
            new String[]{"Classic", "Tabler Outline"}));
        skin.setSelection(Math.max(0, Math.min(1, prefs.getInt("touch.skin", prefs.getBoolean("touch.configured", false) ? 0 : 1)))); panel.addView(skin);
        TextView title = new TextView(this); title.setText("Overlay visibility"); panel.addView(title);
        Spinner visibility = new Spinner(this);
        visibility.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
            new String[]{"Automatic with controller", "Always visible", "Disable gameplay touch", "Hidden buttons, swipe aim enabled"}));
        visibility.setSelection(Math.max(0, Math.min(3, prefs.getInt("touch.visibility", 0)))); panel.addView(visibility);
        ScrollView scroll = new ScrollView(this); scroll.addView(panel);
        new AlertDialog.Builder(this).setTitle("Touch controls").setView(scroll)
            .setPositiveButton("Save", (dialog, which) -> prefs.edit().putBoolean("touch.configured", true)
                .putInt("touch.opacity", opacity.getProgress() + 5).putInt("touch.size", size.getProgress() + 50)
                .putInt("touch.sensitivity", sensitivity.getProgress() + 5)
                .putInt("touch.aim_vertical", aimVertical.getProgress() + 5).putBoolean("touch.invert_vertical", invertVertical.isChecked())
                .putInt("touch.aim_start", aimStart.getProgress())
                .putBoolean("touch.floating", floating.isChecked()).putBoolean("touch.debug", debugInput.isChecked())
                .putInt("touch.turn_speed", turnSpeed.getProgress() + 5).putInt("touch.deadzone", deadzone.getProgress())
                .putInt("touch.move_sensitivity", moveSpeed.getProgress() + 5).putInt("touch.run_on", runOn.getProgress() + 1)
                .putInt("touch.run_off", Math.min(runOff.getProgress(), runOn.getProgress() + 1))
                .putInt("touch.mode", mode.getSelectedItemPosition())
                .putInt("touch.skin", skin.getSelectedItemPosition())
                .putInt("touch.visibility", visibility.getSelectedItemPosition()).apply())
            .setNeutralButton("Restore defaults", (dialog, which) -> prefs.edit().putBoolean("touch.configured", true)
                .putInt("touch.opacity", 35).putInt("touch.size", 100).putInt("touch.sensitivity", 100)
                .putInt("touch.aim_vertical", 100).putBoolean("touch.invert_vertical", false).putBoolean("touch.floating", false).putBoolean("touch.debug", false)
                .putInt("touch.aim_start", 45)
                .putInt("touch.turn_speed", 100).putInt("touch.deadzone", 15).putInt("touch.mode", 0)
                .putInt("touch.move_sensitivity", 100).putInt("touch.run_on", 80).putInt("touch.run_off", 72)
                .putInt("touch.skin", 1)
                .putInt("touch.visibility", 0).apply())
            .setNegativeButton("Cancel", null).show();
    }
    private TouchLayout loadTouchLayout() {
        android.content.SharedPreferences prefs = getPreferences(MODE_PRIVATE);
        TouchLayout layout = new TouchLayout();
        for (int i = 0; i < TouchLayout.NAMES.length; i++) {
            layout.x[i] = TouchLayout.clamp(prefs.getInt("layout." + TouchLayout.NAMES[i] + ".x", layout.x[i]));
            layout.y[i] = TouchLayout.clamp(prefs.getInt("layout." + TouchLayout.NAMES[i] + ".y", layout.y[i]));
            layout.scale[i] = Math.max(50, Math.min(200, prefs.getInt("layout." + TouchLayout.NAMES[i] + ".scale", 100)));
            layout.opacity[i] = Math.max(5, Math.min(100, prefs.getInt("layout." + TouchLayout.NAMES[i] + ".opacity", 100)));
            layout.enabled[i] = prefs.getBoolean("layout." + TouchLayout.NAMES[i] + ".enabled", true);
        }
        return layout;
    }
    private void saveTouchLayout(TouchLayout layout) {
        android.content.SharedPreferences.Editor edit = getPreferences(MODE_PRIVATE).edit().putBoolean("layout.configured", true);
        for (int i = 0; i < TouchLayout.NAMES.length; i++) {
            edit.putInt("layout." + TouchLayout.NAMES[i] + ".x", TouchLayout.clamp(layout.x[i]));
            edit.putInt("layout." + TouchLayout.NAMES[i] + ".y", TouchLayout.clamp(layout.y[i]));
            edit.putInt("layout." + TouchLayout.NAMES[i] + ".scale", Math.max(50, Math.min(200, layout.scale[i])));
            edit.putInt("layout." + TouchLayout.NAMES[i] + ".opacity", Math.max(5, Math.min(100, layout.opacity[i])));
            edit.putBoolean("layout." + TouchLayout.NAMES[i] + ".enabled", layout.enabled[i]);
        }
        edit.apply();
    }
    private void showTouchLayout() {
        TouchLayout layout = loadTouchLayout();
        TouchLayoutView preview = new TouchLayoutView(this, layout);
        android.content.SharedPreferences skinPrefs = getPreferences(MODE_PRIVATE);
        preview.setSkin(skinPrefs.getInt("touch.skin", skinPrefs.getBoolean("touch.configured", false) ? 0 : 1));
        android.content.SharedPreferences prefs = getPreferences(MODE_PRIVATE);
        LinearLayout panel = new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL);
        panel.addView(preview);
        TextView selected = new TextView(this); selected.setText("Tap a control to adjust it"); panel.addView(selected);
        SeekBar global = settingSlider(panel, "Global opacity", 5, 100, prefs.getInt("touch.opacity", 35));
        SeekBar scale = settingSlider(panel, "Selected size", 50, 200, 100);
        SeekBar opacity = settingSlider(panel, "Selected opacity", 5, 100, 100);
        android.widget.CheckBox enabled = new android.widget.CheckBox(this); enabled.setText("Selected control enabled");
        enabled.setEnabled(false); panel.addView(enabled);
        TextView catalogueLabel = new TextView(this); catalogueLabel.setText("Control catalogue"); panel.addView(catalogueLabel);
        Spinner catalogue = new Spinner(this);
        catalogue.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, TouchLayout.LABELS));
        panel.addView(catalogue);
        preview.setPreviewOpacity(global.getProgress() + 5);
        preview.setPreviewSize(prefs.getInt("touch.size", 100));
        preview.setSelectionListener(index -> { selected.setText(TouchLayout.LABELS[index]); scale.setProgress(layout.scale[index] - 50); opacity.setProgress(layout.opacity[index] - 5); enabled.setEnabled(true); enabled.setChecked(layout.enabled[index]); if (catalogue.getSelectedItemPosition() != index) catalogue.setSelection(index); });
        catalogue.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int index, long id) { if (preview.selected() != index) preview.select(index); }
            public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });
        enabled.setOnClickListener(v -> { int i = preview.selected(); if (i >= 0) { layout.enabled[i] = enabled.isChecked(); preview.invalidate(); } });
        scale.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int p, boolean user) { ((TextView)b.getTag()).setText("Selected size: " + (p + 50) + "%"); if (user && preview.selected() >= 0) { layout.scale[preview.selected()] = p + 50; preview.invalidate(); } }
            public void onStartTrackingTouch(SeekBar b) { } public void onStopTrackingTouch(SeekBar b) { }
        });
        opacity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int p, boolean user) { ((TextView)b.getTag()).setText("Selected opacity: " + (p + 5) + "%"); if (user && preview.selected() >= 0) { layout.opacity[preview.selected()] = p + 5; preview.invalidate(); } }
            public void onStartTrackingTouch(SeekBar b) { } public void onStopTrackingTouch(SeekBar b) { }
        });
        global.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int p, boolean user) { ((TextView)b.getTag()).setText("Global opacity: " + (p + 5) + "%"); preview.setPreviewOpacity(p + 5); }
            public void onStartTrackingTouch(SeekBar b) { } public void onStopTrackingTouch(SeekBar b) { }
        });
        Button resetSelected = new Button(this); resetSelected.setText("Reset selected control");
        resetSelected.setOnClickListener(v -> { int i = preview.selected(); if (i >= 0) { layout.reset(i); enabled.setChecked(true); scale.setProgress(50); opacity.setProgress(95); preview.invalidate(); } });
        panel.addView(resetSelected);
        Button resetAll = new Button(this); resetAll.setText("Reset all controls");
        resetAll.setOnClickListener(v -> {
            layout.resetAll();
            global.setProgress(30); scale.setProgress(50); opacity.setProgress(95); enabled.setChecked(true); preview.invalidate();
        });
        panel.addView(resetAll);
        ScrollView scroll = new ScrollView(this); scroll.addView(panel);
        new AlertDialog.Builder(this).setTitle("Drag controls to reposition")
            .setView(scroll).setPositiveButton("Save", (dialog, which) -> { saveTouchLayout(layout); prefs.edit().putBoolean("touch.configured", true).putInt("touch.skin", skinPrefs.getInt("touch.skin", skinPrefs.getBoolean("touch.configured", false) ? 0 : 1)).putInt("touch.opacity", global.getProgress() + 5).apply(); })
            .setNegativeButton("Cancel", null).show();
    }
    private String[] touchArguments() {
        android.content.SharedPreferences prefs = getPreferences(MODE_PRIVATE);
        ArrayList<String> args = new ArrayList<>();
        if (prefs.getBoolean("touch.configured", false)) java.util.Collections.addAll(args,
            TouchOptions.arguments(prefs.getInt("touch.opacity", 35), prefs.getInt("touch.size", 100),
                prefs.getInt("touch.sensitivity", 100), prefs.getInt("touch.visibility", 0),
                prefs.getInt("touch.mode", 0), prefs.getInt("touch.turn_speed", 100), prefs.getInt("touch.deadzone", 15),
                prefs.getInt("touch.move_sensitivity", 100), prefs.getInt("touch.run_on", 80), prefs.getInt("touch.run_off", 72),
                prefs.getBoolean("touch.floating", false), prefs.getInt("touch.aim_vertical", 100), prefs.getBoolean("touch.invert_vertical", false),
                prefs.getInt("touch.aim_start", 45)));
        if (prefs.getBoolean("layout.configured", false)) java.util.Collections.addAll(args, loadTouchLayout().arguments());
        args.add("+touch_skin"); args.add(Integer.toString(Math.max(0, Math.min(1, prefs.getInt("touch.skin", prefs.getBoolean("touch.configured", false) ? 0 : 1)))));
        args.add("+touch_debug"); args.add(prefs.getBoolean("touch.debug", false) ? "true" : "false");
        return args.toArray(new String[0]);
    }
    private ManagedGames.Game selectedGame() {
        int index = selector.getSelectedItemPosition();
        return index < 0 || index >= games.size() ? null : games.get(index);
    }
    private String currentPack(ManagedGames.Game game) {
        android.content.SharedPreferences prefs = getPreferences(MODE_PRIVATE);
        String id = prefs.getString("pack.current." + game.hash, "");
        if (id == null || !id.matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}") ||
            !ModSelection.decode(prefs.getString("pack.ids." + game.hash, "")).contains(id)) return "";
        return id;
    }
    private String currentPackName(ManagedGames.Game game) {
        String id = currentPack(game);
        return id.isEmpty() ? "Default" : getPreferences(MODE_PRIVATE).getString("pack.name." + game.hash + "." + id, "Unnamed pack");
    }
    private String profileOptionsKey(ManagedGames.Game game) { return "options." + game.hash + "." + currentPack(game); }
    private String[] profileArguments(ManagedGames.Game game) {
        android.content.SharedPreferences prefs = getPreferences(MODE_PRIVATE); String key = profileOptionsKey(game);
        if (!prefs.getBoolean(key + ".configured", false)) return new String[0];
        return ProfileOptions.arguments(prefs.getInt(key + ".master", 50), prefs.getInt(key + ".effects", 100),
            prefs.getInt(key + ".music", 100), prefs.getInt(key + ".fps", 0));
    }
    private void showProfileSettings() {
        ManagedGames.Game game = selectedGame(); if (game == null || busy) return;
        android.content.SharedPreferences prefs = getPreferences(MODE_PRIVATE); String key = profileOptionsKey(game);
        LinearLayout panel = new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL);
        int pad = (int)(16 * getResources().getDisplayMetrics().density); panel.setPadding(pad, 0, pad, 0);
        SeekBar master = settingSlider(panel, "Master volume", 0, 100, prefs.getInt(key + ".master", 50));
        SeekBar effects = settingSlider(panel, "Effects volume", 0, 100, prefs.getInt(key + ".effects", 100));
        SeekBar music = settingSlider(panel, "Music volume", 0, 100, prefs.getInt(key + ".music", 100));
        TextView label = new TextView(this); label.setText("Frame cap"); panel.addView(label);
        Spinner fps = new Spinner(this); fps.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
            new String[]{"Engine default", "60 FPS", "30 FPS"}));
        fps.setSelection(Math.max(0, Math.min(2, prefs.getInt(key + ".fps", 0)))); panel.addView(fps);
        ScrollView scroll = new ScrollView(this); scroll.addView(panel);
        new AlertDialog.Builder(this).setTitle("Audio and frame cap: " + currentPackName(game)).setView(scroll)
            .setPositiveButton("Save", (dialog, which) -> prefs.edit().putBoolean(key + ".configured", true)
                .putInt(key + ".master", master.getProgress()).putInt(key + ".effects", effects.getProgress())
                .putInt(key + ".music", music.getProgress()).putInt(key + ".fps", fps.getSelectedItemPosition()).apply())
            .setNeutralButton("Restore defaults", (dialog, which) -> prefs.edit().putBoolean(key + ".configured", true)
                .putInt(key + ".master", 50).putInt(key + ".effects", 100).putInt(key + ".music", 100).putInt(key + ".fps", 0).apply())
            .setNegativeButton("Cancel", null).show();
    }
    private String modPreference(ManagedGames.Game game) {
        String pack = currentPack(game);
        return "mods." + game.hash + (pack.isEmpty() ? "" : "." + pack);
    }
    private void managePacks() {
        ManagedGames.Game game = selectedGame(); if (game == null || busy) return;
        android.content.SharedPreferences prefs = getPreferences(MODE_PRIVATE);
        new AlertDialog.Builder(this).setTitle("Packs for " + game.wad.getName())
            .setItems(new String[]{"Choose pack", "Create pack", "Delete current pack", "Import manifest", "Export manifest"}, (dialog, action) -> {
                if (action == 0) {
                    ArrayList<String> ids = ModSelection.decode(prefs.getString("pack.ids." + game.hash, ""));
                    CharSequence[] names = new CharSequence[ids.size() + 1]; names[0] = "Default";
                    for (int i = 0; i < ids.size(); i++) names[i + 1] = prefs.getString("pack.name." + game.hash + "." + ids.get(i), "Unnamed pack");
                    new AlertDialog.Builder(this).setTitle("Choose pack").setItems(names, (pick, which) -> {
                        prefs.edit().putString("pack.current." + game.hash, which == 0 ? "" : ids.get(which - 1)).apply();
                        showGames("Selected pack: " + names[which]);
                    }).setNegativeButton("Cancel", null).show();
                } else if (action == 1) {
                    EditText input = new EditText(this); input.setSingleLine(true); input.setHint("Pack name");
                    new AlertDialog.Builder(this).setTitle("Create pack").setView(input)
                        .setPositiveButton("Create", (create, ignored) -> {
                            String name = input.getText().toString().trim();
                            if (name.isEmpty() || name.length() > 80 || name.chars().anyMatch(Character::isISOControl)) {
                                showGames("Pack name must be 1–80 characters without control characters."); return;
                            }
                            String id = UUID.randomUUID().toString();
                            ArrayList<String> ids = ModSelection.decode(prefs.getString("pack.ids." + game.hash, "")); ids.add(id);
                            prefs.edit().putString("pack.ids." + game.hash, ModSelection.encode(ids))
                                .putString("pack.name." + game.hash + "." + id, name)
                                .putString("pack.current." + game.hash, id).apply();
                            showGames("Created pack: " + name + ". Select its mods to continue.");
                        }).setNegativeButton("Cancel", null).show();
                } else if (action == 2) {
                    String id = currentPack(game);
                    if (id.isEmpty()) { showGames("The default pack cannot be deleted."); return; }
                    ArrayList<String> ids = ModSelection.decode(prefs.getString("pack.ids." + game.hash, "")); ids.remove(id);
                    String key = "options." + game.hash + "." + id;
                    prefs.edit().putString("pack.ids." + game.hash, ModSelection.encode(ids))
                        .remove("pack.name." + game.hash + "." + id).remove("mods." + game.hash + "." + id)
                        .remove(key + ".configured").remove(key + ".master").remove(key + ".effects")
                        .remove(key + ".music").remove(key + ".fps").remove("pack.current." + game.hash).apply();
                    showGames("Pack removed. Shared files and existing saves were retained.");
                } else if (action == 3) {
                    Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
                    try { startActivityForResult(intent, IMPORT_PACK); }
                    catch (Exception e) { showGames("Cannot open manifest picker: " + message(e)); }
                } else {
                    try {
                        ArrayList<String> hashes = new ArrayList<>();
                        for (String id : selectedMods(game)) {
                            int slash = id.indexOf('/'); if (slash < 0) throw new IOException("Invalid saved mod identity");
                            hashes.add(id.substring(0, slash));
                        }
                        pendingExport = new PackManifest(currentPackName(game), game.hash, hashes).encode();
                        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                            .setType("application/octet-stream").putExtra(Intent.EXTRA_TITLE, "unbound-pack.toml");
                        startActivityForResult(intent, EXPORT_PACK);
                    } catch (Exception e) { pendingExport = null; showGames("Cannot export pack: " + message(e)); }
                }
            }).setNegativeButton("Cancel", null).show();
    }
    private void importManifest(Uri uri) {
        busy = true; showGames("Reading pack manifest…"); cancel.setEnabled(false);
        new Thread(() -> {
            PackManifest manifest = null; ArrayList<String> ids = new ArrayList<>(); String error = null;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in == null) throw new IOException("Cannot open manifest");
                manifest = PackManifest.read(in);
                boolean baseFound = false;
                for (ManagedGames.Game game : ManagedGames.list(library())) if (game.hash.equals(manifest.base)) { baseFound = true; break; }
                if (!baseFound) throw new IOException("The required base game is not imported (SHA-256 " + manifest.base + ")");
                HashMap<String, String> byHash = new HashMap<>();
                for (ManagedGames.Game mod : ManagedGames.listMods(modLibrary())) if (!byHash.containsKey(mod.hash)) byHash.put(mod.hash, modId(mod));
                for (String hash : manifest.mods) {
                    String id = byHash.get(hash);
                    if (id == null) throw new IOException("A required mod is not imported (SHA-256 " + hash + ")");
                    ids.add(id);
                }
            } catch (Exception e) { error = message(e); }
            PackManifest result = manifest; String problem = error;
            runOnUiThread(() -> {
                if (isDestroyed()) return;
                busy = false;
                if (problem != null) { showGames("Cannot import pack: " + problem); return; }
                android.content.SharedPreferences prefs = getPreferences(MODE_PRIVATE); String id = UUID.randomUUID().toString();
                ArrayList<String> packs = ModSelection.decode(prefs.getString("pack.ids." + result.base, "")); packs.add(id);
                prefs.edit().putString("pack.ids." + result.base, ModSelection.encode(packs))
                    .putString("pack.name." + result.base + "." + id, result.name)
                    .putString("pack.current." + result.base, id)
                    .putString("mods." + result.base + "." + id, ModSelection.encode(ids)).apply();
                refresh("Imported pack: " + result.name);
                for (int i = 0; i < games.size(); i++) if (games.get(i).hash.equals(result.base)) { selector.setSelection(i); break; }
            });
        }, "pack-import").start();
    }
    private void exportManifest(Uri uri, String data) {
        busy = true; showGames("Writing pack manifest…"); cancel.setEnabled(false);
        new Thread(() -> {
            String error = null;
            try (java.io.OutputStream out = getContentResolver().openOutputStream(uri, "wt")) {
                if (out == null) throw new IOException("Cannot open destination");
                out.write(data.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            } catch (Exception e) { error = message(e); }
            String problem = error;
            runOnUiThread(() -> { if (!isDestroyed()) { busy = false; showGames(problem == null ? "Pack manifest exported." : "Cannot export pack: " + problem); } });
        }, "pack-export").start();
    }
    private static String modId(ManagedGames.Game mod) { return mod.hash + "/" + mod.wad.getName(); }
    private ArrayList<String> selectedMods(ManagedGames.Game game) {
        return ModSelection.decode(getPreferences(MODE_PRIVATE).getString(modPreference(game), ""));
    }
    private void selectMods() {
        int index = selector.getSelectedItemPosition();
        if (busy || index < 0 || index >= games.size()) return;
        ManagedGames.Game game = games.get(index);
        ArrayList<ManagedGames.Game> available = ManagedGames.listMods(modLibrary());
        ArrayList<String> chosen = selectedMods(game);
        CharSequence[] labels = new CharSequence[available.size()]; boolean[] checked = new boolean[available.size()];
        for (int i = 0; i < available.size(); i++) {
            ManagedGames.Game mod = available.get(i); int order = chosen.indexOf(modId(mod));
            labels[i] = (order >= 0 ? (order + 1) + ". " : "") + mod.wad.getName(); checked[i] = order >= 0;
        }
        new AlertDialog.Builder(this).setTitle("Mods for " + currentPackName(game) + " (patches apply last)")
            .setMultiChoiceItems(labels, checked, (dialog, which, isChecked) -> {
                ModSelection.set(chosen, modId(available.get(which)), isChecked);
            }).setPositiveButton("Save", (dialog, which) -> {
                getPreferences(MODE_PRIVATE).edit().putString(modPreference(game), ModSelection.encode(chosen)).apply();
                showGames("Saved " + chosen.size() + " selected mod(s) in load order.");
            }).setNeutralButton("Clear all", (dialog, which) -> {
                getPreferences(MODE_PRIVATE).edit().remove(modPreference(game)).apply();
                showGames("Cleared selected mods.");
            }).setNegativeButton("Cancel", null).show();
    }
    private void startSelectedGame() {
        int selected = selector.getSelectedItemPosition();
        if (busy || selected < 0 || selected >= games.size()) return;
        ManagedGames.Game game = games.get(selected);
        if (game.info.needsBase) {
            showGames("This WAD appears to be a mod and needs a base game. Import it as a mod and select a base game.");
            return;
        }
        ArrayList<String> requestedMods = selectedMods(game);
        String packId = currentPack(game);
        String[] touchOptions = touchArguments();
        String[] profileOptions = profileArguments(game);
        String session = UUID.randomUUID().toString();
        Log.i(TAG, "session=" + session + " phase=PREPARING iwad_sha256=" + game.hash);
        busy = true; showGames("Preparing " + game.info.name + "…"); cancel.setEnabled(false);
        new Thread(() -> {
            String error = null; ArrayList<String> modPaths = new ArrayList<>(); File profile = new File(getFilesDir(), "profiles/" + ModSelection.packProfileId(game.hash, requestedMods, packId));
            File saves = new File(profile, "saves"), config = new File(profile, "uzdoom.ini");
            try (EngineLock engineLock = EngineLock.acquire(getFilesDir(), 15000)) {
                if (!saves.isDirectory() && !saves.mkdirs()) throw new IOException("Cannot create save directory");
                File oldConfig = new File(getFilesDir(), "uzdoom.ini");
                if (!config.exists() && oldConfig.isFile()) try (InputStream in = new FileInputStream(oldConfig)) { AtomicFiles.copy(in, config); }
                String[] resources = getAssets().list("engine");
                if (resources == null) throw new IOException("Engine resources are missing from the APK");
                java.util.List<String> names = java.util.Arrays.asList(resources);
                for (String required : new String[]{"uzdoom.pk3", "game_support.pk3", "lights.pk3", "uzdoom.sf2"})
                    if (!names.contains(required)) throw new IOException("Missing engine resource: " + required);
                for (String name : resources) {
                    if (!name.matches("[A-Za-z0-9_.-]+")) throw new IOException("Invalid engine resource name");
                    File target = new File(getFilesDir(), name);
                    String expected;
                    try (InputStream in = getAssets().open("engine/" + name)) { expected = ManagedGames.hash(in); }
                    if (!target.isFile() || !expected.equals(ManagedGames.hash(target))) {
                        try (InputStream in = getAssets().open("engine/" + name)) { AtomicFiles.copy(in, target); }
                        if (!expected.equals(ManagedGames.hash(target))) throw new IOException("Engine resource checksum mismatch: " + name);
                    }
                }
                if (!game.hash.equals(ManagedGames.hash(game.wad))) throw new IOException("Game checksum changed; reimport it");
                WadInfo.read(game.wad);
                HashMap<String, ManagedGames.Game> available = new HashMap<>();
                for (ManagedGames.Game mod : ManagedGames.listMods(modLibrary())) available.put(modId(mod), mod);
                for (String id : requestedMods) {
                    ManagedGames.Game mod = available.get(id);
                    if (mod == null) throw new IOException("A selected mod is missing; reimport it or update the selection");
                    if (!mod.hash.equals(ManagedGames.hash(mod.wad))) throw new IOException("Mod checksum changed: " + mod.wad.getName());
                    modPaths.add(mod.wad.getAbsolutePath());
                }
            } catch (Exception e) { error = message(e); }
            final String problem = error;
            runOnUiThread(() -> {
                if (isDestroyed()) return;
                busy = false; showGames(problem == null ? "Starting game…" : "Cannot prepare game: " + problem);
                if (problem == null) {
                    Log.i(TAG, "session=" + session + " phase=STARTING iwad_sha256=" + game.hash);
                    Intent intent = new Intent(this, GameActivity.class).putExtra("iwad", game.wad.getAbsolutePath())
                        .putExtra("config", config.getAbsolutePath()).putExtra("saves", saves.getAbsolutePath())
                        .putExtra("mods", modPaths.toArray(new String[0])).putExtra("touch_options", touchOptions).putExtra("profile_options", profileOptions)
                        .putExtra("session", session);
                    gameStarting = true; busy = true; showGames("Game is running or starting…");
                    try { startActivityForResult(intent, RUN_GAME); }
                    catch (RuntimeException e) { gameStarting = false; busy = false; showGames("Cannot start game: " + message(e)); }
                }
            });
        }, "game-prepare").start();
    }
    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (pendingExport != null) out.putString("pending_export", pendingExport);
        out.putBoolean("game_starting", gameStarting);
    }
    @Override protected void onDestroy() {
        cancelImport.set(true);
        super.onDestroy();
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == RUN_GAME) {
            gameStarting = false; busy = false;
            String engineError = data == null ? null : data.getStringExtra("engine_error");
            showGames(engineError == null ? "Game closed. You can select a game to play again." : "Game failed: " + engineError);
            return;
        }
        if (result != RESULT_OK || data == null) { if (request == EXPORT_PACK) pendingExport = null; return; }
        if (request == IMPORT_PACK && data.getData() != null) { importManifest(data.getData()); return; }
        if (request == EXPORT_PACK && data.getData() != null) {
            String manifest = pendingExport; pendingExport = null;
            if (manifest == null) showGames("Export context was lost; please retry.");
            else exportManifest(data.getData(), manifest);
            return;
        }
        if (request == SELECT_FOLDER && data.getData() != null) {
            Uri tree = data.getData();
            try { getContentResolver().takePersistableUriPermission(tree, Intent.FLAG_GRANT_READ_URI_PERMISSION); }
            catch (SecurityException e) { showGames("Cannot retain folder access: " + message(e)); return; }
            getPreferences(MODE_PRIVATE).edit().putString("game_folder", tree.toString()).apply();
            importSources(tree, null, false);
        } else if (request == SELECT_FILES || request == SELECT_MODS) {
            ArrayList<Uri> uris = new ArrayList<>(); ClipData clip = data.getClipData();
            if (clip != null) for (int i = 0; i < clip.getItemCount(); i++) uris.add(clip.getItemAt(i).getUri());
            else if (data.getData() != null) uris.add(data.getData());
            if (!uris.isEmpty()) importSources(null, uris, request == SELECT_MODS);
        }
    }
}
