package org.fossify.messages.views

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.ColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable

/**
 * Chat bubble (solid or vertical gradient) with an optional curled tail at the bottom corner.
 *
 * The tail area ([tailWidth]) is always reserved on the tail side, so bubbles of the same
 * group line up whether or not they draw the tail. Sent bubbles put the tail on the right,
 * received ones on the left (mirrored).
 */
class BubbleDrawable(
    private val topColor: Int,
    private val bottomColor: Int,
    private val isSent: Boolean,
    private val hasTail: Boolean,
    density: Float,
) : Drawable() {

    val tailWidth = 6f * density
    private val radius = 18f * density
    private val dp = density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bottomColor }
    private val path = Path()
    private val mirror = Matrix()

    override fun onBoundsChange(bounds: Rect) {
        super.onBoundsChange(bounds)
        paint.shader = if (topColor != bottomColor && bounds.height() > 0) {
            LinearGradient(
                0f, bounds.top.toFloat(), 0f, bounds.bottom.toFloat(),
                topColor, bottomColor, Shader.TileMode.CLAMP
            )
        } else {
            null
        }
        buildPath(bounds)
    }

    private fun buildPath(bounds: Rect) {
        path.reset()
        val w = bounds.width().toFloat()
        val h = bounds.height().toFloat()
        if (w <= 0f || h <= 0f) return

        // Built for a sent bubble (tail on the right); mirrored below for received ones.
        val right = w - tailWidth
        val r = minOf(radius, h / 2f, right / 2f)
        path.addRoundRect(RectF(0f, 0f, right, h), r, r, Path.Direction.CW)

        if (hasTail && h >= 2 * 10f * dp) {
            path.moveTo(right, h - 14f * dp)
            path.cubicTo(right, h - 5f * dp, right + 1f * dp, h - 1.5f * dp, w, h)
            path.cubicTo(right - 1f * dp, h + 0.2f * dp, right - 5f * dp, h - 0.6f * dp, right - 10f * dp, h - 2f * dp)
            path.lineTo(right - 10f * dp, h - 14f * dp)
            path.close()
        }

        if (!isSent) {
            mirror.reset()
            mirror.setScale(-1f, 1f, w / 2f, 0f)
            path.transform(mirror)
        }
        path.offset(bounds.left.toFloat(), bounds.top.toFloat())
    }

    override fun draw(canvas: Canvas) {
        canvas.drawPath(path, paint)
    }

    override fun setAlpha(alpha: Int) {
        paint.alpha = alpha
        invalidateSelf()
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        paint.colorFilter = colorFilter
        invalidateSelf()
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}
