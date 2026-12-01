package org.riftdeck.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

/** Drag normalized control centers on a landscape preview. */
final class TouchLayoutView extends View {
    private final TouchLayout layout;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int held = -1, oldX, oldY;
    private int selected = -1, previewOpacity = 35;
    interface SelectionListener { void onSelected(int index); }
    private SelectionListener selectionListener;
    private static final float[] RADII = {.125f, .085f, .070f, .070f, .062f, .062f, .050f, .050f, .050f, .050f, .050f};
    TouchLayoutView(Context context, TouchLayout layout) { super(context); this.layout = layout; }
    void setSelectionListener(SelectionListener listener) { selectionListener = listener; }
    int selected() { return selected; }
    void setPreviewOpacity(int opacity) { previewOpacity = Math.max(5, Math.min(100, opacity)); invalidate(); }
    private float radius(int index, float w, float h) {
        return Math.max(8, Math.min(w, h) * RADII[index] * Math.max(50, Math.min(200, layout.scale[index])) / 100f);
    }
    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        setMeasuredDimension(width, resolveSize(Math.max(160, width * 9 / 16), heightSpec));
    }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas); canvas.drawColor(Color.rgb(32, 36, 42));
        float w = getWidth(), h = getHeight();
        paint.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < TouchLayout.NAMES.length; i++) {
            float r = radius(i, w, h);
            float x = w * layout.x[i] / 1000f, y = h * layout.y[i] / 1000f;
            x = Math.max(r, Math.min(w - r, x)); y = Math.max(r, Math.min(h - r, y));
            int alpha = 255 * previewOpacity * Math.max(5, Math.min(100, layout.opacity[i])) / 10000;
            paint.setStyle(Paint.Style.FILL); paint.setColor(Color.argb(alpha, 24, 30, 36)); canvas.drawCircle(x, y, r, paint);
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(i == selected ? 3 : 1.5f);
            paint.setColor(i == selected ? Color.rgb(151, 210, 247) : Color.argb(alpha, 225, 235, 240)); canvas.drawCircle(x, y, r, paint);
            paint.setStyle(Paint.Style.FILL); paint.setTextSize(Math.max(8, Math.min(16, r * .32f)));
            paint.setColor(Color.WHITE); canvas.drawText(TouchLayout.LABELS[i], x, y + paint.getTextSize() * .35f, paint);
        }
    }
    @Override public boolean onTouchEvent(MotionEvent event) {
        float w = getWidth(), h = getHeight(); if (w <= 0 || h <= 0) return false;
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            float best = Float.MAX_VALUE; held = -1;
            for (int i = 0; i < TouchLayout.NAMES.length; i++) {
                float radius = radius(i, w, h);
                float cx = Math.max(radius, Math.min(w - radius, w * layout.x[i] / 1000f));
                float cy = Math.max(radius, Math.min(h - radius, h * layout.y[i] / 1000f));
                float dx = event.getX() - cx, dy = event.getY() - cy, distance = dx * dx + dy * dy;
                if (distance <= radius * radius * 2.25f && distance <= best) { best = distance; held = i; }
            }
            if (held < 0) return false;
            selected = held; if (selectionListener != null) selectionListener.onSelected(selected);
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
