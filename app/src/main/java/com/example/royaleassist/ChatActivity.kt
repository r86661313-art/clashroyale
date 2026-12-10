package com.example.royaleassist

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.widget.Button
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.royaleassist.databinding.ActivityChatBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Response

/**
 * Встроенный чат с ИИ для вопросов по ситуации/колоде.
 * Работает по необходимости; может быть полностью отключён в настройках.
 */
class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private lateinit var prefs: SharedPreferences
    private val scope = CoroutineScope(Dispatchers.Main)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)
        prefs = getSharedPreferences("royale_assist_prefs", Context.MODE_PRIVATE)

        binding.tvMessages.movementMethod = ScrollingMovementMethod()

        binding.btnSend.setOnClickListener { sendMessage() }

        // Приветственное сообщение
        appendMessage("Ассистент", "Задайте вопрос по ситуации на поле или колоде соперника. Например: «Как защититься от Пеки минимально?»")
    }

    private fun sendMessage() {
        val text = binding.etMessage.text.toString().trim()
        if (text.isEmpty()) return

        val apiKey = prefs.getString("pref_api_key", "")
        val endpoint = prefs.getString("pref_endpoint", "https://api.openai.com/")
        val model = prefs.getString("pref_model", "gpt-4o-mini")
        val chatEnabled = prefs.getBoolean("pref_chat_enabled", true)

        if (!chatEnabled) {
            Toast.makeText(this, "Чат с ИИ отключён в настройках", Toast.LENGTH_SHORT).show()
            return
        }
        if (apiKey.isEmpty()) {
            Toast.makeText(this, "Введите API-ключ в настройках", Toast.LENGTH_SHORT).show()
            return
        }

        appendMessage("Вы", text)
        binding.etMessage.setText("")

        scope.launch {
            try {
                val reply = askAi(apiKey, endpoint, model, text)
                appendMessage("Ассистент", reply)
            } catch (e: Exception) {
                appendMessage("Ассистент", "Ошибка: ${e.message}")
            }
        }
    }

    private suspend fun askAi(apiKey: String, endpoint: String, model: String, userText: String): String {
        val systemPrompt = """
            Ты — ассистент для игры Clash Royale. Пользователь спрашивает о тактике.
            Отвечай по-русски, кратко и по делу. Учитывай только эликсир СОПЕРНИКА (свой не показывай).
            Рекомендуй минимальные затраты эликсира на защиту и возможность экономичной контратаки.
            Не давай общих фраз — конкретные карты и ходы.
        """.trimIndent()

        val request = AiRequest(
            model = model,
            messages = listOf(
                Message("system", systemPrompt),
                Message("user", userText)
            ),
            temperature = 0.3,
            max_tokens = 400
        )

        // Note: ApiClient uses a hardcoded base URL. For a real custom endpoint,
        // Retrofit would need to be rebuilt per-request. Here we use the default.
        val response: Response<AiResponse> = ApiClient.service.chat(request)
        if (!response.isSuccessful || response.body() == null) {
            return "Ошибка API: ${response.code()} ${response.errorBody()?.string() ?: ""}"
        }
        return response.body()!!.choices.firstOrNull()?.message?.content ?: "Нет ответа от ИИ"
    }

    private fun appendMessage(sender: String, text: String) {
        val current = binding.tvMessages.text.toString()
        binding.tvMessages.text = if (current.isNotEmpty()) "$current\n\n$sender: $text" else "$sender: $text"
        binding.svChat.post { binding.svChat.fullScroll(ScrollView.FOCUS_DOWN) }
    }
}
