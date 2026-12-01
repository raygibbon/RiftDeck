package org.riftdeck.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.util.Log;
import android.util.LruCache;
import android.widget.Button;
import android.widget.TextView;
import java.io.IOException;
import java.io.InputStream;

/** Launcher-only presentation resources; no engine or library state. */
final class UnboundTheme {
    private final Context context;
    final ThemeConfig config;
    final AppearanceOptions appearance;
    private final LruCache<String, Bitmap> cache = new LruCache<String, Bitmap>(12 * 1024 * 1024) {
        @Override protected int sizeOf(String key, Bitmap value) { return value.getByteCount(); }
    };
    UnboundTheme(Context context) { this.context = context; config = new ThemeConfig(context); appearance = new AppearanceOptions(context); }
    int dp(float value) { return (int)(value * context.getResources().getDisplayMetrics().density * appearance.get("interface_scale", 100, 75, 125) / 100f + .5f); }
    Drawable artwork(String path) {
        if (path == null || path.isEmpty()) return null;
        Bitmap bitmap = cache.get(path);
        if (bitmap == null) {
            try (InputStream in = context.getAssets().open("unbound/" + path + ".png")) {
                bitmap = BitmapFactory.decodeStream(in);
                if (bitmap == null) return null;
                cache.put(path, bitmap);
            } catch (IOException e) { Log.w("Unbound", "Missing artwork: " + path, e); return null; }
        }
        return new BitmapDrawable(context.getResources(), bitmap);
    }
    Drawable asset(String name, String fallback) { Drawable result = artwork(config.asset(name, fallback)); return result != null ? result : artwork(fallback); }
    int dimension(String name, int fallback) { return config.dimension(name, fallback); }
    Drawable tiledStone() {
        BitmapDrawable tile = (BitmapDrawable) asset("stone", "textures/stone");
        if (tile != null) tile.setTileModeXY(android.graphics.Shader.TileMode.REPEAT, android.graphics.Shader.TileMode.REPEAT);
        return tile;
    }
    TextView label(String text, int size) {
        TextView view = new TextView(context); view.setText(text); view.setTextSize(size * appearance.get("font_size", 100, 75, 140) / 100f); view.setTextColor(config.color("text", Color.WHITE));
        view.setTypeface(Typeface.MONOSPACE, Typeface.BOLD); view.setPadding(dp(6), dp(4), dp(6), dp(4)); return view;
    }
    private GradientDrawable outline(int color, int stroke, int width) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setStroke(dp(width), stroke); d.setCornerRadius(dp(3)); return d;
    }
    Drawable cardBackground() {
        Drawable normal = outline(config.color("card", 0xff241e1b), config.color("border", 0xff725d50), dimension("border", 2)), active = outline(config.color("selection", 0xff6c1c13), config.color("focus", 0xffffb75a), 3);
        StateListDrawable state = new StateListDrawable();
        state.addState(new int[]{android.R.attr.state_focused}, active); state.addState(new int[]{android.R.attr.state_selected}, active);
        state.addState(new int[]{android.R.attr.state_pressed}, active); state.addState(new int[]{}, normal); return state;
    }
    void styleButton(Button button, boolean primary) {
        button.setTextColor(config.color("text", Color.WHITE)); button.setTextSize(10); button.setAllCaps(true); button.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        StateListDrawable state = new StateListDrawable();
        state.addState(new int[]{-android.R.attr.state_enabled}, outline(0xff252321, 0xff514b46, 1));
        Drawable focused = outline(primary ? 0xff3c8124 : 0xff8a2016, 0xffffb552, 2);
        state.addState(new int[]{android.R.attr.state_selected}, focused); state.addState(new int[]{android.R.attr.state_pressed}, focused); state.addState(new int[]{android.R.attr.state_focused}, focused);
        Drawable texture = primary ? asset("button_primary", "textures/green") : null;
        state.addState(new int[]{}, texture == null ? outline(0xff292321, 0xff77635a, 2) : texture);
        button.setBackground(state); button.setMinHeight(dp(40));
    }
}
