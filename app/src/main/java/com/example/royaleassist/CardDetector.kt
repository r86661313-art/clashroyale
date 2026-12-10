package com.example.royaleassist

/**
 * Компьютерное зрение: определение карты соперника по кадру экрана.
 * В текущей реализации — заглушка (stub). Здесь можно подключить:
 *   - TensorFlow Lite модель,
 *   - ML Kit,
 *   - OpenCV шаблоны,
 *   - или отправку кадра в ИИ API.
 */
class CardDetector {
    interface Listener {
        fun onCardDetected(cardName: String, confidence: Float, x: Float, y: Float)
    }

    var listener: Listener? = null
    var isEnabled = false

    fun analyzeFrame(bytes: ByteArray, width: Int, height: Int) {
        if (!isEnabled) return
        // Заглушка: ничего не распознаём. Реальная CV-логика вставляется здесь.
        // Пример вызова:
        // listener?.onCardDetected("Рицар", 0.92f, width/2f, height/2f)
    }

    fun setEnabled(enabled: Boolean) { isEnabled = enabled }
}
