package org.riftdeck.app;

import java.io.File;
import org.libsdl.app.SDLActivity;

/** Debug engine activity. A separate process makes native shutdown repeatable. */
public final class GameActivity extends SDLActivity {
    @Override protected String[] getLibraries() { return new String[]{"SDL2", "openal", "main"}; }
    @Override protected String[] getArguments() {
        File dir = getFilesDir();
        return new String[]{"-iwad", new File(dir, "iwad.wad").getAbsolutePath(),
            "-config", new File(dir, "uzdoom.ini").getAbsolutePath(),
            "-savedir", dir.getAbsolutePath(), "+vid_preferbackend", "2"};
    }
}
