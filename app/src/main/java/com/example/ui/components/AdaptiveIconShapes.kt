package com.example.ui.components

import android.graphics.Path as AndroidPath
import android.graphics.RectF
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import com.example.data.model.IconShape
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Shared geometric mask engine for Adaptive Icon Shape presets.
 * Produces matching silhouettes for both Jetpack Compose previews and Android Canvas bitmaps
 * (used by pinned home-screen shortcuts and ZIP bundle preview thumbnails).
 */
fun IconShape.toComposeShape(): Shape = when (this) {
    IconShape.CIRCLE -> CircleShape
    IconShape.ROUNDED -> RoundedCornerShape(percent = 22)
    IconShape.SQUARE -> RoundedCornerShape(percent = 10)
    IconShape.SQUIRCLE -> GenericShape { size, _ ->
        buildComposeSquirclePath(this, size.width, size.height)
    }
    IconShape.TEARDROP -> GenericShape { size, _ ->
        buildComposeTeardropPath(this, size.width, size.height)
    }
    IconShape.CYLINDER -> GenericShape { size, _ ->
        buildComposeCylinderPath(this, size.width, size.height)
    }
    IconShape.LEAF -> GenericShape { size, _ ->
        buildComposeLeafPath(this, size.width, size.height)
    }
    IconShape.PEBBLE -> GenericShape { size, _ ->
        buildComposePebblePath(this, size.width, size.height)
    }
    IconShape.HEXAGON -> GenericShape { size, _ ->
        buildComposeHexagonPath(this, size.width, size.height)
    }
}

private fun buildComposeSquirclePath(path: Path, w: Float, h: Float) {
    // Smooth superellipse approximation via 4 cubic Beziers (k = 0.90 curvature tension)
    val cx = w / 2f
    val cy = h / 2f
    val k = 0.08f
    path.moveTo(cx, 0f)
    path.cubicTo(w * (1f - k), 0f, w, h * k, w, cy)
    path.cubicTo(w, h * (1f - k), w * (1f - k), h, cx, h)
    path.cubicTo(w * k, h, 0f, h * (1f - k), 0f, cy)
    path.cubicTo(0f, h * k, w * k, 0f, cx, 0f)
    path.close()
}

private fun buildComposeTeardropPath(path: Path, w: Float, h: Float) {
    // Circular on 3 quadrants with a softly pointed teardrop tail at bottom-right
    val cx = w / 2f
    val cy = h / 2f
    val c = 0.55228f * (w / 2f)
    val tipR = w * 0.11f

    path.moveTo(cx, 0f)
    // Top-right circular arc -> right center
    path.cubicTo(cx + c, 0f, w, cy - c, w, cy)
    // Right center -> bottom-right teardrop tip
    path.lineTo(w, h - tipR)
    path.quadraticTo(w, h, w - tipR, h)
    // Bottom-right -> bottom center
    path.lineTo(cx, h)
    // Bottom-left circular arc -> left center
    path.cubicTo(cx - c, h, 0f, cy + c, 0f, cy)
    // Top-left circular arc -> top center
    path.cubicTo(0f, cy - c, cx - c, 0f, cx, 0f)
    path.close()
}

private fun buildComposeCylinderPath(path: Path, w: Float, h: Float) {
    // Sleek vertical cylinder / stadium capsule inset slightly on left & right
    val insetX = w * 0.09f
    val left = insetX
    val right = w - insetX
    val capR = (right - left) * 0.50f
    val topArcEnd = capR.coerceAtMost(h * 0.45f)
    val bottomArcStart = (h - capR).coerceAtLeast(h * 0.55f)
    val cx = w / 2f

    path.moveTo(left, topArcEnd)
    path.cubicTo(left, 0f, right, 0f, right, topArcEnd)
    path.lineTo(right, bottomArcStart)
    path.cubicTo(right, h, left, h, left, bottomArcStart)
    path.close()
    // Ensure center symmetry reference kept clean
    if (cx < 0f) path.reset()
}

