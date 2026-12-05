Kotlin
package com.ehab.clocklockscreen

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.View
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class AnalogClockLockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 6f
    }

    private val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        strokeWidth = 3f
    }

    private val hourHandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        strokeWidth = 12f
        strokeCap = Paint.Cap.ROUND
    }

    private val minuteHandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        strokeWidth = 8f
        strokeCap = Paint.Cap.ROUND
    }

    private val secondHandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF5252")
        strokeWidth = 4f
        strokeCap = Paint.Cap.ROUND
    }

    private val centerDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF5252")
        style = Paint.Style.FILL
    }

    private val handler = Handler(Looper.getMainLooper())
    private val tickRunnable = object : Runnable {
        override fun run() {
            invalidate()
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        handler.removeCallbacks(tickRunnable)
        handler.post(tickRunnable)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        handler.removeCallbacks(tickRunnable)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val centerX = width / 2f
        val centerY = height / 2f
        val radius = min(centerX, centerY) * 0.85f

        canvas.drawCircle(centerX, centerY, radius, circlePaint)

        for (i in 0 until 60) {
            val angle = Math.toRadians((i * 6 - 90).toDouble())
            val isHourTick = i % 5 == 0
            val startRatio = if (isHourTick) 0.84f else 0.90f
            val stopRatio = 0.95f

            tickPaint.strokeWidth = if (isHourTick) 5f else 2.5f

            val startX = centerX + (radius * startRatio * cos(angle)).toFloat()
            val startY = centerY + (radius * startRatio * sin(angle)).toFloat()
            val stopX = centerX + (radius * stopRatio * cos(angle)).toFloat()
            val stopY = centerY + (radius * stopRatio * sin(angle)).toFloat()

            canvas.drawLine(startX, startY, stopX, stopY, tickPaint)
        }

        val now = Calendar.getInstance()
        val hours = now.get(Calendar.HOUR)
        val minutes = now.get(Calendar.MINUTE)
        val seconds = now.get(Calendar.SECOND)

        val secondAngle = Math.toRadians((seconds * 6 - 90).toDouble())
        val minuteAngle = Math.toRadians(((minutes + seconds / 60.0) * 6 - 90).toDouble())
        val hourAngle = Math.toRadians(((hours + minutes / 60.0) * 30 - 90).toDouble())

        drawHand(canvas, centerX, centerY, radius * 0.52f, hourAngle, hourHandPaint)
        drawHand(canvas, centerX, centerY, radius * 0.74f, minuteAngle, minuteHandPaint)
        drawHand(canvas, centerX, centerY, radius * 0.82f, secondAngle, secondHandPaint)

        canvas.drawCircle(centerX, centerY, 10f, centerDotPaint)
    }

    private fun drawHand(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        length: Float,
        angleRad: Double,
        paint: Paint
    ) {
        val endX = cx + (length * cos(angleRad)).toFloat()
        val endY = cy + (length * sin(angleRad)).toFloat()
        canvas.drawLine(cx, cy, endX, endY, paint)
    }
}
