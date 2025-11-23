package com.example.Wellnest.views

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View

class WeeklyProgressChart @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4A90E2")
        strokeWidth = 6f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f, 0f, 0f, 300f,
            Color.parseColor("#4A4A90E2"),
            Color.parseColor("#0A4A90E2"),
            Shader.TileMode.CLAMP
        )
        style = Paint.Style.FILL
    }

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4A90E2")
        style = Paint.Style.FILL
    }

    private val dotStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1A1F2E")
        strokeWidth = 4f
        style = Paint.Style.STROKE
    }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2A3142")
        strokeWidth = 1f
        style = Paint.Style.STROKE
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#8B92A8")
        textSize = 28f
        textAlign = Paint.Align.CENTER
    }

    private var dataPoints = listOf(0, 0, 0, 0, 0, 0, 0)
    // Monday to Sunday ordering
    private val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")

    fun setData(points: List<Int>) {
        dataPoints = points
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val padding = 60f
        val chartWidth = width - padding * 2
        val chartHeight = height - padding * 2
        val maxValue = 100f

        // Draw grid lines
        for (i in 0..4) {
            val y = padding + (chartHeight / 4) * i
            canvas.drawLine(padding, y, width - padding, y, gridPaint)
        }

        if (dataPoints.isEmpty()) return

        val path = Path()
        val fillPath = Path()
        val points = mutableListOf<PointF>()

        // Calculate points
        dataPoints.forEachIndexed { index, value ->
            val x = padding + (chartWidth / (dataPoints.size - 1)) * index
            val y = padding + chartHeight - (value / maxValue) * chartHeight
            points.add(PointF(x, y))
        }

        // Draw fill area
        fillPath.moveTo(points[0].x, height - padding)
        points.forEach { point ->
            fillPath.lineTo(point.x, point.y)
        }
        fillPath.lineTo(points.last().x, height - padding)
        fillPath.close()
        canvas.drawPath(fillPath, fillPaint)

        // Draw line
        path.moveTo(points[0].x, points[0].y)
        for (i in 1 until points.size) {
            val prevPoint = points[i - 1]
            val currentPoint = points[i]
            
            // Smooth curve using quadratic bezier
            val controlX = (prevPoint.x + currentPoint.x) / 2
            val controlY = (prevPoint.y + currentPoint.y) / 2
            path.quadTo(prevPoint.x, prevPoint.y, controlX, controlY)
            path.lineTo(currentPoint.x, currentPoint.y)
        }
        canvas.drawPath(path, linePaint)

        // Draw dots and labels
        points.forEachIndexed { index, point ->
            // Dot with stroke
            canvas.drawCircle(point.x, point.y, 8f, dotStrokePaint)
            canvas.drawCircle(point.x, point.y, 6f, dotPaint)
            
            // Day label
            canvas.drawText(
                dayLabels.getOrNull(index) ?: "",
                point.x,
                height - padding + 40f,
                textPaint
            )
        }
    }
}
