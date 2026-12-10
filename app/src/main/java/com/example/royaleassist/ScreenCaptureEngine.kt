package com.example.royaleassist

import android.content.Context
import android.content.Intent
import android.hardware.display.DisplayManager
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Handler
import android.os.HandlerThread
import android.view.Display

/**
 * Захват кадров экрана через MediaProjection.
 * Работает внутри OverlayService (foreground service с типом mediaProjection).
 */
class ScreenCaptureEngine(private val context: Context) {
    private var projectionManager: MediaProjectionManager? = null
    private var mediaProjection: MediaProjection? = null
    private var imageReader: ImageReader? = null
    private var display: Display? = null
    private var captureThread: HandlerThread? = null
    private var captureHandler: Handler? = null

    var onFrameCaptured: ((ByteArray, Int, Int) -> Unit)? = null

    fun init() {
        projectionManager = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager?
        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        display = dm.getDisplay(Display.DEFAULT_DISPLAY)
    }

    fun start(resultCode: Int, data: Intent?) {
        if (data == null) return
        mediaProjection = projectionManager?.getMediaProjection(resultCode, data)
        val width = display?.width ?: 1080
        val height = display?.height ?: 1920
        // ImageFormat.RGBA_8888 == 1
        imageReader = ImageReader.newInstance(width, height, android.graphics.ImageFormat.RGBA_8888, 2)

        captureThread = HandlerThread("ScreenCapture").apply { start() }
        captureHandler = Handler(captureThread!!.looper)

        mediaProjection?.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() {
                this@ScreenCaptureEngine.stop()
            }
        }, captureHandler)

        val surface = imageReader?.surface ?: return
        mediaProjection?.createVirtualScreen(
            "RoyaleOverlay",
            width, height,
            display?.densityDpi ?: 160,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            surface,
            null, null
        )
    }

    fun stop() {
        captureHandler?.removeCallbacksAndMessages(null)
        captureThread?.quitSafely()
        mediaProjection?.stop()
        mediaProjection = null
        imageReader?.close()
        imageReader = null
    }

    fun requestFrame() {
        val reader = imageReader ?: return
        val image = reader.acquireLatestImage() ?: return
        try {
            val width = image.width
            val height = image.height
            val planes = image.planes
            if (planes.isEmpty()) return
            val buffer = planes[0].buffer
            val pixelStride = planes[0].pixelStride
            val rowStride = planes[0].rowStride
            val rowPadding = rowStride - pixelStride * width
            val bitmapSize = (height * rowStride).toLong()
            val bytes = ByteArray(bitmapSize.toInt())
            buffer.rewind()
            for (i in 0 until height) {
                buffer.get(bytes, i * rowStride, width * pixelStride)
                buffer.position(buffer.position() + rowPadding)
            }
            onFrameCaptured?.invoke(bytes, width, height)
        } finally {
            image.close()
        }
    }
}
