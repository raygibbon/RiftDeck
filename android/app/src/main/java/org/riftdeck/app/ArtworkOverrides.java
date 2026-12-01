package org.riftdeck.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/** Content-hash keyed presentation overrides, independent of game and mod files. */
final class ArtworkOverrides {
    private final Context context;
    ArtworkOverrides(Context context) { this.context = context; }
    private File file(String kind, String hash) {
        if (!kind.matches("game|mod") || !hash.matches("[0-9a-f]{64}")) throw new IllegalArgumentException("Invalid content identity");
        return new File(new File(context.getFilesDir(), "appearance/artwork"), kind + "-" + hash + ".png");
    }
    String name(String kind, String hash, String fallback) {
        return context.getSharedPreferences("unbound_artwork", Context.MODE_PRIVATE).getString(kind + ".name." + hash, fallback);
    }
    void setName(String kind, String hash, String name) {
        file(kind, hash); context.getSharedPreferences("unbound_artwork", Context.MODE_PRIVATE).edit().putString(kind + ".name." + hash, name).apply();
    }
    Drawable get(String kind, String hash) {
        File image = file(kind, hash); if (!image.isFile()) return null;
        Bitmap bitmap = BitmapFactory.decodeFile(image.getPath()); return bitmap == null ? null : new BitmapDrawable(context.getResources(), bitmap);
    }
    void remove(String kind, String hash) throws IOException { File f = file(kind, hash); if (f.exists() && !f.delete()) throw new IOException("Cannot remove artwork"); }
    void importImage(String kind, String hash, Uri uri) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) throw new IOException("Cannot open image"); byte[] buffer = new byte[32768]; int n;
            while ((n = in.read(buffer)) != -1) { if (bytes.size() + n > 12 * 1024 * 1024) throw new IOException("Image exceeds 12 MB"); bytes.write(buffer, 0, n); }
        }
        byte[] data = bytes.toByteArray(); BitmapFactory.Options opts = new BitmapFactory.Options(); opts.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(data, 0, data.length, opts);
        if (opts.outWidth < 1 || opts.outHeight < 1 || opts.outWidth > 4096 || opts.outHeight > 4096 ||
            !("image/png".equals(opts.outMimeType) || "image/jpeg".equals(opts.outMimeType) || "image/webp".equals(opts.outMimeType))) throw new IOException("Expected a PNG, JPEG or WebP image no larger than 4096 × 4096");
        opts.inJustDecodeBounds = false; opts.inSampleSize = Math.max(1, Math.max(opts.outWidth, opts.outHeight) / 1024);
        Bitmap bitmap = BitmapFactory.decodeByteArray(data, 0, data.length, opts); if (bitmap == null) throw new IOException("Image is corrupt");
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        try { if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, png)) throw new IOException("Cannot encode image"); } finally { bitmap.recycle(); }
        File target = file(kind, hash), dir = target.getParentFile(); if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("Cannot create artwork directory");
        AtomicFiles.copy(new ByteArrayInputStream(png.toByteArray()), target);
    }
}
