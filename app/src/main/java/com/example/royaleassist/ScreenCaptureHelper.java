package com.example.royaleassist;

import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.projection.MediaProjection;
import android.os.Handler;
import android.view.Surface;

/**
 * Java helper that wraps MediaProjection.createVirtualScreen().
 * Workaround for a Kotlin compiler quirk where createVirtualScreen()
 * is reported as an unresolved reference on MediaProjection.
 */
public class ScreenCaptureHelper {
    public static VirtualDisplay createVirtualScreen(
            MediaProjection mp, String name, int width, int height, int dpi,
            int flags, Surface surface, MediaProjection.Callback callback, Handler handler) {
        return mp.createVirtualScreen(name, width, height, dpi, flags, surface, callback, handler);
    }
}
