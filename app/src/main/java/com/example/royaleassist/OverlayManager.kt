package com.example.royaleassist

import android.content.Context

/**
 * Координирует состояние оверлея: что показывать, какую подсказку рисовать.
 */
class OverlayManager(context: Context) {
    val elixirTracker = ElixirTracker()
    val cycleTracker = CycleTracker()
    val cardDetector = CardDetector()

    var showChat: Boolean = true
    var isOverlayVisible: Boolean = false
    var defenseColor: Int = ColorUtils.defenseColor()
    var counterColor: Int = ColorUtils.counterColor()
    var spellColor: Int = ColorUtils.spellColor()
    var highlightColor: Int = ColorUtils.highlightColor()
    var randomColorsEnabled: Boolean = false

    fun randomizeColors() {
        defenseColor = ColorUtils.randomColor()
        counterColor = ColorUtils.randomColor()
        spellColor = ColorUtils.randomColor()
        highlightColor = ColorUtils.randomColor()
    }

    fun resetTracking() {
        elixirTracker.reset()
        cycleTracker.reset()
    }
}