private fun buildComposeLeafPath(path: Path, w: Float, h: Float) {
    // Classic adaptive Leaf: crisp subtle points on top-left and bottom-right, sweeping arcs on opposite corners
    val sharp = w * 0.10f
    path.moveTo(sharp, 0f)
    // Top edge sweeping smoothly into right edge
    path.lineTo(w * 0.50f, 0f)
    path.cubicTo(w * 0.84f, 0f, w, h * 0.16f, w, h * 0.50f)
    // Down to bottom-right crisp corner
    path.lineTo(w, h - sharp)
    path.quadraticTo(w, h, w - sharp, h)
    // Bottom edge sweeping smoothly into left edge
    path.lineTo(w * 0.50f, h)
    path.cubicTo(w * 0.16f, h, 0f, h * 0.84f, 0f, h * 0.50f)
    // Up to top-left crisp corner
    path.lineTo(0f, sharp)
    path.quadraticTo(0f, 0f, sharp, 0f)
    path.close()
}

private fun buildComposePebblePath(path: Path, w: Float, h: Float) {
    // Organic smooth river-pebble silhouette with subtle asymmetry
    path.moveTo(w * 0.52f, h * 0.03f)
    path.cubicTo(w * 0.86f, h * 0.02f, w * 0.99f, h * 0.24f, w * 0.97f, h * 0.54f)
    path.cubicTo(w * 0.95f, h * 0.84f, w * 0.76f, h * 0.98f, w * 0.46f, h * 0.97f)
    path.cubicTo(w * 0.16f, h * 0.96f, w * 0.02f, h * 0.78f, w * 0.03f, h * 0.47f)
    path.cubicTo(w * 0.04f, h * 0.17f, w * 0.22f, h * 0.04f, w * 0.52f, h * 0.03f)
    path.close()
}

private fun buildComposeHexagonPath(path: Path, w: Float, h: Float) {
    // Softly rounded flat-top / pointy-top regular hexagon
    val cx = w / 2f
    val cy = h / 2f
    val r = minOf(w, h) * 0.48f
    val pts = Array(6) { i ->
        val angle = (-90.0 + i * 60.0) * PI / 180.0
        Pair(cx + (r * cos(angle)).toFloat(), cy + (r * sin(angle)).toFloat())
    }
    val blend = 0.20f
    for (i in 0 until 6) {
        val prev = pts[(i + 5) % 6]
        val curr = pts[i]
        val next = pts[(i + 1) % 6]
        val startX = curr.first + (prev.first - curr.first) * blend
        val startY = curr.second + (prev.second - curr.second) * blend
        val endX = curr.first + (next.first - curr.first) * blend
        val endY = curr.second + (next.second - curr.second) * blend
        if (i == 0) {
            path.moveTo(startX, startY)
        } else {
            path.lineTo(startX, startY)
        }
        path.quadraticTo(curr.first, curr.second, endX, endY)
    }
    path.close()
}

/**
 * Builds an Android Canvas [AndroidPath] inside [bounds] matching [IconShape.toComposeShape].
 */
