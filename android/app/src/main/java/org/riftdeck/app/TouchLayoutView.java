package org.riftdeck.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

/** Drag normalized control centers on a landscape preview. */
final class TouchLayoutView extends View {
    private final TouchLayout layout;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int held = -1, oldX, oldY;
    private int selected = -1, previewOpacity = 35;
    private float previewSize = 1.0f;
    private int skin = 0;
    private final Bitmap atlas;
    interface SelectionListener { void onSelected(int index); }
    private SelectionListener selectionListener;
    private static final float[] RADII = {.125f, .085f, .070f, .070f, .062f, .062f, .050f, .050f, .050f, .050f, .090f, .050f};
    TouchLayoutView(Context context, TouchLayout layout) { super(context); this.layout = layout; atlas = BitmapFactory.decodeResource(context.getResources(), R.drawable.rdtabler); }
    void setSkin(int value) { skin = value == 1 ? 1 : 0; invalidate(); }
    void setSelectionListener(SelectionListener listener) { selectionListener = listener; }
    int selected() { return selected; }
    void select(int index) {
        if (index < 0 || index >= TouchLayout.NAMES.length) return;
        selected = index; if (selectionListener != null) selectionListener.onSelected(index); invalidate();
    }
    void setPreviewOpacity(int opacity) { previewOpacity = Math.max(5, Math.min(100, opacity)); invalidate(); }
    void setPreviewSize(int size) { previewSize = Math.max(50, Math.min(200, size)) / 100f; invalidate(); }
    private float[] geometry(float w, float h) {
        int count = TouchLayout.NAMES.length - 1;
        float[] values = new float[count * 4];
        for (int i = 0; i < count; i++) {
            values[i*4] = TouchLayout.clamp(layout.x[i]) / 1000f;
            values[i*4+1] = TouchLayout.clamp(layout.y[i]) / 1000f;
            values[i*4+2] = RADII[i]; values[i*4+3] = Math.max(50, Math.min(200, layout.scale[i])) / 100f;
        }
        float[] base = NativeLaunch.touchCircles(values, w, h, previewSize);
        if (base == null) return null;
        float[] circles = java.util.Arrays.copyOf(base, TouchLayout.NAMES.length * 3);
        float unit = base[2] / (RADII[0] * values[3]);
        float r = Math.min(unit * RADII[count] * Math.max(50, Math.min(200, layout.scale[count])) / 100f, Math.min(w, h) * .5f);
        circles[count*3] = Math.max(r, Math.min(w-r, TouchLayout.clamp(layout.x[count]) * w / 1000f));
        circles[count*3+1] = Math.max(r, Math.min(h-r, TouchLayout.clamp(layout.y[count]) * h / 1000f));
        circles[count*3+2] = r;
        return circles;
    }
    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        setMeasuredDimension(width, resolveSize(Math.max(160, width * 9 / 16), heightSpec));
    }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas); canvas.drawColor(Color.rgb(32, 36, 42));
        float w = getWidth(), h = getHeight();
        float[] circles = geometry(w, h); if (circles == null) return;
        paint.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < TouchLayout.NAMES.length; i++) {
            float x = circles[i*3], y = circles[i*3+1], r = circles[i*3+2];
            int alpha = 255 * previewOpacity * Math.max(5, Math.min(100, layout.opacity[i])) / 10000;
            if (!layout.enabled[i]) alpha = Math.max(20, alpha / 3);
            paint.setStyle(Paint.Style.FILL); paint.setColor(Color.argb(alpha, 24, 30, 36));
            if (i == 10) canvas.drawRoundRect(x-r, y-r*.32f, x+r, y+r*.32f, r*.32f, r*.32f, paint); else canvas.drawCircle(x, y, r, paint);
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(i == selected ? 3 : 1.5f);
            paint.setColor(i == selected ? Color.rgb(151, 210, 247) : Color.argb(alpha, 225, 235, 240));
            if (i == 10) canvas.drawRoundRect(x-r, y-r*.32f, x+r, y+r*.32f, r*.32f, r*.32f, paint); else canvas.drawCircle(x, y, r, paint);
            paint.setStyle(Paint.Style.FILL);
            if (i == 0) {
                paint.setColor(Color.argb(alpha, 225, 235, 240)); paint.setStyle(Paint.Style.STROKE);
                canvas.drawCircle(x, y, r * .24f, paint);
            } else if (skin == 1 && atlas != null && i != 10) {
                int[] icons = {-1, 0, 1, 2, 4, 5, 7, 8, 11, 12, -1, 18};
                int icon = icons[i]; float size = r * 1.1f;
                paint.setColor(Color.WHITE); paint.setAlpha(alpha);
                canvas.drawBitmap(atlas, new Rect((icon % 5) * 96, (icon / 5) * 96, (icon % 5 + 1) * 96, (icon / 5 + 1) * 96),
                    new RectF(x - size * .5f, y - size * .5f, x + size * .5f, y + size * .5f), paint);
            } else {
                paint.setTextSize(Math.max(8, Math.min(16, r * .32f)));
                paint.setColor(Color.argb(alpha, 225, 235, 240)); canvas.drawText(TouchLayout.LABELS[i], x, y + paint.getTextSize() * .35f, paint);
            }
        }
    }
    @Override public boolean onTouchEvent(MotionEvent event) {
        float w = getWidth(), h = getHeight(); if (w <= 0 || h <= 0) return false;
        float[] circles = geometry(w, h); if (circles == null) return false;
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            float best = Float.MAX_VALUE; held = -1;
            for (int i = 0; i < TouchLayout.NAMES.length; i++) {
                float radius = circles[i*3+2], cx = circles[i*3], cy = circles[i*3+1];
                float dx = event.getX() - cx, dy = event.getY() - cy, distance = dx * dx + dy * dy;
                if (distance <= radius * radius * 2.25f && distance <= best) { best = distance; held = i; }
            }
            if (held < 0) return false;
            select(held);
            oldX = layout.x[held]; oldY = layout.y[held];
            getParent().requestDisallowInterceptTouchEvent(true); invalidate(); return true;
        }
        if (held < 0) return false;
        if (event.getActionMasked() == MotionEvent.ACTION_POINTER_DOWN || event.getActionMasked() == MotionEvent.ACTION_POINTER_UP) {
            layout.x[held] = oldX; layout.y[held] = oldY; held = -1;
            getParent().requestDisallowInterceptTouchEvent(false); invalidate(); return true;
        }
        if (event.getActionMasked() == MotionEvent.ACTION_MOVE || event.getActionMasked() == MotionEvent.ACTION_UP) {
            layout.x[held] = TouchLayout.clamp(Math.round(event.getX() * 1000f / w));
            layout.y[held] = TouchLayout.clamp(Math.round(event.getY() * 1000f / h));
            if (event.getActionMasked() == MotionEvent.ACTION_UP) {
                if (!layout.canPlace(held, layout.x[held], layout.y[held])) {
                    layout.x[held] = oldX; layout.y[held] = oldY;
                    Toast.makeText(getContext(), "Controls are too close together", Toast.LENGTH_SHORT).show();
                }
                held = -1; getParent().requestDisallowInterceptTouchEvent(false);
            }
            invalidate(); return true;
        }
        if (event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
            layout.x[held] = oldX; layout.y[held] = oldY; held = -1;
            getParent().requestDisallowInterceptTouchEvent(false); invalidate(); return true;
        }
        return true;
    }
}
