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
    private final Typeface displayTypeface;
    private final LruCache<String, Bitmap> cache = new LruCache<String, Bitmap>(12 * 1024 * 1024) {
        @Override protected int sizeOf(String key, Bitmap value) { return value.getByteCount(); }
    };
    UnboundTheme(Context context) {
        this.context = context; config = new ThemeConfig(context); appearance = new AppearanceOptions(context);
        Typeface font; try { font = Typeface.createFromAsset(context.getAssets(), "unbound/" + config.fontAsset()); }
        catch (RuntimeException e) { font = Typeface.MONOSPACE; }
        displayTypeface = Typeface.create(font, Typeface.BOLD);
    }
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
        view.setTypeface(displayTypeface); view.setPadding(dp(6), dp(4), dp(6), dp(4)); return view;
    }
    private GradientDrawable outline(int color, int stroke, int width) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setStroke(dp(width), stroke); d.setCornerRadius(dp(3)); return d;
    }
    Drawable framed(Drawable background, int border) {
        Drawable frame = asset("frame", "frames/metal");
        if (!(frame instanceof BitmapDrawable)) return background;
        return new android.graphics.drawable.LayerDrawable(new Drawable[]{background, new MetalFrameDrawable(((BitmapDrawable) frame).getBitmap(), config.frameInset("left"), config.frameInset("top"), config.frameInset("right"), config.frameInset("bottom"), dp(border))});
    }
    Drawable panelBackground() { return framed(new android.graphics.drawable.ColorDrawable(0xff211c19), 12); }
    private Drawable textured(String name, String fallback, int color, int border) {
        Drawable texture = asset(name, fallback);
        return framed(texture != null ? texture : new android.graphics.drawable.ColorDrawable(color), border);
    }
    Drawable cardBackground() {
        StateListDrawable state = new StateListDrawable();
        state.addState(new int[]{android.R.attr.state_focused}, framed(outline(0xff6c1c13, config.color("focus", 0xffffb75a), 3), 8));
        state.addState(new int[]{android.R.attr.state_selected}, textured("button_selected", "textures/red", 0xff6c1c13, 8));
        state.addState(new int[]{android.R.attr.state_pressed}, textured("button_selected", "textures/red", 0xff6c1c13, 8));
        state.addState(new int[]{}, framed(new android.graphics.drawable.ColorDrawable(config.color("card", 0xff241e1b)), 8)); return state;
    }
    void styleButton(Button button, boolean primary) {
        button.setTextColor(config.color("text", Color.WHITE));
        button.setTextSize(13 * appearance.get("font_size", 100, 75, 140) / 100f); button.setAllCaps(true); button.setTypeface(displayTypeface);
        StateListDrawable state = new StateListDrawable();
        state.addState(new int[]{-android.R.attr.state_enabled}, framed(new android.graphics.drawable.ColorDrawable(0xff252321), 6));
        state.addState(new int[]{android.R.attr.state_pressed}, textured(primary ? "button_primary" : "button_selected", primary ? "textures/green" : "textures/red", 0xff6c1c13, 8));
        state.addState(new int[]{android.R.attr.state_focused}, framed(outline(primary ? 0xff315b1e : 0xff6c1c13, config.color("focus", 0xffffb75a), 3), 7));
        state.addState(new int[]{android.R.attr.state_selected}, textured("button_selected", "textures/red", 0xff6c1c13, 7));
        state.addState(new int[]{}, primary ? textured("button_primary", "textures/green", 0xff285b18, 7) : framed(new android.graphics.drawable.ColorDrawable(0xff292321), 7));
        button.setBackground(state); button.setMinHeight(dp(40));
    }
}
