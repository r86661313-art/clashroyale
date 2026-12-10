package com.example.royaleassist

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import android.view.WindowManager

/**
 * Полупрозрачный системный оверлей. Рисует поверх всех приложений.
 * Элементы:
 *   - подсветка рекомендуемой карты в руке (круг с обводкой)
 *   - подсветка целевой клетки на поле (квадрат с обводкой)
 *   - зона заклинания по площади (круг AoE с обводкой)
 *   - цвета настраиваемые / рандомные
 */
class OverlayView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paintFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val paintStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 6f }
    private val paintText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 32f
        textAlign = Paint.Align.CENTER
        setFakeBoldText(true)
    }

    // Состояние подсказок
    var hintCard: HintCard? = null
    var hintCell: HintCell? = null
    var hintSpell: HintSpell? = null
    var hintText: String? = null

    data class HintCard(val name: String, val cx: Float, val cy: Float, val radius: Float, val color: Int)
    data class HintCell(val x: Float, val y: Float, val size: Float, val color: Int)
    data class HintSpell(val cx: Float, val cy: Float, val radius: Float, val color: Int, val label: String)

    fun setHints(card: HintCard?, cell: HintCell?, spell: HintSpell?, text: String?) {
        hintCard = card
        hintCell = cell
        hintSpell = spell
        hintText = text
        invalidate()
    }

    fun clear() {
        hintCard = null
        hintCell = null
        hintSpell = null
        hintText = null
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Kartenhighlight (рука)
        hintCard?.let { c ->
            paintFill.color = c.color
            paintStroke.color = ColorUtils.strokeColorFor(c.color)
            canvas.drawCircle(c.cx, c.cy, c.radius, paintFill)
            canvas.drawCircle(c.cx, c.cy, c.radius, paintStroke)
            canvas.drawText("Карта: ${c.name}", c.cx, c.cy - c.radius - 16, paintText)
        }

        // Целевая клетка
        hintCell?.let { c ->
            paintFill.color = c.color
            paintStroke.color = ColorUtils.strokeColorFor(c.color)
            canvas.drawRect(c.x - c.size/2, c.y - c.size/2, c.x + c.size/2, c.y + c.size/2, paintFill)
            canvas.drawRect(c.x - c.size/2, c.y - c.size/2, c.x + c.size/2, c.y + c.size/2, paintStroke)
            canvas.drawText("Ставить", c.x, c.y + 10, paintText)
        }

        // Зона заклинания (AoE)
        hintSpell?.let { s ->
            paintFill.color = s.color
            paintStroke.color = ColorUtils.strokeColorFor(s.color)
            canvas.drawCircle(s.cx, s.cy, s.radius, paintFill)
            canvas.drawCircle(s.cx, s.cy, s.radius, paintStroke)
            canvas.drawText(s.label, s.cx, s.cy + 10, paintText)
        }

        // Текст подсказки
        hintText?.let { t ->
            paintText.color = Color.WHITE
            canvas.drawText(t, width / 2f, height - 60f, paintText)
        }
    }

    companion object {
        var instance: OverlayView? = null
    }
}
