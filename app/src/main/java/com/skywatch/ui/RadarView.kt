package com.skywatch.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.skywatch.R

import com.skywatch.model.PlaneUiModel
import android.graphics.Path

class RadarView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var planes: List<PlaneUiModel> = emptyList()

    private val ringPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.radar_ring)
        style = Paint.Style.STROKE
        strokeWidth = 2f
        isAntiAlias = true
    }

    private val crosshairPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.radar_crosshair)
        style = Paint.Style.STROKE
        strokeWidth = 1f
        isAntiAlias = true
    }

    private val centerPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.radar_center)
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val textPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.radar_text)
        textSize = 20f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    // Altitude paints
    private val planeLowPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.plane_low)
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val planeMediumPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.plane_medium)
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val planeHighPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.plane_high)
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val planeLabelPaint = Paint().apply {
        color = Color.WHITE
        textSize = 14f
        isAntiAlias = true
    }

    // Reuse Path object to avoid allocations in onDraw
    private val planePath = Path()

    fun setPlanes(newPlanes: List<PlaneUiModel>) {
        this.planes = newPlanes
        invalidate() // Request redraw
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val cx = width / 2f
        val cy = height / 2f
        val maxRadius = minOf(cx, cy) - 10f // leave a tiny padding

        // 1. Draw Background
        canvas.drawColor(ContextCompat.getColor(context, R.color.radar_background))

        // 2. Draw Crosshairs
        canvas.drawLine(cx - maxRadius, cy, cx + maxRadius, cy, crosshairPaint)
        canvas.drawLine(cx, cy - maxRadius, cx, cy + maxRadius, crosshairPaint)

        // 3. Draw Concentric Rings (5km, 10km, 15km, 20km)
        val ranges = listOf("5km", "10km", "15km", "20km")
        for (i in 1..4) {
            val r = maxRadius * (i / 4f)
            canvas.drawCircle(cx, cy, r, ringPaint)

            // Draw range label slightly offset from the vertical crosshair line
            canvas.drawText(ranges[i - 1], cx + 25f, cy - r + 6f, textPaint)
        }

        // 4. Draw Planes
        for (plane in planes) {
            // Calculate pixel positions from offsets
            val px = cx + plane.xOffset * maxRadius
            val py = cy + plane.yOffset * maxRadius

            // Don't draw if outside the max radar radius
            val distance = Math.hypot((px - cx).toDouble(), (py - cy).toDouble())
            if (distance > maxRadius) continue

            // Select paint color based on altitude (in km)
            val paint = when {
                plane.altitudeKm < 5f -> planeLowPaint
                plane.altitudeKm < 10f -> planeMediumPaint
                else -> planeHighPaint
            }

            canvas.save()
            // Rotate the canvas around the plane coordinates to draw rotated icon
            canvas.rotate(plane.headingDeg, px, py)

            // Draw a simple plane vector shape (triangle arrow)
            planePath.reset()
            planePath.moveTo(px, py - 12f)       // Nose
            planePath.lineTo(px + 8f, py + 10f)   // Right wing tip
            planePath.lineTo(px, py + 6f)        // Tail indent
            planePath.lineTo(px - 8f, py + 10f)   // Left wing tip
            planePath.close()

            canvas.drawPath(planePath, paint)
            canvas.restore()

            // Draw flight callsign label next to it
            canvas.drawText(plane.callsign, px + 12f, py + 4f, planeLabelPaint)
        }

        // 5. Draw Center Dot (User Location)
        canvas.drawCircle(cx, cy, 8f, centerPaint)
    }
}
