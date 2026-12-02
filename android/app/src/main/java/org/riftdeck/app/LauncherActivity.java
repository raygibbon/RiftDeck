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
    private static final int SELECT_FOLDER = 0x5244, SELECT_FILES = 0x5245, SELECT_MODS = 0x5246, IMPORT_PACK = 0x5247, EXPORT_PACK = 0x5248, RUN_GAME = 0x5249, SELECT_ARTWORK = 0x524a, SELECT_MOD_FOLDER = 0x524b;
    private static final String TAG = "Unbound";
    private final ArrayList<ManagedGames.Game> games = new ArrayList<>();
    private TextView status, launchSummary;
    private String selectedId;
    private final ArrayList<android.view.View> gameCards = new ArrayList<>();
    private Button folder, rescan, files, modImport, modSelect, packButton, profileSettings, touchSettings, editLayout, play, cancel;
    private final AtomicBoolean cancelImport = new AtomicBoolean();
    private LinearLayout contentPanel, detailsPanel, gameGrid;
    private android.widget.ImageView detailsArtwork;
    private int currentSection;
    private UnboundTheme theme;
    private ArtworkOverrides overrides;
    private String pendingArtworkKind, pendingArtworkHash;
    private final ArrayList<Button> navigation = new ArrayList<>();
    private final java.util.HashSet<Integer> controllerDown = new java.util.HashSet<>();
    private boolean busy;
    private boolean gameStarting;
    private ContentCatalog catalog;
    private android.os.CancellationSignal scanCancel;
    private String pendingExport;
    private File library() { return new File(getFilesDir(), "iwads"); }
    private File modLibrary() { return new File(getFilesDir(), "mods"); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        theme = new UnboundTheme(this); overrides = new ArtworkOverrides(this); catalog = new ContentCatalog(this);
        if (state != null) { pendingArtworkKind = state.getString("art_kind"); pendingArtworkHash = state.getString("art_hash"); }
        selectedId = state != null ? state.getString("selected_game") : getPreferences(MODE_PRIVATE).getString("selected_game", null);
        if (state != null) { pendingExport = state.getString("pending_export"); currentSection = state.getInt("section", 0); }
        if (state != null) { gameStarting = state.getBoolean("game_starting"); busy = gameStarting; }
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int)(24 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);
        status = new TextView(this); status.setTextSize(18); layout.addView(status);
        folder = new Button(this); folder.setText("Add Games Folder");
        folder.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            try { startActivityForResult(intent, SELECT_FOLDER); }
            catch (Exception e) { showGames("Cannot open folder picker: " + message(e)); }
        });
        layout.addView(folder);
        rescan = new Button(this); rescan.setText("Rescan Library");
        rescan.setOnClickListener(v -> scanFolders(catalog.folders()));
        layout.addView(rescan);
        files = new Button(this); files.setText("Add File");
        files.setOnClickListener(v -> selectDocuments(SELECT_FILES));
        layout.addView(files);
        modImport = new Button(this); modImport.setText("Add Mods Folder");
        modImport.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            try { startActivityForResult(intent, SELECT_MOD_FOLDER); }
            catch (Exception e) { showGames("Cannot open folder picker: " + message(e)); }
        });
        layout.addView(modImport);
        touchSettings = new Button(this); touchSettings.setText("Touch controls");
        touchSettings.setOnClickListener(v -> showTouchSettings()); layout.addView(touchSettings);
        editLayout = new Button(this); editLayout.setText("Edit touch layout");
        editLayout.setOnClickListener(v -> showTouchLayout()); layout.addView(editLayout);
        packButton = new Button(this); packButton.setText("Game packs");
        packButton.setOnClickListener(v -> managePacks()); layout.addView(packButton);
        profileSettings = new Button(this); profileSettings.setText("Configure");
        profileSettings.setOnClickListener(v -> showProfileSettings()); layout.addView(profileSettings);
        modSelect = new Button(this); modSelect.setText("Mods");
        modSelect.setOnClickListener(v -> selectMods()); layout.addView(modSelect);
        cancel = new Button(this); cancel.setText("Cancel import");
        cancel.setOnClickListener(v -> { cancelImport.set(true); if (scanCancel != null) scanCancel.cancel(); cancel.setEnabled(false); status.setText("Cancelling import…"); });
        layout.addView(cancel);
        launchSummary = new TextView(this); layout.addView(launchSummary);
        play = new Button(this); play.setText("Play");
        play.setOnClickListener(v -> startSelectedGame()); layout.addView(play);
        layout.removeAllViews();
        buildLauncher();
        refresh("Choose a game, or import game files.");
    }
    private int dp(float value) { return theme.dp(value); }
    private android.graphics.drawable.Drawable artwork(String path) { return theme.artwork(path); }
    private String coverName(ManagedGames.Game game) {
        String path = theme.config.game(game.wad.getName());
        return path.isEmpty() ? theme.config.asset("fallback", "covers/unknown") : path;
    }
    private String modCoverName(String filename) {
        String path = theme.config.mod(filename);
        return path.isEmpty() ? theme.config.asset("fallback", "covers/unknown") : path;
    }
    private TextView label(String text, int size) { return theme.label(text, size); }
    private void styleButton(Button button, boolean primary) { theme.styleButton(button, primary); }
    private void addButton(LinearLayout parent, Button button) {
        if (button.getParent() instanceof android.view.ViewGroup) ((android.view.ViewGroup)button.getParent()).removeView(button);
        styleButton(button, button == play); LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(42)); lp.setMargins(dp(3), dp(3), dp(3), dp(3)); parent.addView(button, lp);
    }
    private void buildLauncher() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); if (theme.appearance.get("background_visible", true)) root.setBackground(theme.tiledStone()); else root.setBackgroundColor(0xff151210);
        android.widget.FrameLayout header = new android.widget.FrameLayout(this); header.setBackground(theme.asset("header", "backgrounds/hellscape"));
        android.widget.ImageView logo = new android.widget.ImageView(this); logo.setImageDrawable(theme.asset("logo", "branding/logo"));
        logo.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER); header.addView(logo, new android.widget.FrameLayout.LayoutParams(-1, -1));
        root.addView(header, new LinearLayout.LayoutParams(-1, dp(theme.appearance.get("header_height", theme.dimension("header_height", 88), 48, 150))));
        LinearLayout body = new LinearLayout(this); body.setOrientation(LinearLayout.HORIZONTAL); root.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
        int windowWidth = getResources().getDisplayMetrics().widthPixels;
        int navWidth = Math.min(dp(128), Math.max(dp(82), windowWidth * 16 / 100));
        int detailWidth = Math.min(dp(205), Math.max(dp(150), windowWidth * 24 / 100));
        ScrollView navScroll = new ScrollView(this); navScroll.setFillViewport(false); navScroll.setBackground(theme.panelBackground()); body.addView(navScroll, new LinearLayout.LayoutParams(navWidth, -1));
        LinearLayout nav = new LinearLayout(this); nav.setOrientation(LinearLayout.VERTICAL); nav.setPadding(dp(4), dp(3), dp(4), dp(3)); navScroll.addView(nav);
        String[] sections = {"Library", "Mods", "Game Packs", "Settings", "About"};
        String[] icons = {"library", "mods", "packs", "settings", "about"};
        int iconSize = theme.appearance.get("nav_icon_size", theme.dimension("nav_icon_width", 24), 16, 40);
        for (int i = 0; i < sections.length; i++) {
            final int section = i; Button b = new Button(this); b.setText(theme.appearance.get("nav_labels", true) ? sections[i] : "");
            b.setContentDescription(sections[i]); b.setMaxLines(2); b.setEllipsize(android.text.TextUtils.TruncateAt.END); b.setPadding(dp(6), dp(4), dp(6), dp(4)); b.setOnClickListener(v -> showSection(section)); styleButton(b, false);
            android.graphics.drawable.Drawable icon = artwork("icons/" + icons[i] + "_glyph");
            if (icon == null) icon = theme.asset("fallback", "covers/unknown");
            int availableIconWidth = Math.max(dp(16), navWidth - dp(theme.appearance.get("nav_labels", true) ? 72 : 20));
            int iconWidth = Math.min(dp(iconSize), availableIconWidth);
            if (icon != null) { int iconHeight = LauncherLayout.iconHeight(iconWidth, icon.getIntrinsicWidth(), icon.getIntrinsicHeight());
                icon.setBounds(0, 0, iconWidth, iconHeight); b.setCompoundDrawables(icon, null, null, null);
                int textHeight = (int)Math.ceil(2 * 13 * theme.appearance.get("font_size", 100, 75, 140) / 100f * getResources().getDisplayMetrics().scaledDensity);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Math.max(Math.max(dp(44), iconHeight + dp(12)), textHeight + dp(10))); lp.setMargins(dp(2), dp(2), dp(2), dp(2)); nav.addView(b, lp);
            } else nav.addView(b, new LinearLayout.LayoutParams(-1, dp(44)));
            navigation.add(b);
        }
        contentPanel = new LinearLayout(this); contentPanel.setOrientation(LinearLayout.VERTICAL); contentPanel.setBackground(theme.panelBackground()); contentPanel.setPadding(dp(12), dp(8), dp(12), dp(8)); body.addView(contentPanel, new LinearLayout.LayoutParams(0, -1, 1));
        detailsPanel = new LinearLayout(this); detailsPanel.setOrientation(LinearLayout.VERTICAL); detailsPanel.setBackground(theme.panelBackground()); detailsPanel.setPadding(dp(5), dp(4), dp(5), dp(4));
        body.addView(detailsPanel, new LinearLayout.LayoutParams(detailWidth, -1));
        detailsArtwork = new android.widget.ImageView(this); detailsArtwork.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER); detailsPanel.addView(detailsArtwork, new LinearLayout.LayoutParams(-1, 0, 1));
        launchSummary.setTextColor(android.graphics.Color.WHITE); launchSummary.setTextSize(12); detailsPanel.addView(launchSummary);
        addButton(detailsPanel, play); addButton(detailsPanel, modSelect); addButton(detailsPanel, profileSettings);
        TextView hints = label("A SELECT    B BACK    X MODS    Y OPTIONS    LB/RB SECTIONS    D-PAD NAVIGATE", 10); hints.setBackgroundColor(0xff332b25); if (theme.appearance.get("hints_visible", true)) root.addView(hints);
        contentPanel.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (right - left > 0 && right - left != oldRight - oldLeft && currentSection == 0) showSection(currentSection);
        });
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
            Button manageFolders = new Button(this); manageFolders.setText("Manage Folders"); manageFolders.setEnabled(!busy); manageFolders.setOnClickListener(v -> manageFolders()); addButton(panel, manageFolders);
            if (games.isEmpty()) panel.addView(label("Your library is empty. Add a games folder or file to begin.", 14));
            gameCards.clear();
            android.widget.GridLayout grid = new android.widget.GridLayout(this);
            int gridWidth = contentPanel.getWidth(); if (gridWidth == 0) gridWidth = Math.max(dp(140), getResources().getDisplayMetrics().widthPixels * 60 / 100);
            int coverDp = theme.appearance.get("cover_size", theme.dimension("cover_size", 104), 64, 150);
            int cellWidth = dp(coverDp + 26) + dp(6);
            int available = Math.max(1, gridWidth - contentPanel.getPaddingLeft() - contentPanel.getPaddingRight());
            int columns = LauncherLayout.columns(available, cellWidth, theme.appearance.get("grid_columns", 0, 0, 5)); grid.setColumnCount(columns); panel.addView(grid);
            for (ManagedGames.Game game : games) {
                LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setPadding(dp(4), dp(4), dp(4), dp(4));
                card.setFocusable(true); card.setClickable(true); card.setBackground(cardBackground()); card.setSelected(gameId(game).equals(selectedId));
                android.widget.ImageView image = new android.widget.ImageView(this); image.setImageDrawable(contentArtwork("game", game, coverName(game))); image.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
                int coverSize = theme.appearance.get("cover_size", theme.dimension("cover_size", 104), 64, 150);
                card.addView(image, new LinearLayout.LayoutParams(-1, dp(coverSize)));
                TextView name = label(overrides.name("game", game.hash, game.wad.getName()), 13); name.setMaxLines(2); name.setEllipsize(android.text.TextUtils.TruncateAt.END); card.addView(name);
                card.setContentDescription("Select " + game.wad.getName());
                card.setOnLongClickListener(v -> { contentMenu("game", game); return true; });
                card.setOnClickListener(v -> { if (!busy) { selectGame(game); for (android.view.View c : gameCards) c.setSelected(c == card); } });
                android.widget.GridLayout.LayoutParams cell = new android.widget.GridLayout.LayoutParams(); cell.width = dp(coverSize + 26); cell.height = dp(coverSize + 46); cell.setMargins(dp(3), dp(3), dp(3), dp(3)); grid.addView(card, cell); gameCards.add(card);
            }
        } else if (section == 1) {
            addButton(panel, modImport); Button addModFile = new Button(this); addModFile.setText("Add File"); addModFile.setEnabled(!busy); addModFile.setOnClickListener(v -> selectDocuments(SELECT_MODS)); addButton(panel, addModFile); Button chooseMods = new Button(this); chooseMods.setText("Select mods and load order"); chooseMods.setOnClickListener(v -> selectMods()); addButton(panel, chooseMods); Button reorder = new Button(this); reorder.setText("Change mod order"); reorder.setOnClickListener(v -> reorderMods()); addButton(panel, reorder);
            EditText search = new EditText(this); search.setSingleLine(true); search.setHint("Search imported mods"); search.setTextColor(android.graphics.Color.WHITE); search.setHintTextColor(0xffbdb2aa); panel.addView(search);
            LinearLayout list = new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL); panel.addView(list);
            ArrayList<ManagedGames.Game> mods = new ArrayList<>();
            Runnable render = () -> { list.removeAllViews(); String query = search.getText().toString().toLowerCase(java.util.Locale.ROOT);
                for (ManagedGames.Game mod : mods) if (mod.wad.getName().toLowerCase(java.util.Locale.ROOT).contains(query)) {
                    LinearLayout row = new LinearLayout(this); row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                    android.widget.ImageView cover = new android.widget.ImageView(this); cover.setImageDrawable(contentArtwork("mod", mod, modCoverName(mod.wad.getName()))); cover.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER); row.addView(cover, new LinearLayout.LayoutParams(dp(72), dp(72)));
                    row.setFocusable(true); row.setOnLongClickListener(v -> { contentMenu("mod", mod); return true; });
                    row.addView(label(overrides.name("mod", mod.hash, mod.wad.getName()) + "\n" + (mod.info.size / 1048576) + " MB · Compatibility not verified", 12), new LinearLayout.LayoutParams(0, -2, 1)); list.addView(row);
                }
            }; render.run();
            new Thread(() -> { ArrayList<ManagedGames.Game> found = allMods();
                runOnUiThread(() -> { if (!isDestroyed() && currentSection == 1 && list.isAttachedToWindow()) { mods.clear(); mods.addAll(found); render.run(); } });
            }, "mod-library-scan").start();
            search.addTextChangedListener(new android.text.TextWatcher() { public void beforeTextChanged(CharSequence x, int start, int count, int after) {} public void onTextChanged(CharSequence x, int start, int before, int count) { render.run(); } public void afterTextChanged(android.text.Editable x) {} });
        }
        else if (section == 2) {
            addButton(panel, packButton); Button options = new Button(this); options.setText("Configure"); options.setOnClickListener(v -> showProfileSettings()); addButton(panel, options);
            ManagedGames.Game game = selectedGame();
            if (game == null) panel.addView(label("Choose a base game to manage its packs.", 14));
            else {
                panel.addView(label("Packs for " + overrides.name("game", game.hash, game.wad.getName()), 14));
                android.content.SharedPreferences prefs = getPreferences(MODE_PRIVATE);
                ArrayList<String> packs = ModSelection.decode(prefs.getString("pack.ids." + game.hash, "")); packs.add(0, "");
                for (String id : packs) {
                    String packName = id.isEmpty() ? "Default" : prefs.getString("pack.name." + game.hash + "." + id, "Unnamed pack");
                    Button select = new Button(this); select.setText(packName); addButton(panel, select); select.setSelected(id.equals(currentPack(game)));
                    select.setOnClickListener(v -> { prefs.edit().putString("pack.current." + game.hash, id).apply(); showGames("Selected pack: " + packName); showSection(2); });
                    select.setOnLongClickListener(v -> { managePacks(); return true; });
                }
            }
        }
        else if (section == 3) { Button appearance = new Button(this); appearance.setText("Appearance"); appearance.setOnClickListener(v -> showAppearance()); addButton(panel, appearance); addButton(panel, touchSettings); addButton(panel, editLayout); Button options = new Button(this); options.setText("Configure"); options.setOnClickListener(v -> showProfileSettings()); addButton(panel, options); }
        else panel.addView(label("UNBOUND\nPowered by UZDoom", 16));
        if (status.getParent() instanceof android.view.ViewGroup) ((android.view.ViewGroup)status.getParent()).removeView(status);
        status.setTextColor(0xffd9c9b8); status.setTextSize(12); panel.addView(status); addButton(panel, cancel);
    }
    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (!focused) controllerDown.clear();
        if (focused) getWindow().getDecorView().setSystemUiVisibility(
            android.view.View.SYSTEM_UI_FLAG_FULLSCREEN | android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }
    @Override public boolean dispatchKeyEvent(android.view.KeyEvent event) {
        int code = event.getKeyCode();
        if (code == android.view.KeyEvent.KEYCODE_BUTTON_A || code == android.view.KeyEvent.KEYCODE_BUTTON_B ||
            code == android.view.KeyEvent.KEYCODE_BUTTON_X || code == android.view.KeyEvent.KEYCODE_BUTTON_Y ||
            code == android.view.KeyEvent.KEYCODE_BUTTON_L1 || code == android.view.KeyEvent.KEYCODE_BUTTON_R1) {
            if (event.getAction() == android.view.KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) controllerDown.add(code);
            else if (event.getAction() == android.view.KeyEvent.ACTION_UP) {
                boolean armed = controllerDown.remove(code);
                if (armed && !event.isCanceled()) {
                    if (code == android.view.KeyEvent.KEYCODE_BUTTON_A) { android.view.View focused = getCurrentFocus(); if (focused != null && focused.isEnabled()) focused.performClick(); }
                    else if (code == android.view.KeyEvent.KEYCODE_BUTTON_B) { if (currentSection != 0) showSection(0); else onBackPressed(); }
                    else if (code == android.view.KeyEvent.KEYCODE_BUTTON_X) selectMods();
                    else if (code == android.view.KeyEvent.KEYCODE_BUTTON_Y) { android.view.View focused = getCurrentFocus(); if (focused != null) focused.performLongClick(); }
                    else { int delta = code == android.view.KeyEvent.KEYCODE_BUTTON_L1 ? -1 : 1; showSection((currentSection + delta + 5) % 5); navigation.get(currentSection).requestFocus(); }
                }
            }
            return true;
        }
        return super.dispatchKeyEvent(event);
    }
    private android.graphics.drawable.Drawable contentArtwork(String kind, ManagedGames.Game game, String fallback) {
        android.graphics.drawable.Drawable custom = overrides.get(kind, game.hash); if (custom != null) return custom;
        android.graphics.drawable.Drawable themed = artwork(fallback); return themed != null ? themed : theme.asset("fallback", "covers/unknown");
    }
    private void contentMenu(String kind, ManagedGames.Game game) {
        if (busy) return;
        new AlertDialog.Builder(this).setTitle(overrides.name(kind, game.hash, game.wad.getName()))
            .setItems(new String[]{"Change artwork", "Change display name", "Restore default artwork", "Restore default name", "Content information"}, (dialog, which) -> {
                if (which == 0) {
                    pendingArtworkKind = kind; pendingArtworkHash = game.hash;
                    Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*");
                    try { startActivityForResult(intent, SELECT_ARTWORK); } catch (Exception e) { pendingArtworkKind = null; pendingArtworkHash = null; showGames("Cannot open image picker: " + message(e)); }
                } else if (which == 1) {
                    EditText input = new EditText(this); input.setSingleLine(true); input.setText(overrides.name(kind, game.hash, game.wad.getName()));
                    new AlertDialog.Builder(this).setTitle("Display name").setView(input).setPositiveButton("Save", (d, w) -> {
                        String name = input.getText().toString().trim(); if (name.isEmpty() || name.length() > 100 || name.chars().anyMatch(Character::isISOControl)) { showGames("Display name must be 1–100 characters."); return; }
                        overrides.setName(kind, game.hash, name); updateLaunchSummary(); showSection(currentSection);
                    }).setNegativeButton("Cancel", null).show();
                } else if (which == 2) {
                    try { overrides.remove(kind, game.hash); updateLaunchSummary(); showSection(currentSection); } catch (IOException e) { showGames(message(e)); }
                } else if (which == 3) { overrides.resetName(kind, game.hash); updateLaunchSummary(); showSection(currentSection);
                } else new AlertDialog.Builder(this).setTitle("Content information").setMessage(game.wad.getName() + "\n" + game.info.size + " bytes\n" + (game.uri == null ? "SHA-256: " : "Reference ID: ") + game.hash + "\nCompatibility is not verified.").setPositiveButton("Close", null).show();
            }).setNegativeButton("Cancel", null).show();
    }
    private void showAppearance() {
        LinearLayout panel = new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL); int padding = dp(12); panel.setPadding(padding, 0, padding, 0);
        panel.addView(label("Theme: Classic Inferno", 14));
        SeekBar scale = settingSlider(panel, "Interface scale", 75, 125, theme.appearance.get("interface_scale", 100, 75, 125));
        SeekBar icons = settingSlider(panel, "Navigation icon size", 16, 40, theme.appearance.get("nav_icon_size", theme.dimension("nav_icon_width", 24), 16, 40), " dp");
        SeekBar cover = settingSlider(panel, "Game artwork size", 64, 150, theme.appearance.get("cover_size", theme.dimension("cover_size", 104), 64, 150), " dp");
        SeekBar font = settingSlider(panel, "Font size", 75, 140, theme.appearance.get("font_size", 100, 75, 140));
        SeekBar header = settingSlider(panel, "Header height", 48, 150, theme.appearance.get("header_height", theme.dimension("header_height", 88), 48, 150), " dp");
        TextView densityLabel = label("Grid columns (0 = automatic)", 14); panel.addView(densityLabel);
        SeekBar density = new SeekBar(this); density.setMax(5); density.setProgress(theme.appearance.get("grid_columns", 0, 0, 5)); panel.addView(density);
        android.widget.CheckBox labels = new android.widget.CheckBox(this); labels.setText("Show navigation labels"); labels.setChecked(theme.appearance.get("nav_labels", true)); panel.addView(labels);
        android.widget.CheckBox background = new android.widget.CheckBox(this); background.setText("Show background texture"); background.setChecked(theme.appearance.get("background_visible", true)); panel.addView(background);
        android.widget.CheckBox hints = new android.widget.CheckBox(this); hints.setText("Show controller hints"); hints.setChecked(theme.appearance.get("hints_visible", true)); panel.addView(hints);
        ScrollView scroll = new ScrollView(this); scroll.addView(panel);
        new AlertDialog.Builder(this).setTitle("Appearance").setView(scroll).setPositiveButton("Apply", (dialog, which) -> {
            AppearanceOptions options = theme.appearance; options.put("interface_scale", scale.getProgress() + 75); options.put("nav_icon_size", icons.getProgress() + 16);
            options.put("cover_size", cover.getProgress() + 64); options.put("font_size", font.getProgress() + 75); options.put("header_height", header.getProgress() + 48);
            options.put("grid_columns", density.getProgress()); options.put("nav_labels", labels.isChecked()); options.put("background_visible", background.isChecked()); options.put("hints_visible", hints.isChecked()); recreate();
        }).setNeutralButton("Reset all", (dialog, which) -> { theme.appearance.reset(); recreate(); }).setNegativeButton("Cancel", null).show();
    }
    private static String message(Exception e) { return e.getMessage() == null ? e.toString() : e.getMessage(); }
    private void showGames(String text) {
        status.setText(text); folder.setEnabled(!busy); files.setEnabled(!busy);
        rescan.setEnabled(!busy && !catalog.folders().isEmpty());
        cancel.setEnabled(busy && !cancelImport.get()); cancel.setVisibility(busy ? android.view.View.VISIBLE : android.view.View.GONE);
        ManagedGames.Game selected = selectedGame();
        play.setEnabled(!busy && selected != null && selected.available && !selected.info.needsBase);
        touchSettings.setEnabled(!busy); editLayout.setEnabled(!busy);
        modImport.setEnabled(!busy); modSelect.setEnabled(!busy && !games.isEmpty());
        packButton.setEnabled(!busy && !games.isEmpty()); profileSettings.setEnabled(!busy && !games.isEmpty());
        updateLaunchSummary();
    }
    private void updateLaunchSummary() {
        if (launchSummary == null) return;
        ManagedGames.Game game = selectedGame();
        if (game == null) { launchSummary.setText("No base game selected"); if (detailsArtwork != null) detailsArtwork.setImageDrawable(null); return; }
        launchSummary.setText(overrides.name("game", game.hash, game.wad.getName()) + "\nEngine: UZDoom\nProfile: " + currentPackName(game) + "\nActive mods: " + selectedMods(game).size());
        if (detailsArtwork != null) detailsArtwork.setImageDrawable(contentArtwork("game", game, coverName(game)));
    }
    private void refresh(String text) {
        games.clear(); games.addAll(ManagedGames.list(library())); games.addAll(references(ContentCatalog.GAMES));
        ArrayList<String> available = new ArrayList<>(); for (ManagedGames.Game game : games) available.add(gameId(game));
        selectedId = LibrarySelection.reconcile(selectedId, available);
        showGames(text);
        if (contentPanel != null) showSection(currentSection);
    }
    private void selectDocuments(int request) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
            .setType("*/*").putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try { startActivityForResult(intent, request); }
        catch (Exception e) { showGames("Cannot open file picker: " + message(e)); }
    }
    private void registerFiles(ArrayList<Uri> uris, String category) {
        busy = true; showGames("Registering files…");
        new Thread(() -> {
            int count = 0; ArrayList<String> errors = new ArrayList<>();
            for (Uri uri : uris) try {
                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                Source source = querySource(uri);
                catalog.addFile(uri, category, source.name, source.size); count++;
            } catch (Exception e) { errors.add(message(e)); }
            String message = "Registered " + count + " file(s)." + (errors.isEmpty() ? "" : "\n" + android.text.TextUtils.join("\n", errors));
            runOnUiThread(() -> { if (!isDestroyed()) { busy = false; refresh(message); } });
        }, "register-documents").start();
    }
    private ArrayList<ManagedGames.Game> references(String category) {
        ArrayList<ManagedGames.Game> result = new ArrayList<>();
        for (ContentCatalog.Entry entry : catalog.entries(category))
            result.add(new ManagedGames.Game(new File(entry.name), WadInfo.reference(entry.size), entry.id, entry.uri, entry.available));
        return result;
    }
    private ArrayList<ManagedGames.Game> allMods() {
        ArrayList<ManagedGames.Game> result = ManagedGames.listMods(modLibrary());
        result.addAll(references(ContentCatalog.MODS));
        return result;
    }
    private void manageFolders() {
        if (busy) return;
        ArrayList<ContentCatalog.Folder> folders = catalog.folderDetails();
        if (folders.isEmpty()) { showGames("No folders are registered."); return; }
        CharSequence[] labels = new CharSequence[folders.size()];
        for (int i = 0; i < folders.size(); i++) {
            ContentCatalog.Folder folder = folders.get(i);
            labels[i] = (ContentCatalog.GAMES.equals(folder.category) ? "Games" : "Mods") + " · " + folder.count + " files" +
                (folder.available ? "" : " · unavailable") + "\n" + folder.uri;
        }
        new AlertDialog.Builder(this).setTitle("Manage Folders").setItems(labels, (dialog, index) -> {
            ContentCatalog.Folder folder = folders.get(index);
            new AlertDialog.Builder(this).setTitle("Folder options")
                .setItems(new String[]{"Rescan", "Remove Reference"}, (choice, action) -> {
                    if (action == 0) { ArrayList<Uri> one = new ArrayList<>(); one.add(folder.uri); scanFolders(one); }
                    else new AlertDialog.Builder(this).setTitle("Remove folder reference?")
                        .setMessage("Remove this folder from the library? Original files will not be deleted. Existing assignments are retained.")
                        .setNegativeButton("Cancel", null).setPositiveButton("Remove Reference", (confirm, ignored) -> {
                            catalog.removeFolder(folder.uri); refresh("Folder reference removed. Original files were retained.");
                        }).show();
                }).setNegativeButton("Cancel", null).show();
        }).setNegativeButton("Close", null).show();
    }
    private void scanFolders(ArrayList<Uri> folders) {
        if (busy || folders.isEmpty()) return;
        scanCancel = new android.os.CancellationSignal(); cancelImport.set(false); busy = true;
        showGames("Scanning folders…");
        new Thread(() -> {
            ArrayList<String> errors = new ArrayList<>();
            for (Uri tree : folders) {
                if (scanCancel.isCanceled()) break;
                try { catalog.scan(tree, scanCancel, (dirs, files) -> runOnUiThread(() -> {
                    if (!isDestroyed()) status.setText("Scanning: " + dirs + " folders, " + files + " files");
                })); } catch (Exception e) { errors.add(message(e)); }
            }
            String result = scanCancel.isCanceled() ? "Scan cancelled." : errors.isEmpty() ? "Library scan complete." : android.text.TextUtils.join("\n", errors);
            runOnUiThread(() -> { if (!isDestroyed()) { busy = false; scanCancel = null; refresh(result); } });
        }, "catalog-scan").start();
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
    private SeekBar settingSlider(LinearLayout panel, String label, int min, int max, int value) { return settingSlider(panel, label, min, max, value, "%"); }
    private SeekBar settingSlider(LinearLayout panel, String label, int min, int max, int value, String suffix) {
        TextView title = new TextView(this); panel.addView(title);
        SeekBar slider = new SeekBar(this); slider.setMax(max - min); slider.setProgress(Math.max(0, Math.min(max - min, value - min)));
        slider.setTag(title);
        title.setText(label + ": " + (slider.getProgress() + min) + suffix);
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) { title.setText(label + ": " + (progress + min) + suffix); }
            public void onStartTrackingTouch(SeekBar bar) { }
            public void onStopTrackingTouch(SeekBar bar) { }
        });
        panel.addView(slider); return slider;
    }
    private void showTouchSettings() {
        showTouchSettings(getPreferences(MODE_PRIVATE));
    }
    private void showTouchSettings(android.content.SharedPreferences prefs) {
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
        return loadTouchLayout(getPreferences(MODE_PRIVATE));
    }
    private TouchLayout loadTouchLayout(android.content.SharedPreferences prefs) {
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
    private void saveTouchLayout(android.content.SharedPreferences prefs, TouchLayout layout) {
        android.content.SharedPreferences.Editor edit = prefs.edit().putBoolean("layout.configured", true);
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
        showTouchLayout(getPreferences(MODE_PRIVATE));
    }
    private void showTouchLayout(android.content.SharedPreferences prefs) {
        TouchLayout layout = loadTouchLayout(prefs);
        TouchLayoutView preview = new TouchLayoutView(this, layout);
        android.content.SharedPreferences skinPrefs = prefs;
        preview.setSkin(skinPrefs.getInt("touch.skin", skinPrefs.getBoolean("touch.configured", false) ? 0 : 1));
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
            .setView(scroll).setPositiveButton("Save", (dialog, which) -> { saveTouchLayout(prefs, layout); prefs.edit().putBoolean("touch.configured", true).putInt("touch.skin", skinPrefs.getInt("touch.skin", skinPrefs.getBoolean("touch.configured", false) ? 0 : 1)).putInt("touch.opacity", global.getProgress() + 5).apply(); })
            .setNegativeButton("Cancel", null).show();
    }
    private String[] touchArguments(ManagedGames.Game game) {
        android.content.SharedPreferences prefs = activeControllerProfile(game);
        ArrayList<String> args = new ArrayList<>();
        java.util.Collections.addAll(args,
            TouchOptions.arguments(prefs.getInt("touch.opacity", 35), prefs.getInt("touch.size", 100),
                prefs.getInt("touch.sensitivity", 100), prefs.getInt("touch.visibility", 0),
                prefs.getInt("touch.mode", 0), prefs.getInt("touch.turn_speed", 100), prefs.getInt("touch.deadzone", 15),
                prefs.getInt("touch.move_sensitivity", 100), prefs.getInt("touch.run_on", 80), prefs.getInt("touch.run_off", 72),
                prefs.getBoolean("touch.floating", false), prefs.getInt("touch.aim_vertical", 100), prefs.getBoolean("touch.invert_vertical", false),
                prefs.getInt("touch.aim_start", 45)));
        java.util.Collections.addAll(args, loadTouchLayout(prefs).arguments());
        args.add("+touch_skin"); args.add(Integer.toString(Math.max(0, Math.min(1, prefs.getInt("touch.skin", prefs.getBoolean("touch.configured", false) ? 0 : 1)))));
        args.add("+touch_debug"); args.add(prefs.getBoolean("touch.debug", false) ? "true" : "false");
        return args.toArray(new String[0]);
    }
    private static String gameId(ManagedGames.Game game) { return game.hash + "/" + game.wad.getName(); }
    private void selectGame(ManagedGames.Game game) {
        selectedId = gameId(game); getPreferences(MODE_PRIVATE).edit().putString("selected_game", selectedId).apply();
        play.setEnabled(!busy && game.available && !game.info.needsBase); updateLaunchSummary();
    }
    private ManagedGames.Game selectedGame() {
        for (ManagedGames.Game game : games) if (gameId(game).equals(selectedId)) return game;
        return null;
    }
    private android.graphics.drawable.Drawable cardBackground() { return theme.cardBackground(); }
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
    private android.content.SharedPreferences controllerProfile(ManagedGames.Game game, String pack) {
        return getSharedPreferences("controller." + game.hash + (pack.isEmpty() ? "" : "." + pack), MODE_PRIVATE);
    }
    private android.content.SharedPreferences activeControllerProfile(ManagedGames.Game game) {
        String pack = currentPack(game);
        android.content.SharedPreferences packProfile = pack.isEmpty() ? null : controllerProfile(game, pack);
        android.content.SharedPreferences gameProfile = controllerProfile(game, "");
        int scope = ControllerProfiles.resolve(packProfile != null,
            packProfile != null && packProfile.getBoolean("profile.active", false), gameProfile.getBoolean("profile.active", false));
        return scope == ControllerProfiles.PACK ? packProfile : scope == ControllerProfiles.GAME ? gameProfile : getPreferences(MODE_PRIVATE);
    }
    private void copyControllerProfile(android.content.SharedPreferences from, android.content.SharedPreferences to) {
        android.content.SharedPreferences.Editor edit = to.edit().clear();
        for (java.util.Map.Entry<String, ?> entry : from.getAll().entrySet()) {
            String key = entry.getKey(); Object value = entry.getValue();
            if (!key.startsWith("touch.") && !key.startsWith("layout.")) continue;
            if (value instanceof Integer) edit.putInt(key, (Integer)value);
            else if (value instanceof Boolean) edit.putBoolean(key, (Boolean)value);
            else if (value instanceof String) edit.putString(key, (String)value);
            else if (value instanceof Float) edit.putFloat(key, (Float)value);
            else if (value instanceof Long) edit.putLong(key, (Long)value);
        }
        edit.putBoolean("profile.active", true).apply();
    }
    private void showControllerProfile(ManagedGames.Game game) {
        String pack = currentPack(game);
        android.content.SharedPreferences global = getPreferences(MODE_PRIVATE);
        android.content.SharedPreferences gameProfile = controllerProfile(game, "");
        android.content.SharedPreferences packProfile = pack.isEmpty() ? null : controllerProfile(game, pack);
        android.content.SharedPreferences active = activeControllerProfile(game);
        String scope = active == global ? "Global default" : active == packProfile ? "Pack override" : "Game profile";
        ArrayList<String> actions = new ArrayList<>();
        java.util.Collections.addAll(actions, "Edit active profile", "Edit active layout", "Create or edit game profile", "Use global profile", "Copy profile from another game", "Apply preset");
        if (packProfile != null) { actions.add("Create or edit pack override"); actions.add("Remove pack override"); }
        new AlertDialog.Builder(this).setTitle("Controller Profile · " + scope)
            .setItems(actions.toArray(new String[0]), (dialog, which) -> {
                if (which == 0) showTouchSettings(active);
                else if (which == 1) showTouchLayout(active);
                else if (which == 2) {
                    if (!gameProfile.getBoolean("profile.active", false)) copyControllerProfile(active, gameProfile);
                    showTouchSettings(gameProfile);
                } else if (which == 3) {
                    gameProfile.edit().putBoolean("profile.active", false).apply();
                    if (packProfile != null) packProfile.edit().putBoolean("profile.active", false).apply();
                } else if (which == 4) {
                    String[] names = new String[games.size()];
                    for (int i = 0; i < games.size(); i++) names[i] = overrides.name("game", games.get(i).hash, games.get(i).wad.getName());
                    new AlertDialog.Builder(this).setTitle("Copy controller profile from").setItems(names, (d, selected) -> {
                        android.content.SharedPreferences source = activeControllerProfile(games.get(selected));
                        if (source != gameProfile) copyControllerProfile(source, gameProfile);
                        showTouchSettings(gameProfile);
                    }).setNegativeButton("Cancel", null).show();
                } else if (which == 5) showControllerPresets(active);
                else if (which == 6 && packProfile != null) {
                    if (!packProfile.getBoolean("profile.active", false)) copyControllerProfile(active, packProfile);
                    showTouchSettings(packProfile);
                } else if (which == 7 && packProfile != null) packProfile.edit().putBoolean("profile.active", false).apply();
            }).setNegativeButton("Close", null).show();
    }
    private void showControllerPresets(android.content.SharedPreferences prefs) {
        new AlertDialog.Builder(this).setTitle("Suggested controller profiles")
            .setItems(new String[]{"Classic Doom", "Modern Doom Mods", "Minimal", "Physical Controller"}, (dialog, choice) -> {
                android.content.SharedPreferences.Editor edit = prefs.edit().putBoolean("layout.configured", true).putBoolean("touch.configured", true);
                for (String name : TouchLayout.NAMES) {
                    boolean enabled = true;
                    if (choice == 0 && (name.equals("altfire") || name.equals("jump") || name.equals("crouch"))) enabled = false;
                    if (choice == 2) enabled = name.equals("move") || name.equals("fire") || name.equals("use") || name.equals("menu");
                    edit.putBoolean("layout." + name + ".enabled", enabled);
                }
                edit.putInt("touch.visibility", choice == 3 ? 0 : 1).apply();
            }).setNegativeButton("Cancel", null).show();
    }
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
        Button controller = new Button(this); controller.setText("Controller Profile");
        controller.setOnClickListener(v -> showControllerProfile(game)); panel.addView(controller);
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
            .setItems(new String[]{"Choose pack", "Create pack", "Delete current pack", "Import manifest", "Export manifest", "Rename current pack", "Duplicate current pack"}, (dialog, action) -> {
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
                    String name = currentPackName(game);
                    new AlertDialog.Builder(this).setTitle("Delete pack?").setMessage("Delete " + name + "? Shared files and saves will be retained.")
                        .setNegativeButton("Cancel", null).setPositiveButton("Delete", (confirm, ignored) -> {
                            ArrayList<String> ids = ModSelection.decode(prefs.getString("pack.ids." + game.hash, "")); ids.remove(id);
                            String key = "options." + game.hash + "." + id;
                            prefs.edit().putString("pack.ids." + game.hash, ModSelection.encode(ids))
                                .remove("pack.name." + game.hash + "." + id).remove("mods." + game.hash + "." + id)
                                .remove(key + ".configured").remove(key + ".master").remove(key + ".effects")
                                .remove(key + ".music").remove(key + ".fps").remove("pack.current." + game.hash).apply();
                            showGames("Pack removed. Shared files and existing saves were retained.");
                        }).show();
                } else if (action == 3) {
                    Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
                    try { startActivityForResult(intent, IMPORT_PACK); }
                    catch (Exception e) { showGames("Cannot open manifest picker: " + message(e)); }
                } else if (action == 5 || action == 6) {
                    editPackName(game, action == 6);
                } else {
                    try {
                        if (game.uri != null) throw new IOException("Export for referenced content is not available yet");
                        HashMap<String, ManagedGames.Game> available = new HashMap<>();
                        for (ManagedGames.Game mod : allMods()) available.put(modId(mod), mod);
                        ArrayList<String> hashes = new ArrayList<>();
                        for (String id : selectedMods(game)) {
                            ManagedGames.Game mod = available.get(id);
                            if (mod == null) throw new IOException("A selected mod is missing");
                            if (mod.uri != null) throw new IOException("Export for referenced content is not available yet");
                            hashes.add(mod.hash);
                        }
                        pendingExport = new PackManifest(currentPackName(game), game.hash, hashes).encode();
                        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                            .setType("application/octet-stream").putExtra(Intent.EXTRA_TITLE, "unbound-pack.toml");
                        startActivityForResult(intent, EXPORT_PACK);
                    } catch (Exception e) { pendingExport = null; showGames("Cannot export pack: " + message(e)); }
                }
            }).setNegativeButton("Cancel", null).show();
    }
    private void editPackName(ManagedGames.Game game, boolean duplicate) {
        android.content.SharedPreferences prefs = getPreferences(MODE_PRIVATE); String original = currentPack(game);
        if (!duplicate && original.isEmpty()) { showGames("The default pack cannot be renamed."); return; }
        String sourceOptions = profileOptionsKey(game); String sourceMods = prefs.getString(modPreference(game), "");
        EditText input = new EditText(this); input.setSingleLine(true); input.setText(currentPackName(game) + (duplicate ? " copy" : ""));
        new AlertDialog.Builder(this).setTitle(duplicate ? "Duplicate pack" : "Rename pack").setView(input).setNegativeButton("Cancel", null)
            .setPositiveButton(duplicate ? "Duplicate" : "Rename", (dialog, ignored) -> {
                String name = input.getText().toString().trim();
                if (name.isEmpty() || name.length() > 80 || name.chars().anyMatch(Character::isISOControl)) { showGames("Pack name must be 1–80 characters without control characters."); return; }
                String id = duplicate ? UUID.randomUUID().toString() : original;
                android.content.SharedPreferences.Editor edit = prefs.edit().putString("pack.name." + game.hash + "." + id, name);
                if (duplicate) {
                    ArrayList<String> ids = ModSelection.decode(prefs.getString("pack.ids." + game.hash, "")); ids.add(id);
                    String destination = "options." + game.hash + "." + id;
                    edit.putString("pack.ids." + game.hash, ModSelection.encode(ids)).putString("pack.current." + game.hash, id)
                        .putString("mods." + game.hash + "." + id, sourceMods)
                        .putBoolean(destination + ".configured", prefs.getBoolean(sourceOptions + ".configured", false))
                        .putInt(destination + ".master", prefs.getInt(sourceOptions + ".master", 50))
                        .putInt(destination + ".effects", prefs.getInt(sourceOptions + ".effects", 100))
                        .putInt(destination + ".music", prefs.getInt(sourceOptions + ".music", 100))
                        .putInt(destination + ".fps", prefs.getInt(sourceOptions + ".fps", 0));
                }
                edit.apply(); showGames((duplicate ? "Copied mods, audio and frame cap; engine settings and saves remain separate: " : "Renamed pack: ") + name);
            }).show();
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
                for (ManagedGames.Game mod : allMods()) if (!byHash.containsKey(mod.hash)) byHash.put(mod.hash, modId(mod));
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
                for (ManagedGames.Game game : games) if (game.hash.equals(result.base)) { selectGame(game); break; }
                if (contentPanel != null) showSection(currentSection);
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
        ManagedGames.Game game = selectedGame();
        if (busy || game == null) return;
        ArrayList<ManagedGames.Game> available = allMods();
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
    private void reorderMods() {
        ManagedGames.Game game = selectedGame();
        if (busy || game == null) return;
        ArrayList<String> chosen = selectedMods(game);
        if (chosen.isEmpty()) { showGames("No mods are selected."); return; }
        CharSequence[] labels = new CharSequence[chosen.size()];
        for (int i = 0; i < chosen.size(); i++) {
            String id = chosen.get(i); int slash = id.indexOf('/');
            labels[i] = (i + 1) + ". " + (slash < 0 ? id : id.substring(slash + 1));
        }
        new AlertDialog.Builder(this).setTitle("Choose a mod to move (patches apply last)").setItems(labels, (dialog, index) -> {
            new AlertDialog.Builder(this).setTitle(labels[index]).setItems(new String[]{"Move up", "Move down"}, (pick, direction) -> {
                int target = index + (direction == 0 ? -1 : 1);
                if (target >= 0 && target < chosen.size()) {
                    ModSelection.move(chosen, index, target);
                    getPreferences(MODE_PRIVATE).edit().putString(modPreference(game), ModSelection.encode(chosen)).apply();
                    showGames("Saved mod load order.");
                }
                reorderMods();
            }).setNegativeButton("Cancel", null).show();
        }).setNegativeButton("Done", null).show();
    }
    private void startSelectedGame() {
        ManagedGames.Game game = selectedGame();
        if (busy || game == null) return;
        if (game.info.needsBase) {
            showGames("This WAD appears to be a mod and needs a base game. Import it as a mod and select a base game.");
            return;
        }
        ArrayList<String> requestedMods = selectedMods(game);
        String packId = currentPack(game);
        String[] touchOptions = touchArguments(game);
        String[] profileOptions = profileArguments(game);
        String session = UUID.randomUUID().toString();
        Log.i(TAG, "session=" + session + " phase=PREPARING content_id=" + game.hash);
        busy = true; showGames("Preparing " + game.info.name + "…"); cancel.setEnabled(false);
        new Thread(() -> {
            String error = null; ArrayList<String> modPaths = new ArrayList<>(), modUris = new ArrayList<>(), modNames = new ArrayList<>(); File profile = new File(getFilesDir(), "profiles/" + ModSelection.packProfileId(game.hash, requestedMods, packId));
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
                if (!game.available) throw new IOException("Game is unavailable; reconnect its folder");
                if (game.uri == null) {
                    if (!game.hash.equals(ManagedGames.hash(game.wad))) throw new IOException("Game checksum changed; reimport it");
                    WadInfo.read(game.wad);
                }
                HashMap<String, ManagedGames.Game> available = new HashMap<>();
                for (ManagedGames.Game mod : allMods()) available.put(modId(mod), mod);
                for (String id : requestedMods) {
                    ManagedGames.Game mod = available.get(id);
                    if (mod == null) throw new IOException("A selected mod is missing; reimport it or update the selection");
                    if (!mod.available) throw new IOException("Mod is unavailable: " + mod.wad.getName());
                    if (mod.uri == null && !mod.hash.equals(ManagedGames.hash(mod.wad))) throw new IOException("Mod checksum changed: " + mod.wad.getName());
                    modPaths.add(mod.uri == null ? mod.wad.getAbsolutePath() : mod.wad.getName());
                    modUris.add(mod.uri == null ? "" : mod.uri); modNames.add(mod.wad.getName());
                }
            } catch (Exception e) { error = message(e); }
            final String problem = error;
            runOnUiThread(() -> {
                if (isDestroyed()) return;
                busy = false; showGames(problem == null ? "Starting game…" : "Cannot prepare game: " + problem);
                if (problem == null) {
                    Log.i(TAG, "session=" + session + " phase=STARTING content_id=" + game.hash);
                    Intent intent = new Intent(this, GameActivity.class).putExtra("iwad", game.wad.getAbsolutePath())
                        .putExtra("config", config.getAbsolutePath()).putExtra("saves", saves.getAbsolutePath())
                        .putExtra("mods", modPaths.toArray(new String[0])).putExtra("mod_uris", modUris.toArray(new String[0])).putExtra("mod_names", modNames.toArray(new String[0])).putExtra("iwad_uri", game.uri).putExtra("iwad_name", game.wad.getName()).putExtra("touch_options", touchOptions).putExtra("profile_options", profileOptions)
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
        out.putString("selected_game", selectedId);
        out.putString("art_kind", pendingArtworkKind); out.putString("art_hash", pendingArtworkHash);
        out.putInt("section", currentSection);
    }
    @Override protected void onDestroy() {
        cancelImport.set(true);
        super.onDestroy();
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == SELECT_ARTWORK) {
            String kind = pendingArtworkKind, hash = pendingArtworkHash; pendingArtworkKind = null; pendingArtworkHash = null;
            if (result == RESULT_OK && data != null && data.getData() != null && kind != null && hash != null) {
                Uri uri = data.getData(); busy = true; showGames("Importing artwork…");
                new Thread(() -> { String error = null; try { overrides.importImage(kind, hash, uri); } catch (Exception e) { error = message(e); }
                    String problem = error; runOnUiThread(() -> { if (!isDestroyed()) { busy = false; showGames(problem == null ? "Artwork saved." : "Cannot import artwork: " + problem); showSection(currentSection); } });
                }, "artwork-import").start();
            }
            return;
        }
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
        if ((request == SELECT_FOLDER || request == SELECT_MOD_FOLDER) && data.getData() != null) {
            Uri tree = data.getData();
            try { getContentResolver().takePersistableUriPermission(tree, Intent.FLAG_GRANT_READ_URI_PERMISSION); }
            catch (SecurityException e) { showGames("Cannot retain folder access: " + message(e)); return; }
            try { catalog.addFolder(tree, request == SELECT_FOLDER ? ContentCatalog.GAMES : ContentCatalog.MODS); }
            catch (Exception e) { showGames("Cannot register folder: " + message(e)); return; }
            ArrayList<Uri> folders = new ArrayList<>(); folders.add(tree); scanFolders(folders);
        } else if (request == SELECT_FILES || request == SELECT_MODS) {
            ArrayList<Uri> uris = new ArrayList<>(); ClipData clip = data.getClipData();
            if (clip != null) for (int i = 0; i < clip.getItemCount(); i++) uris.add(clip.getItemAt(i).getUri());
            else if (data.getData() != null) uris.add(data.getData());
            if (!uris.isEmpty()) registerFiles(uris, request == SELECT_MODS ? ContentCatalog.MODS : ContentCatalog.GAMES);
        }
    }
}
