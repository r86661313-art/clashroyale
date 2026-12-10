package com.example.royaleassist;

import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.projection.MediaProjection;
import android.os.Handler;
import android.view.Surface;

/**
 * Java helper that wraps MediaProjection.createVirtualScreen().
 * Uses reflection to work around Kotlin/Java compiler quirks resolving
 * the createVirtualScreen method on MediaProjection.
 */
public class ScreenCaptureHelper {
    @SuppressWarnings("unchecked")
    public static VirtualDisplay createVirtualScreen(
            MediaProjection mp, String name, int width, int height, int dpi,
            int flags, Surface surface, VirtualDisplay.Callback callback, Handler handler) {
        try {
            java.lang.reflect.Method m = MediaProjection.class.getMethod(
                    "createVirtualScreen",
                    String.class, int.class, int.class, int.class, int.class,
                    Surface.class, VirtualDisplay.Callback.class, Handler.class);
            return (VirtualDisplay) m.invoke(mp, name, width, height, dpi, flags, surface, callback, handler);
        } catch (Exception e) {
            throw new RuntimeException("createVirtualScreen failed", e);
        }
    }
}
