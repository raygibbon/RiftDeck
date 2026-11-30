package org.riftdeck.app;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.RelativeLayout;
import java.io.File;
import org.libsdl.app.SDLActivity;

/** SDL engine activity with basic on-screen controls for the base games. */
public final class GameActivity extends SDLActivity {
    private final Handler turnHandler = new Handler(Looper.getMainLooper());
    @Override protected void onPause() {
        turnHandler.removeCallbacksAndMessages(null);
        super.onPause();
    }
    @Override protected String[] getLibraries() { return new String[]{"SDL2", "openal", "main"}; }
    @Override protected String[] getArguments() {
        File dir = getFilesDir();
        return new String[]{"-iwad", new File(dir, "selected-iwad.wad").getAbsolutePath(),
            "-config", new File(dir, "uzdoom.ini").getAbsolutePath(),
            "-savedir", dir.getAbsolutePath(), "+vid_preferbackend", "2"};
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        addControl("▲", KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_W, true, 1, 1);
        addControl("▼", KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_S, true, 1, 0);
        addControl("◀", KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_A, true, 0, 0);
        addControl("▶", KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_D, true, 2, 0);
        addControl("FIRE", 0, 0, false, 0, 0);
        addControl("USE", KeyEvent.KEYCODE_E, 0, false, 1, 0);
        addControl("OK", KeyEvent.KEYCODE_ENTER, 0, false, 0, 1);
        addControl("MENU", KeyEvent.KEYCODE_ESCAPE, 0, false, 1, 1);
        addTurnControl("TURN ◀", -12, 1);
        addTurnControl("TURN ▶", 12, 0);
    }
    private void addTurnControl(String label, int delta, int column) {
        float density = getResources().getDisplayMetrics().density;
        int size = (int)(58 * density), margin = (int)(8 * density);
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(10);
        button.setPadding(0, 0, 0, 0);
        button.setAlpha(0.65f);
        Runnable turn = new Runnable() {
            @Override public void run() {
                SDLActivity.onNativeMouse(0, MotionEvent.ACTION_MOVE, delta, 0, true);
                turnHandler.postDelayed(this, 32);
            }
        };
        button.setOnTouchListener((view, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: turnHandler.post(turn); return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: turnHandler.removeCallbacks(turn); return true;
                default: return true;
            }
        });
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(size, size);
        params.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        params.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        params.bottomMargin = margin + 2 * (size + margin);
        params.rightMargin = margin + column * (size + margin);
        mLayout.addView(button, params);
    }
    private void addControl(String label, int key, int gameKey, boolean left, int column, int row) {
        float density = getResources().getDisplayMetrics().density;
        int size = (int)(58 * density), margin = (int)(8 * density);
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(12);
        button.setPadding(0, 0, 0, 0);
        button.setAlpha(0.65f);
        button.setOnTouchListener((view, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (key == 0) SDLActivity.onNativeMouse(1, MotionEvent.ACTION_DOWN, 0, 0, true);
                    else { SDLActivity.onNativeKeyDown(key); if (gameKey != 0) SDLActivity.onNativeKeyDown(gameKey); }
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (key == 0) SDLActivity.onNativeMouse(0, MotionEvent.ACTION_UP, 0, 0, true);
                    else { SDLActivity.onNativeKeyUp(key); if (gameKey != 0) SDLActivity.onNativeKeyUp(gameKey); }
                    return true;
                default: return true;
            }
        });
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(size, size);
        params.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        params.addRule(left ? RelativeLayout.ALIGN_PARENT_LEFT : RelativeLayout.ALIGN_PARENT_RIGHT);
        params.bottomMargin = margin + row * (size + margin);
        if (left) params.leftMargin = margin + column * (size + margin);
        else params.rightMargin = margin + column * (size + margin);
        mLayout.addView(button, params);
    }
}
