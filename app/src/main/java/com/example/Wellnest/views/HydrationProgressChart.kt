package com.example.Wellnest.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.example.Wellnest.R

class HydrationProgressChart @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val goalLinePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    
    private var waterData = listOf<Int>() // glasses per day
    private var dailyGoal = 8
    // Match Monday -> Sunday order used by ProgressFragment
    private val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    init {
        barPaint.color = context.getColor(R.color.colorAccent)
        barPaint.style = Paint.Style.FILL

        goalLinePaint.color = context.getColor(R.color.colorSuccess)
        goalLinePaint.strokeWidth = 4f
        goalLinePaint.style = Paint.Style.STROKE

        textPaint.color = context.getColor(R.color.darkTextSecondary)
        textPaint.textSize = 28f
        textPaint.textAlign = Paint.Align.CENTER

        gridPaint.color = context.getColor(R.color.darkTextSecondary)
        gridPaint.alpha = 50
        gridPaint.strokeWidth = 2f
    }

    fun setData(data: List<Int>, goal: Int = 8) {
        waterData = data
        dailyGoal = goal
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (waterData.isEmpty()) {
            // Draw empty state
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.textSize = 36f
            canvas.drawText("No data yet", width / 2f, height / 2f, textPaint)
            return
        }

        val chartHeight = height - 80f
        val chartWidth = width.toFloat()
        val barWidth = chartWidth / (waterData.size * 2)
        val spacing = barWidth * 0.5f

        // Draw grid lines
        for (i in 0..4) {
            val y = chartHeight * (1 - i / 4f)
            canvas.drawLine(0f, y, chartWidth, y, gridPaint)
        }

        // Find max value for scaling (at least the goal)
        val maxValue = maxOf(waterData.maxOrNull() ?: dailyGoal, dailyGoal)

        // Draw goal line
        val goalY = chartHeight * (1 - dailyGoal.toFloat() / maxValue)
        canvas.drawLine(0f, goalY, chartWidth, goalY, goalLinePaint)
        
        // Draw goal label
        textPaint.textSize = 24f
        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("Goal: $dailyGoal", 10f, goalY - 10f, textPaint)

        waterData.forEachIndexed { index, glasses ->
            val x = index * (barWidth + spacing) + spacing
            val barHeight = if (maxValue > 0) {
                chartHeight * (glasses.toFloat() / maxValue) * 0.9f
            } else 0f

            // Draw bar
            val rect = RectF(
                x,
                chartHeight - barHeight,
                x + barWidth,
                chartHeight
            )
            
            // Change color if goal is met
            if (glasses >= dailyGoal) {
                barPaint.color = context.getColor(R.color.colorSuccess)
            } else {
                barPaint.color = context.getColor(R.color.colorAccent)
            }
            
            canvas.drawRoundRect(rect, 12f, 12f, barPaint)

            // Draw value on top of bar
            textPaint.textSize = 28f
            textPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(
                glasses.toString(),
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
