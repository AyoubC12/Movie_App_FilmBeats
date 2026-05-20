package com.example.movie_app_filmbeat_charif

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import kotlin.math.cos
import kotlin.math.sin

class RatingStarsView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var rating: Float = 0f
    private var maxRating: Int = 5
    private var starColor: Int = Color.parseColor("#FFD700") // Gold
    private var emptyStarColor: Int = Color.GRAY
    private var isInteractive: Boolean = true

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var onRatingChangeListener: ((Float) -> Unit)? = null

    fun setRating(value: Float) {
        rating = value.coerceIn(0f, maxRating.toFloat())
        invalidate()
    }

    fun getRating(): Float = rating

    fun setOnRatingChangeListener(listener: (Float) -> Unit) {
        onRatingChangeListener = listener
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val starSize = width / maxRating.toFloat()
        val radius = starSize * 0.45f

        for (i in 0 until maxRating) {
            val cx = starSize * i + starSize / 2f
            val cy = height / 2f
            
            // Draw empty star
            paint.color = emptyStarColor
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2f
            drawStar(canvas, cx, cy, radius)

            // Draw filled part
            val fill = (rating - i).coerceIn(0f, 1f)
            if (fill > 0) {
                canvas.save()
                canvas.clipRect(starSize * i, 0f, starSize * i + starSize * fill, height.toFloat())
                paint.color = starColor
                paint.style = Paint.Style.FILL
                drawStar(canvas, cx, cy, radius)
                canvas.restore()
            }
        }
    }

    private fun drawStar(canvas: Canvas, cx: Float, cy: Float, radius: Float) {
        val path = Path()
        val outerRadius = radius
        val innerRadius = radius * 0.5f
        var angle = -Math.PI / 2.0

        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outerRadius else innerRadius
            val x = (cx + r * cos(angle)).toFloat()
            val y = (cy + r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            angle += Math.PI / 5.0
        }
        path.close()
        canvas.drawPath(path, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isInteractive) return false
        
        when (event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                val starSize = width / maxRating.toFloat()
                var newRating = (event.x / starSize)
                // Snap to half stars
                newRating = Math.round(newRating * 2) / 2f
                setRating(newRating)
                return true
            }
            MotionEvent.ACTION_UP -> {
                animateClick()
                onRatingChangeListener?.invoke(rating)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun animateClick() {
        this.animate()
            .scaleX(1.1f)
            .scaleY(1.1f)
            .setDuration(100)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                this.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
            }
            .start()
    }
}
