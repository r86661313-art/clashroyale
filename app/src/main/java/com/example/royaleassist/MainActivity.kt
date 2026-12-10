package com.example.royaleassist

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.royaleassist.databinding.ActivityMainBinding

/**
 * Главный экран приложения.
 * - Проверка и запрос разрешения SYSTEM_ALERT_WINDOW (оверлей поверх других приложений)
 * - Запуск MediaProjection для захвата экрана игры
 * - Запуск/остановка OverlayService (с передачей результата MediaProjection)
 * - Переход в Настройки и Чат
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private const val REQUEST_OVERLAY_PERMISSION = 1001
    private const val REQUEST_MEDIA_PROJECTION = 1002

    // Результат MediaProjection (передаётся в OverlayService через extras Intent)
    private var mediaProjectionResultCode = Activity.RESULT_CANCELED
    private var mediaProjectionData: Intent? = null

    private lateinit var mediaProjectionManager: MediaProjectionManager

    // Ключи extras — должны совпадать с константами в OverlayService
    private const val EXTRA_RESULT_CODE = "com.example.royaleassist.EXTRA_RESULT_CODE"
    private const val EXTRA_MEDIA_PROJECTION_DATA = "com.example.royaleassist.EXTRA_MEDIA_PROJECTION_DATA"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        mediaProjectionManager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        binding.btnStartOverlay.setOnClickListener { startOverlayFlow() }
        binding.btnStopOverlay.setOnClickListener { stopOverlay() }
        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        binding.btnChat.setOnClickListener {
            startActivity(Intent(this, ChatActivity::class.java))
        }

        updateUi()
    }

    private fun startOverlayFlow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                android.net.Uri.parse("package:${packageName}"))
            startActivityForResult(intent, REQUEST_OVERLAY_PERMISSION)
            return
        }
        requestMediaProjection()
    }

    private fun requestMediaProjection() {
        val captureIntent = mediaProjectionManager.createScreenCaptureIntent()
        startActivityForResult(captureIntent, REQUEST_MEDIA_PROJECTION)
    }

    private fun stopOverlay() {
        val intent = Intent(this, OverlayService::class.java).apply { action = "STOP_OVERLAY" }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            stopForegroundService(intent)
        } else {
            stopService(intent)
        }
        Toast.makeText(this, "Оверлей остановлен", Toast.LENGTH_SHORT).show()
        updateUi()
    }

    private fun startOverlayService() {
        val intent = Intent(this, OverlayService::class.java).apply {
            action = "START_OVERLAY"
            putExtra(EXTRA_RESULT_CODE, mediaProjectionResultCode)
            putExtra(EXTRA_MEDIA_PROJECTION_DATA, mediaProjectionData)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        Toast.makeText(this, "Оверлей запущен", Toast.LENGTH_SHORT).show()
        mediaProjectionResultCode = Activity.RESULT_CANCELED
        mediaProjectionData = null
        updateUi()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REQUEST_OVERLAY_PERMISSION -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Settings.canDrawOverlays(this)) {
                    requestMediaProjection()
                } else {
                    Toast.makeText(this, "Разрешение на оверлей не предоставлено", Toast.LENGTH_LONG).show()
                }
            }
            REQUEST_MEDIA_PROJECTION -> {
                mediaProjectionResultCode = resultCode
                mediaProjectionData = data
                if (resultCode == Activity.RESULT_OK && data != null) {
                    startOverlayService()
                } else {
                    Toast.makeText(this, "Захват экрана отменён", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun updateUi() {
        val canDraw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(this)
        } else true
        binding.btnStartOverlay.isEnabled = canDraw
        binding.statusText.text = if (canDraw) "Разрешения получены. Нажмите Старт." else "Нужен доступ к оверлею."
    }
}
