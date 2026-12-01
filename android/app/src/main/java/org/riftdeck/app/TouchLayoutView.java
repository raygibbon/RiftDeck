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
    TouchLayoutView(Context context, TouchLayout layout) { super(context); this.layout = layout; }
    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        setMeasuredDimension(width, resolveSize(Math.max(160, width * 9 / 16), heightSpec));
    }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas); canvas.drawColor(Color.rgb(32, 36, 42));
        float w = getWidth(), h = getHeight(), r = Math.max(18, Math.min(w, h) * .065f);
        paint.setTextAlign(Paint.Align.CENTER); paint.setTextSize(Math.max(11, r * .38f));
        for (int i = 0; i < TouchLayout.NAMES.length; i++) {
            float x = w * layout.x[i] / 1000f, y = h * layout.y[i] / 1000f;
            x = Math.max(r, Math.min(w - r, x)); y = Math.max(r, Math.min(h - r, y));
            paint.setColor(i == held ? Color.rgb(90, 155, 195) : Color.rgb(108, 115, 123)); canvas.drawCircle(x, y, r, paint);
            paint.setColor(Color.WHITE); canvas.drawText(TouchLayout.LABELS[i], x, y + paint.getTextSize() * .35f, paint);
        }
    }
    @Override public boolean onTouchEvent(MotionEvent event) {
        float w = getWidth(), h = getHeight(); if (w <= 0 || h <= 0) return false;
        float radius = Math.max(18, Math.min(w, h) * .065f);
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            float best = radius * radius * 2.25f; held = -1;
            for (int i = 0; i < TouchLayout.NAMES.length; i++) {
                float cx = Math.max(radius, Math.min(w - radius, w * layout.x[i] / 1000f));
                float cy = Math.max(radius, Math.min(h - radius, h * layout.y[i] / 1000f));
                float dx = event.getX() - cx, dy = event.getY() - cy, distance = dx * dx + dy * dy;
                if (distance <= best) { best = distance; held = i; }
            }
            if (held < 0) return false;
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
