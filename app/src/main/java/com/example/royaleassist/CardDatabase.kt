package com.example.royaleassist

data class ClashCard(
    val id: Int,
    val name: String,
    val elixirCost: Int,
    val type: CardType,       // troop / building / spell
    val isAoe: Boolean = false,
    val aoeRadius: Float = 0f
)

enum class CardType { TROOP, BUILDING, SPELL }

object CardDatabase {
    // Базовая база карт с cost эликсира (стандартные карты Clash Royale)
    val ALL: Map<String, ClashCard> = mapOf(
        "Ніці" to ClashCard(1, "Ніці", 3, CardType.SPELL, true, 3.5f),
        "Огненний шар" to ClashCard(2, "Огненний шар", 4, CardType.SPELL, true, 2.5f),
        "Зілля" to ClashCard(3, "Зілля", 3, CardType.SPELL, true, 3.0f),
        "Валкирія" to ClashCard(4, "Валкирія", 4, CardType.TROOP),
        "Рицар" to ClashCard(5, "Рицар", 3, CardType.TROOP),
        "Великан" to ClashCard(6, "Великан", 5, CardType.TROOP),
        "Лукокрабец" to ClashCard(7, "Лукокрабец", 3, CardType.TROOP),
        "Маг" to ClashCard(8, "Маг", 5, CardType.TROOP),
        "Дракон" to ClashCard(9, "Дракон", 4, CardType.TROOP),
        "Пека" to ClashCard(10, "Пека", 7, CardType.TROOP),
        "Міні ПЕКА" to ClashCard(11, "Міні ПЕКА", 4, CardType.TROOP),
        "Балун" to ClashCard(12, "Балун", 5, CardType.TROOP),
        "Гоблінська бочка" to ClashCard(13, "Гоблінська бочка", 3, CardType.TROOP),
        "Леciaк" to ClashCard(14, "Леciaк", 1, CardType.TROOP),
        "Скелети" to ClashCard(15, "Скелети", 1, CardType.TROOP),
        "Гарпунна कुखта" to ClashCard(16, "Гарпунна кухта", 4, CardType.BUILDING),
        "Канон" to ClashCard(17, "Канон", 3, CardType.BUILDING),
        "Т然ушка" to ClashCard(18, "Т然ушка", 3, CardType.BUILDING)
    )

    fun getByName(name: String): ClashCard? = ALL[name]

    fun elixirCost(name: String): Int = getByName(name)?.elixirCost ?: 0
}
