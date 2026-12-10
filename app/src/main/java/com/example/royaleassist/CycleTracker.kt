package com.example.royaleassist

/**
 * Цикл карт соперника. Собирается автоматически по ходу матча:
 * когда соперник впервые разыгрывает карту — она добавляется в пул в порядке первого появления.
 * Показывает текущую и следующую карту в цикле.
 */
class CycleTracker {
    private val cycle = mutableListOf<String>()   // порядок карт в цикле
    private val seen = mutableSetOf<String>()
    private var index = 0

    fun registerPlayed(cardName: String) {
        if (!seen.contains(cardName)) {
            seen.add(cardName)
            cycle.add(cardName)
        }
        // сдвигаем индекс вперёд (упрощённо: каждый новый уникальный — следующий в цикле)
        if (cycle.isNotEmpty()) {
            index = (index + 1) % cycle.size
        }
    }

    fun currentCard(): String? = if (cycle.isEmpty()) null else cycle[index % cycle.size]
    fun nextCard(): String? {
        if (cycle.size < 2) return null
        return cycle[(index + 1) % cycle.size]
    }

    fun size(): Int = cycle.size
    fun reset() {
        cycle.clear()
        seen.clear()
        index = 0
    }
}
