package com.example.royaleassist

import android.app.Activity
import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.media.projection.MediaProjectionManager
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/**
 * Фоновый сервис оверлея (тип mediaProjection).
 * Управляет OverlayView и захватом экрана.
 * Результат MediaProjection (resultCode + data) приходит из MainActivity через extras Intent.
 */
class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var overlayView: OverlayView
    private var screenCapture: ScreenCaptureEngine? = null
    private var mediaProjectionManager: MediaProjectionManager? = null
    private var isCapturing = false

    // Ключи extras для передачи результата MediaProjection из MainActivity
    private const val EXTRA_RESULT_CODE = "com.example.royaleassist.EXTRA_RESULT_CODE"
    private const val EXTRA_MEDIA_PROJECTION_DATA = "com.example.royaleassist.EXTRA_MEDIA_PROJECTION_DATA"

    private val overlayParams = WindowManager.LayoutParams(
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.MATCH_PARENT,
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        },
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = Gravity.TOP or Gravity.LEFT
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        overlayView = OverlayView(this)
        OverlayView.instance = overlayView
        mediaProjectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        screenCapture = ScreenCaptureEngine(this)
        screenCapture?.init()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        when (action) {
            "START_OVERLAY" -> {
                startOverlay()
                // Приём результата MediaProjection из MainActivity (через startForegroundService intent extras)
                val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, -1) ?: -1
                val data = intent?.getParcelableExtra<Intent>(EXTRA_MEDIA_PROJECTION_DATA)
                if (resultCode == Activity.RESULT_OK && data != null) {
                    screenCapture?.start(resultCode, data)
                    isCapturing = true
                }
            }
            "STOP_OVERLAY" -> stopOverlay()
            "TOGGLE_CAPTURE" -> toggleCapture()
        }
        return START_STICKY
    }

    private fun startOverlay() {
        startForeground(1, buildNotification())
        windowManager.addView(overlayView, overlayParams)
        OverlayManager(applicationContext).isOverlayVisible = true
    }

    private fun stopOverlay() {
        windowManager.removeView(overlayView)
        stopForeground(true)
        stopSelf()
        OverlayManager(applicationContext).isOverlayVisible = false
        stopCapture()
    }

    private fun toggleCapture() {
        if (isCapturing) stopCapture() else startCapture()
    }

    /** Запуск захвата экрана (требует resultCode/data, которые приходят в onStartCommand) */
    private fun startCapture() {
        screenCapture?.stop()
        screenCapture = null
        screenCapture = ScreenCaptureEngine(this)
        screenCapture?.init()
        isCapturing = true
    }

    private fun stopCapture() {
        screenCapture?.stop()
        isCapturing = false
    }

    private fun buildNotification(): Notification {
        val channelId = "royale_overlay_channel"
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                channelId, "Royale Overlay",
                android.app.NotificationManager.IMPORTANCE_LOW
            )
            (getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager)
                .createNotificationChannel(channel)
        }
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pending = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Royale Assist — оверлей активен")
            .setContentText("Тихий помощник поверх Clash Royale")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(pending)
            .setOngoing(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        stopCapture()
        super.onDestroy()
    }
}
