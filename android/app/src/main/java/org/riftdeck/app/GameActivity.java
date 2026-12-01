package org.riftdeck.app;

import android.os.Bundle;
import org.libsdl.app.SDLActivity;

/**
 * SDL engine activity.
 *
 * Touchscreen controls are provided natively by the RiftDeck touch overlay
 * (src/riftdeck/rift_touch.cpp) rendered on UZDoom's own 2D renderer, not by
 * Android Views. Removing Java on-screen buttons lets SDL deliver full
 * multitouch (SDL_FINGERDOWN/MOTION/UP) to the native event pump. SDL2
 * synthetic touch->mouse events are disabled/filtered natively.
 */
public final class GameActivity extends SDLActivity {
    // Keep the cross-process lock alive until this dedicated engine process
    // exits; a fresh native process is required for every engine session.
    private EngineLock engineLock;
    private String session;
    /** Called from the native SDL thread before it exits after a fatal error. */
    public void reportNativeFatal(String detail) {
        android.util.Log.e("RiftDeck", "session=" + session + " phase=FAILED: " + detail);
        setResult(RESULT_CANCELED, new android.content.Intent().putExtra("engine_error", detail));
    }
    @Override protected void onCreate(Bundle state) {
        try { engineLock = EngineLock.acquire(getFilesDir(), 1000); }
        catch (java.io.IOException e) { throw new IllegalStateException("Cannot start engine: " + e.getMessage(), e); }
        session = getIntent().getStringExtra("session");
        android.util.Log.i("RiftDeck", "session=" + session + " phase=INITIALIZING pid=" + android.os.Process.myPid());
        try {
            System.loadLibrary("sndfile");
            android.util.Log.i("RiftDeck", "session=" + session + " audio decoder libsndfile loaded");
        } catch (UnsatisfiedLinkError error) {
            android.util.Log.e("RiftDeck", "session=" + session + " audio decoder libsndfile unavailable: " + error.getMessage());
        }
        super.onCreate(state);
    }
    @Override protected void onDestroy() {
        android.util.Log.i("RiftDeck", "session=" + session + " phase=STOPPING pid=" + android.os.Process.myPid());
        super.onDestroy();
        android.util.Log.i("RiftDeck", "session=" + session + " phase=EXITED pid=" + android.os.Process.myPid());
        android.os.Process.killProcess(android.os.Process.myPid());
    }
    @Override public void setOrientationBis(int w, int h, boolean resizable, String hint) {
        super.setOrientationBis(w, h, resizable, "LandscapeLeft LandscapeRight");
    }
    @Override protected String[] getLibraries() { return new String[]{"SDL2", "openal", "main"}; }
    @Override protected String[] getArguments() {
        String iwad = getIntent().getStringExtra("iwad");
        String config = getIntent().getStringExtra("config");
        String saves = getIntent().getStringExtra("saves");
        String[] mods = getIntent().getStringArrayExtra("mods");
        String[] args = NativeLaunch.buildArgs(iwad, mods, config, saves);
        String[] touchOptions = getIntent().getStringArrayExtra("touch_options");
        if (touchOptions == null) touchOptions = new String[0];
        String[] profileOptions = getIntent().getStringArrayExtra("profile_options");
        if (profileOptions == null) profileOptions = new String[0];
        String[] withRenderer = java.util.Arrays.copyOf(args, args.length + 2 + touchOptions.length + profileOptions.length);
        // OpenGL ES renderer (UZDoom BACKEND_OPENGLES=2). The touch overlay
        // uses UZDoom's renderer-agnostic 2D layer, not SDL_Renderer, so it
        // also works if Vulkan (BACKEND_VULKAN=1) is selected.
        withRenderer[args.length] = "+vid_preferbackend";
        withRenderer[args.length + 1] = "2";
        System.arraycopy(touchOptions, 0, withRenderer, args.length + 2, touchOptions.length);
        System.arraycopy(profileOptions, 0, withRenderer, args.length + 2 + touchOptions.length, profileOptions.length);
        android.util.Log.i("RiftDeck", "session=" + session + " effective launch arguments=" + java.util.Arrays.toString(withRenderer));
        return withRenderer;
    }
    @Override protected void onPause() {
        // release all held touch/controller input before backgrounding
        super.onPause();
    }
}
