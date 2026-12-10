package com.example.royaleassist

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.royaleassist.databinding.ActivitySettingsBinding

/**
 * Настройки приложения:
 * - API-ключ нейросети, провайдер/эндпоинт, модель
 * - Включение/выключение чата с ИИ
 * - Ручные цвета подсказок + режим генерации рандомных цветов
 * - Калибровка областей экрана (ROI)
 */
class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var prefs: SharedPreferences

    companion object {
        const val PREF_API_KEY = "pref_api_key"
        const val PREF_PROVIDER = "pref_provider"
        const val PREF_ENDPOINT = "pref_endpoint"
        const val PREF_MODEL = "pref_model"
        const val PREF_CHAT_ENABLED = "pref_chat_enabled"
        const val PREF_RANDOM_COLORS = "pref_random_colors"
        const val PREF_COLOR_DEFENSE = "pref_color_defense"
        const val PREF_COLOR_COUNTER = "pref_color_counter"
        const val PREF_COLOR_SPELL = "pref_color_spell"
        const val PREF_COLOR_HIGHLIGHT = "pref_color_highlight"
        const val PREF_ROI_LEFT = "pref_roi_left"
        const val PREF_ROI_TOP = "pref_roi_top"
        const val PREF_ROI_RIGHT = "pref_roi_right"
        const val PREF_ROI_BOTTOM = "pref_roi_bottom"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        prefs = getSharedPreferences("royale_assist_prefs", Context.MODE_PRIVATE)

        // Загрузка сохранённых значений
        binding.etApiKey.setText(prefs.getString(PREF_API_KEY, "") ?: "")
        binding.etEndpoint.setText(prefs.getString(PREF_ENDPOINT, "https://api.openai.com/") ?: "https://api.openai.com/")
        binding.etModel.setText(prefs.getString(PREF_MODEL, "gpt-4o-mini") ?: "gpt-4o-mini")
        binding.spProvider.setSelection(savedProviderIndex())
        binding.cbChatEnabled.isChecked = prefs.getBoolean(PREF_CHAT_ENABLED, true)
        binding.cbRandomColors.isChecked = prefs.getBoolean(PREF_RANDOM_COLORS, false)

        binding.etColorDefense.setText(prefs.getString(PREF_COLOR_DEFENSE, "#4CAF50") ?: "#4CAF50")
        binding.etColorCounter.setText(prefs.getString(PREF_COLOR_COUNTER, "#2196F3") ?: "#2196F3")
        binding.etColorSpell.setText(prefs.getString(PREF_COLOR_SPELL, "#FF5722") ?: "#FF5722")
        binding.etColorHighlight.setText(prefs.getString(PREF_COLOR_HIGHLIGHT, "#FFC107") ?: "#FFC107")

        binding.etRoiLeft.setText(prefs.getString(PREF_ROI_LEFT, "0") ?: "0")
        binding.etRoiTop.setText(prefs.getString(PREF_ROI_TOP, "0") ?: "0")
        binding.etRoiRight.setText(prefs.getString(PREF_ROI_RIGHT, "1080") ?: "1080")
        binding.etRoiBottom.setText(prefs.getString(PREF_ROI_BOTTOM, "1920") ?: "1920")

        // Кнопка генерации рандомных цветов
        binding.btnRandomColors.setOnClickListener {
            binding.etColorDefense.setText(randomHexColor())
            binding.etColorCounter.setText(randomHexColor())
            binding.etColorSpell.setText(randomHexColor())
            binding.etColorHighlight.setText(randomHexColor())
            Toast.makeText(this, "Цвета сгенерированы случайно", Toast.LENGTH_SHORT).show()
        }

        // Переключатель режима рандомных цветов
        binding.cbRandomColors.setOnCheckedChangeListener { _, isChecked ->
            val enabled = isChecked
            binding.etColorDefense.isEnabled = !enabled
            binding.etColorCounter.isEnabled = !enabled
            binding.etColorSpell.isEnabled = !enabled
            binding.etColorHighlight.isEnabled = !enabled
        }
        binding.etColorDefense.isEnabled = !binding.cbRandomColors.isChecked
        binding.etColorCounter.isEnabled = !binding.cbRandomColors.isChecked
        binding.etColorSpell.isEnabled = !binding.cbRandomColors.isChecked
        binding.etColorHighlight.isEnabled = !binding.cbRandomColors.isChecked

        // Кнопка сохранения
        binding.btnSave.setOnClickListener { saveSettings() }
    }

    private fun savedProviderIndex(): Int {
        val provider = prefs.getString(PREF_PROVIDER, "OpenAI") ?: "OpenAI"
        return when (provider) {
            "OpenAI" -> 0
            "Anthropic" -> 1
            "Google" -> 2
            "Другое" -> 3
            else -> 0
        }
    }

    private fun randomHexColor(): String {
        val r = (Math.random() * 255).toInt()
        val g = (Math.random() * 255).toInt()
        val b = (Math.random() * 255).toInt()
        return "#${r.toString(16).padStart(2, '0')}${g.toString(16).padStart(2, '0')}${b.toString(16).padStart(2, '0')}"
    }

    private fun saveSettings() {
        val editor = prefs.edit()
        editor.putString(PREF_API_KEY, binding.etApiKey.text?.toString() ?: "")
        editor.putString(PREF_PROVIDER, binding.spProvider.selectedItem.toString())
        editor.putString(PREF_ENDPOINT, binding.etEndpoint.text?.toString() ?: "")
        editor.putString(PREF_MODEL, binding.etModel.text?.toString() ?: "")
        editor.putBoolean(PREF_CHAT_ENABLED, binding.cbChatEnabled.isChecked)
        editor.putBoolean(PREF_RANDOM_COLORS, binding.cbRandomColors.isChecked)
        editor.putString(PREF_COLOR_DEFENSE, binding.etColorDefense.text?.toString() ?: "#4CAF50")
        editor.putString(PREF_COLOR_COUNTER, binding.etColorCounter.text?.toString() ?: "#2196F3")
        editor.putString(PREF_COLOR_SPELL, binding.etColorSpell.text?.toString() ?: "#FF5722")
        editor.putString(PREF_COLOR_HIGHLIGHT, binding.etColorHighlight.text?.toString() ?: "#FFC107")
        editor.putString(PREF_ROI_LEFT, binding.etRoiLeft.text?.toString() ?: "0")
        editor.putString(PREF_ROI_TOP, binding.etRoiTop.text?.toString() ?: "0")
        editor.putString(PREF_ROI_RIGHT, binding.etRoiRight.text?.toString() ?: "1080")
        editor.putString(PREF_ROI_BOTTOM, binding.etRoiBottom.text?.toString() ?: "1920")
        editor.apply()

        // Синхронизируем цвета в OverlayManager (если оверлей уже работает)
        val manager = OverlayManager(applicationContext)
        manager.defenseColor = parseColor(binding.etColorDefense.text?.toString() ?: "#4CAF50", ColorUtils.defenseColor())
        manager.counterColor = parseColor(binding.etColorCounter.text?.toString() ?: "#2196F3", ColorUtils.counterColor())
        manager.spellColor = parseColor(binding.etColorSpell.text?.toString() ?: "#FF5722", ColorUtils.spellColor())
        manager.highlightColor = parseColor(binding.etColorHighlight.text?.toString() ?: "#FFC107", ColorUtils.highlightColor())
        manager.randomColorsEnabled = binding.cbRandomColors.isChecked
        if (binding.cbRandomColors.isChecked) manager.randomizeColors()

        Toast.makeText(this, "Настройки сохранены", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun parseColor(hex: String, fallback: Int): Int {
        return try { Color.parseColor(hex) } catch (e: Exception) { fallback }
    }
}
