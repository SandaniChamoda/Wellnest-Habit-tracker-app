package com.example.Wellnest.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.example.Wellnest.R

class HabitsProgressChart @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    
    private var habitsData = listOf<Pair<Int, Int>>() // completed, total for each day
    // Match Monday -> Sunday order used by ProgressFragment
    private val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    init {
        barPaint.color = context.getColor(R.color.colorPrimary)
        barPaint.style = Paint.Style.FILL

        textPaint.color = context.getColor(R.color.darkTextSecondary)
        textPaint.textSize = 28f
        textPaint.textAlign = Paint.Align.CENTER

        gridPaint.color = context.getColor(R.color.darkTextSecondary)
        gridPaint.alpha = 50
        gridPaint.strokeWidth = 2f
    }

    fun setData(data: List<Pair<Int, Int>>) {
        habitsData = data
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (habitsData.isEmpty()) {
            // Draw empty state
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.textSize = 36f
            canvas.drawText("No data yet", width / 2f, height / 2f, textPaint)
            return
        }

        val chartHeight = height - 80f
        val chartWidth = width.toFloat()
        val barWidth = chartWidth / (habitsData.size * 2)
        val spacing = barWidth * 0.5f

        // Draw grid lines
        for (i in 0..4) {
            val y = chartHeight * (1 - i / 4f)
            canvas.drawLine(0f, y, chartWidth, y, gridPaint)
        }

        // Find max value for scaling
        val maxValue = habitsData.maxOfOrNull { it.second } ?: 1

        habitsData.forEachIndexed { index, (completed, total) ->
            val x = index * (barWidth + spacing) + spacing
            val percentage = if (total > 0) completed.toFloat() / total else 0f
            val barHeight = chartHeight * percentage * 0.9f

            // Draw bar
            val rect = RectF(
                x,
                chartHeight - barHeight,
                x + barWidth,
                chartHeight
            )
            canvas.drawRoundRect(rect, 12f, 12f, barPaint)

            // Draw value on top of bar
            textPaint.textSize = 28f
            textPaint.textAlign = Paint.Align.CENTER
            val valueText = "$completed/$total"
            canvas.drawText(
                valueText,
                x + barWidth / 2,
                chartHeight - barHeight - 10f,
                textPaint
            )

            // Draw day label
            textPaint.textSize = 24f
            if (index < dayLabels.size) {
                canvas.drawText(
                    dayLabels[index],
                    x + barWidth / 2,
                    height - 20f,
                    textPaint
                )
            }
        }
    }
}
