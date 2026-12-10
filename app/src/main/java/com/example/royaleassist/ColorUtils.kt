package com.example.royaleassist

import android.graphics.Color

object ColorUtils {
    // Стандартные палитры под разные Intent'ы
    enum class HintType { DEFENSE, COUNTER, SPELL_AOE, CARD_HIGHLIGHT }

    // Базовые цвета (ARGB с альфой для оверлея)
    fun defenseColor(): Int = Color.parseColor("#4CAF50")   // зелёный — защита
    fun counterColor(): Int = Color.parseColor("#2196F3")   // синий — контратака
    fun spellColor(): Int = Color.parseColor("#FF5722")     // оранжевый — заклинание
    fun highlightColor(): Int = Color.parseColor("#FFC107") // жёлтый — выделение карты руки

    // Генерация случайного цвета с хорошей читаемостью (насыщенный, не слишком светлый)
    fun randomColor(): Int {
        val r = (Math.random() * 255).toInt()
        val g = (Math.random() * 255).toInt()
        val b = (Math.random() * 255).toInt()
        // Гарантируем насыщенность: хотя бы один канал яркий
        return Color.argb(140, coerce(r), coerce(g), coerce(b))
    }

    private fun coerce(v: Int): Int = if (v < 90) 90 + (v % 160) else v

    // Цвет обводки — контрастный к заливке (белый или чёрный по яркости)
    fun strokeColorFor(fill: Int): Int {
        val r = Color.red(fill)
        val g = Color.green(fill)
        val b = Color.blue(fill)
        val luminance = (0.299 * r + 0.587 * g + 0.114 * b) / 255
        return if (luminance > 0.5) Color.BLACK else Color.WHITE
    }
}
