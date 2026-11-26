package com.vladimir.tv

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.Handler
import android.os.Looper
import android.view.View
import kotlin.math.abs
import kotlin.math.sin

/** Animated full-screen light show behind the currently playing audio stream. */
internal class MusicVisualizerView(context: Context, private val stationTitle: String) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val handler = Handler(Looper.getMainLooper())
    private var frame = 0
    private val update = object : Runnable {
        override fun run() {
            frame++
            invalidate()
            if (isAttachedToWindow) handler.postDelayed(this, 45L)
        }
    }

    init { setBackgroundColor(Color.BLACK); isFocusable = false }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        handler.post(update)
    }

    override fun onDetachedFromWindow() {
        handler.removeCallbacks(update)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val t = frame / 18f
        paint.shader = LinearGradient(0f, 0f, w, h,
            intArrayOf(Color.rgb(9, 15, 50), Color.rgb(46, 14, 86), Color.rgb(8, 42, 74)),
            null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        val glowCenters = arrayOf(w * (.22f + .07f * sin(t * .47f)) to h * .35f,
            w * (.76f + .06f * sin(t * .39f + 2)) to h * .48f,
            w * .5f to h * (.78f + .04f * sin(t * .55f)))
        val glowColors = intArrayOf(0x5546DBFF, 0x5534FFBE, 0x66FC42C8)
        glowCenters.forEachIndexed { i, (x, y) ->
            paint.shader = RadialGradient(x, y, w * .44f,
                intArrayOf(glowColors[i], glowColors[i] and 0x00FFFFFF, Color.TRANSPARENT),
                floatArrayOf(0f, .25f, 1f), Shader.TileMode.CLAMP)
            canvas.drawCircle(x, y, w * .44f, paint)
        }
        paint.shader = null

        // A layered wave of colored light and moving equalizer bars accompanies the stream.
        for (wave in 0..2) {
            val path = Path()
            val baseY = h * (.58f + wave * .085f)
            path.moveTo(0f, baseY)
            val step = (w / 32f).coerceAtLeast(1f)
            var x = 0f
            while (x <= w) {
                val y = baseY + sin(x / w * Math.PI * 3.2 + t * (1.1 + wave * .22) + wave) * h * (.045f + wave * .012f)
                path.lineTo(x, y.toFloat())
                x += step
            }
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = h * (.0024f + wave * .001f)
            paint.color = intArrayOf(0xBB49E9FF.toInt(), 0xBBFF4AD8.toInt(), 0xBB52FFC9.toInt())[wave]
            canvas.drawPath(path, paint)
        }
        paint.style = Paint.Style.FILL
        val count = 48
        val gap = w * .006f
        val barWidth = (w - gap * (count + 1)) / count
        for (i in 0 until count) {
            val wave = abs(sin(i * .48f + t * (1.2f + (i % 4) * .08f)))
            val wave2 = abs(sin(i * .19f - t * .74f))
            val barHeight = h * (.07f + .22f * wave * wave2)
            val left = gap + i * (barWidth + gap)
            paint.shader = LinearGradient(0f, h - barHeight, 0f, h,
                intArrayOf(Color.HSVToColor(floatArrayOf((i * 8f + frame * 1.5f) % 360f, .86f, 1f)),
                    0xCC26D7FF.toInt()), null, Shader.TileMode.CLAMP)
            canvas.drawRoundRect(left, h - barHeight, left + barWidth, h - h * .025f,
                barWidth / 2f, barWidth / 2f, paint)
        }
        paint.shader = null

        paint.color = 0xDFFFFFFF.toInt()
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = h * .056f
        paint.typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
        canvas.drawText("♫", w / 2f, h * .35f, paint)
        paint.textSize = h * .032f
        canvas.drawText(stationTitle.take(48), w / 2f, h * .43f, paint)
        paint.textSize = h * .018f
        paint.color = 0xBFFFFFFF.toInt()
        canvas.drawText("РАДИО  ·  МУЗЫКА", w / 2f, h * .47f, paint)
    }
}
