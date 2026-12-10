package com.example.royaleassist

/**
 * Подсчёт эликсира противника по ходу матча.
 * Логика "как живой игрок в голове":
 *   - старт: 8 или 10 эликсира (зависит от режима)
 *   - регенерация: 1x / 2x / 3x (один эликсир каждые ~2.8с / 1.4с / 0.9с)
 *   - при разыгрыше карты соперником — вычитаем её стоимость
 */
class ElixirTracker {
    private var currentElixir = 0
    private var startElixir = 8
    private var regenRate = 1.0   // 1.0, 2.0, 3.0
    private var lastUpdateMs = 0L

    fun start(initialElixir: Int = 8, rate: Double = 1.0) {
        startElixir = initialElixir
        currentElixir = initialElixir
        regenRate = rate
        lastUpdateMs = System.currentTimeMillis()
    }

    fun reset() {
        currentElixir = startElixir
        lastUpdateMs = System.currentTimeMillis()
    }

    /** Вызывается раз в тик (например, каждые 200 мс) для накопления регена */
    fun tick(now: Long = System.currentTimeMillis()) {
        val dt = (now - lastUpdateMs).toDouble() / 1000.0
        lastUpdateMs = now
        val gain = dt * regenRate / 2.8   // ~1 эликсир за 2.8с при 1x
        currentElixir = Math.min(10, (currentElixir + gain).toInt())
    }

    fun spend(amount: Int) {
        currentElixir = Math.max(0, currentElixir - amount)
    }

    fun getCurrent(): Int = currentElixir
    fun getStart(): Int = startElixir
    fun setStart(value: Int) { startElixir = value; currentElixir = value }
    fun setRate(rate: Double) { regenRate = rate }
}
