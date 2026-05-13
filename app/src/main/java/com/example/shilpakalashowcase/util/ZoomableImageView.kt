package com.example.shilpakalashowcase.util

import android.content.Context
import android.graphics.Matrix
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import androidx.appcompat.widget.AppCompatImageView
import kotlin.math.max
import kotlin.math.min

class ZoomableImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : AppCompatImageView(context, attrs) {

    private val transform = Matrix()
    private val lastTouch = android.graphics.PointF()
    private var minScale = 1f
    private var maxScale = 4f
    private var currentScale = 1f

    private val scaleDetector = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            val desired = (currentScale * detector.scaleFactor).coerceIn(minScale, maxScale)
            val factor = desired / currentScale
            transform.postScale(factor, factor, detector.focusX, detector.focusY)
            currentScale = desired
            keepImageInBounds()
            imageMatrix = transform
            return true
        }
    })

    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDoubleTap(e: MotionEvent): Boolean {
            val target = if (currentScale > minScale * 1.15f) minScale else min(maxScale, minScale * 2.6f)
            zoomTo(target, e.x, e.y)
            return true
        }

        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            performClick()
            return true
        }
    })

    init {
        scaleType = ScaleType.MATRIX
    }

    override fun setImageDrawable(drawable: Drawable?) {
        super.setImageDrawable(drawable)
        post { resetImageMatrix() }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        resetImageMatrix()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        gestureDetector.onTouchEvent(event)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                lastTouch.set(event.x, event.y)
            }
            MotionEvent.ACTION_MOVE -> {
                if (!scaleDetector.isInProgress) {
                    val dx = event.x - lastTouch.x
                    val dy = event.y - lastTouch.y
                    transform.postTranslate(dx, dy)
                    keepImageInBounds()
                    imageMatrix = transform
                    lastTouch.set(event.x, event.y)
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
            }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun zoomTo(targetScale: Float, focusX: Float, focusY: Float) {
        val factor = targetScale / currentScale
        transform.postScale(factor, factor, focusX, focusY)
        currentScale = targetScale
        keepImageInBounds()
        imageMatrix = transform
    }

    private fun resetImageMatrix() {
        val d = drawable ?: return
        if (width == 0 || height == 0 || d.intrinsicWidth <= 0 || d.intrinsicHeight <= 0) return

        val scale = max(
            width.toFloat() / d.intrinsicWidth.toFloat(),
            height.toFloat() / d.intrinsicHeight.toFloat()
        )
        val dx = (width - d.intrinsicWidth * scale) * 0.5f
        val dy = (height - d.intrinsicHeight * scale) * 0.5f

        transform.reset()
        transform.setScale(scale, scale)
        transform.postTranslate(dx, dy)
        minScale = scale
        maxScale = scale * 4f
        currentScale = scale
        imageMatrix = transform
    }

    private fun keepImageInBounds() {
        val rect = currentImageRect() ?: return
        var dx = 0f
        var dy = 0f

        dx = when {
            rect.width() <= width -> width * 0.5f - rect.centerX()
            rect.left > 0f -> -rect.left
            rect.right < width -> width - rect.right
            else -> dx
        }

        dy = when {
            rect.height() <= height -> height * 0.5f - rect.centerY()
            rect.top > 0f -> -rect.top
            rect.bottom < height -> height - rect.bottom
            else -> dy
        }

        transform.postTranslate(dx, dy)
    }

    private fun currentImageRect(): RectF? {
        val d = drawable ?: return null
        val rect = RectF(0f, 0f, d.intrinsicWidth.toFloat(), d.intrinsicHeight.toFloat())
        transform.mapRect(rect)
        return rect
    }
}