fun buildAndroidIconPath(shape: IconShape, bounds: RectF): AndroidPath {
    val path = AndroidPath()
    val l = bounds.left
    val t = bounds.top
    val w = bounds.width()
    val h = bounds.height()
    val r = bounds.right
    val b = bounds.bottom
    val cx = l + w / 2f
    val cy = t + h / 2f

    when (shape) {
        IconShape.CIRCLE -> {
            path.addOval(bounds, AndroidPath.Direction.CW)
        }
        IconShape.ROUNDED -> {
            val rad = minOf(w, h) * 0.22f
            path.addRoundRect(bounds, rad, rad, AndroidPath.Direction.CW)
        }
        IconShape.SQUARE -> {
            val rad = minOf(w, h) * 0.10f
            path.addRoundRect(bounds, rad, rad, AndroidPath.Direction.CW)
        }
        IconShape.SQUIRCLE -> {
            val k = 0.08f
            path.moveTo(cx, t)
            path.cubicTo(l + w * (1f - k), t, r, t + h * k, r, cy)
            path.cubicTo(r, t + h * (1f - k), l + w * (1f - k), b, cx, b)
            path.cubicTo(l + w * k, b, l, t + h * (1f - k), l, cy)
            path.cubicTo(l, t + h * k, l + w * k, t, cx, t)
            path.close()
        }
        IconShape.TEARDROP -> {
            val c = 0.55228f * (w / 2f)
            val tipR = w * 0.11f
            path.moveTo(cx, t)
            path.cubicTo(cx + c, t, r, cy - c, r, cy)
            path.lineTo(r, b - tipR)
            path.quadTo(r, b, r - tipR, b)
            path.lineTo(cx, b)
            path.cubicTo(cx - c, b, l, cy + c, l, cy)
            path.cubicTo(l, cy - c, cx - c, t, cx, t)
            path.close()
        }
        IconShape.CYLINDER -> {
            val insetX = w * 0.09f
            val cl = l + insetX
            val cr = r - insetX
            val capR = (cr - cl) * 0.50f
            val topEnd = t + capR.coerceAtMost(h * 0.45f)
            val botStart = b - capR.coerceAtMost(h * 0.45f)
            path.moveTo(cl, topEnd)
            path.cubicTo(cl, t, cr, t, cr, topEnd)
            path.lineTo(cr, botStart)
            path.cubicTo(cr, b, cl, b, cl, botStart)
            path.close()
        }
        IconShape.LEAF -> {
            val sharp = w * 0.10f
            path.moveTo(l + sharp, t)
            path.lineTo(cx, t)
            path.cubicTo(l + w * 0.84f, t, r, t + h * 0.16f, r, cy)
            path.lineTo(r, b - sharp)
            path.quadTo(r, b, r - sharp, b)
            path.lineTo(cx, b)
            path.cubicTo(l + w * 0.16f, b, l, t + h * 0.84f, l, cy)
            path.lineTo(l, t + sharp)
            path.quadTo(l, t, l + sharp, t)
            path.close()
        }
        IconShape.PEBBLE -> {
            path.moveTo(l + w * 0.52f, t + h * 0.03f)
            path.cubicTo(l + w * 0.86f, t + h * 0.02f, l + w * 0.99f, t + h * 0.24f, l + w * 0.97f, t + h * 0.54f)
            path.cubicTo(l + w * 0.95f, t + h * 0.84f, l + w * 0.76f, t + h * 0.98f, l + w * 0.46f, t + h * 0.97f)
            path.cubicTo(l + w * 0.16f, t + h * 0.96f, l + w * 0.02f, t + h * 0.78f, l + w * 0.03f, t + h * 0.47f)
            path.cubicTo(l + w * 0.04f, t + h * 0.17f, l + w * 0.22f, t + h * 0.04f, l + w * 0.52f, t + h * 0.03f)
            path.close()
        }
        IconShape.HEXAGON -> {
            val rad = minOf(w, h) * 0.48f
            val pts = Array(6) { i ->
                val angle = (-90.0 + i * 60.0) * PI / 180.0
                Pair(cx + (rad * cos(angle)).toFloat(), cy + (rad * sin(angle)).toFloat())
            }
            val blend = 0.20f
            for (i in 0 until 6) {
                val prev = pts[(i + 5) % 6]
                val curr = pts[i]
                val next = pts[(i + 1) % 6]
                val sx = curr.first + (prev.first - curr.first) * blend
                val sy = curr.second + (prev.second - curr.second) * blend
                val ex = curr.first + (next.first - curr.first) * blend
                val ey = curr.second + (next.second - curr.second) * blend
                if (i == 0) path.moveTo(sx, sy) else path.lineTo(sx, sy)
                path.quadTo(curr.first, curr.second, ex, ey)
            }
            path.close()
        }
    }
    return path
}
