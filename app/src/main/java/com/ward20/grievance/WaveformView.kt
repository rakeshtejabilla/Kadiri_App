package com.ward20.grievance

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.media.MediaRecorder
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.View
import kotlin.math.abs
import kotlin.random.Random

class WaveformView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val BAR_COUNT = 20
    private val BAR_WIDTH = 8f
    private val BAR_GAP   = 5f
    private val MIN_H     = 8f

    private val bars = FloatArray(BAR_COUNT) { MIN_H }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#b5541c")  // clay colour
    }

    private var recorder: MediaRecorder? = null
    private val handler = Handler(Looper.getMainLooper())
    private var animating = false

    private val updateRunnable = object : Runnable {
        override fun run() {
            if (!animating) return
            updateBars()
            invalidate()
            handler.postDelayed(this, 80)
        }
    }

    fun startAnimating(rec: MediaRecorder) {
        recorder = rec
        animating = true
        handler.post(updateRunnable)
    }

    fun stopAnimating() {
        animating = false
        recorder = null
        handler.removeCallbacks(updateRunnable)
        bars.fill(MIN_H)
        invalidate()
    }

    private fun updateBars() {
        val amplitude = try {
            recorder?.maxAmplitude?.toFloat() ?: 0f
        } catch (e: Exception) { 0f }

        val normalised = (amplitude / 32767f).coerceIn(0f, 1f)
        val maxH = (height * 0.85f).coerceAtLeast(MIN_H)

        // Shift bars left and add new bar on right
        for (i in 0 until BAR_COUNT - 1) {
            bars[i] = bars[i + 1]
        }
        // New bar height based on amplitude + small noise
        val noise = Random.nextFloat() * 0.1f - 0.05f
        bars[BAR_COUNT - 1] = (MIN_H + (normalised + noise).coerceIn(0f, 1f) * (maxH - MIN_H))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val totalWidth = BAR_COUNT * (BAR_WIDTH + BAR_GAP) - BAR_GAP
        val startX = (width - totalWidth) / 2f
        val centerY = height / 2f

        for (i in 0 until BAR_COUNT) {
            val x = startX + i * (BAR_WIDTH + BAR_GAP)
            val h = bars[i]
            val rect = RectF(x, centerY - h / 2f, x + BAR_WIDTH, centerY + h / 2f)
            paint.alpha = if (animating) 255 else 100
            canvas.drawRoundRect(rect, 4f, 4f, paint)
        }
    }
}
