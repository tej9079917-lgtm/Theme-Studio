package com.example.platform

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import com.example.data.model.ProceduralEngine
import com.example.ui.theme.parseHexColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class ProceduralSpec(
    val engine: ProceduralEngine = ProceduralEngine.AURORA_MESH,
    val color1Hex: String = "#3B82F6",
    val color2Hex: String = "#7C5CFF",
    val color3Hex: String = "#06D6A0",
    val density: Float = 0.6f,
    val angleDeg: Float = 35f,
    val glow: Float = 0.75f
) {
    fun encodeAssetKey(): String {
        val d = (density * 100).toInt().coerceIn(20, 100)
        val a = angleDeg.toInt().coerceIn(0, 360)
        val g = (glow * 100).toInt().coerceIn(20, 100)
        return "gen:${engine.name}:$color1Hex:$color2Hex:$color3Hex:$d:$a:$g"
    }
}

object ProceduralArtEngine {

    fun parseSpec(assetKey: String, primaryHex: String, secondaryHex: String): ProceduralSpec {
        if (assetKey.startsWith("gen:")) {
            val parts = assetKey.split(":")
            if (parts.size >= 8) {
                val engine = runCatching { ProceduralEngine.valueOf(parts[1]) }
                    .getOrDefault(ProceduralEngine.AURORA_MESH)
                return ProceduralSpec(
                    engine = engine,
                    color1Hex = parts[2],
                    color2Hex = parts[3],
                    color3Hex = parts[4],
                    density = (parts[5].toIntOrNull() ?: 60) / 100f,
                    angleDeg = (parts[6].toIntOrNull() ?: 35).toFloat(),
                    glow = (parts[7].toIntOrNull() ?: 75) / 100f
                )
            }
        }
        return when (assetKey) {
            "proc:vapor_grid" -> ProceduralSpec(ProceduralEngine.VAPORWAVE_GRID, "#FF2E93", "#8B5CF6", "#00E5FF", 0.72f, 20f, 0.90f)
            "proc:vapor_arcade" -> ProceduralSpec(ProceduralEngine.VAPORWAVE_GRID, "#FF5E7E", "#FFBD39", "#7C3AED", 0.80f, 45f, 0.88f)
            "proc:vapor_miami" -> ProceduralSpec(ProceduralEngine.VAPORWAVE_GRID, "#00F5D4", "#FF3CA6", "#2B1055", 0.65f, 15f, 0.85f)
            "proc:luxury_gold" -> ProceduralSpec(ProceduralEngine.LUXURY_FACETS, "#D4AF37", "#F5D77F", "#1A140A", 0.65f, 32f, 0.82f)
            "proc:luxury_marble" -> ProceduralSpec(ProceduralEngine.LUXURY_FACETS, "#E5C17B", "#F6EFE2", "#8C6D3F", 0.55f, 55f, 0.70f)
            "proc:luxury_emerald" -> ProceduralSpec(ProceduralEngine.LUXURY_FACETS, "#10B981", "#D4AF37", "#061F18", 0.70f, 28f, 0.84f)
            "proc:luxury_rose" -> ProceduralSpec(ProceduralEngine.LUXURY_FACETS, "#E6A4B4", "#F3D0D7", "#23151B", 0.60f, 40f, 0.78f)
            "proc:pastel_matcha" -> ProceduralSpec(ProceduralEngine.PASTEL_BOKEH, "#A7D7C5", "#F9E2AE", "#F7C8E0", 0.70f, 25f, 0.85f)
            "proc:pastel_peach" -> ProceduralSpec(ProceduralEngine.PASTEL_BOKEH, "#FFB5A7", "#FCD5CE", "#FFE5B4", 0.75f, 40f, 0.86f)
            "proc:pastel_lavender" -> ProceduralSpec(ProceduralEngine.PASTEL_BOKEH, "#C8B6FF", "#E7C6FF", "#BBD0FF", 0.72f, 60f, 0.88f)
            "proc:pastel_sky" -> ProceduralSpec(ProceduralEngine.PASTEL_BOKEH, "#A2D2FF", "#FFC8DD", "#CDB4DB", 0.68f, 18f, 0.85f)
            "proc:zen_contour", "proc:minimal_dune" -> ProceduralSpec(ProceduralEngine.TOPO_WAVES, primaryHex, secondaryHex, "#E07A5F", 0.62f, 30f, 0.72f)
            "proc:crimson_grid" -> ProceduralSpec(ProceduralEngine.VAPORWAVE_GRID, primaryHex, secondaryHex, "#FF9F1C", 0.75f, 12f, 0.88f)
            "proc:kinetic_spheres" -> ProceduralSpec(ProceduralEngine.AMOLED_PRISM, primaryHex, secondaryHex, "#F43F5E", 0.70f, 45f, 0.90f)
            else -> ProceduralSpec(ProceduralEngine.AURORA_MESH, primaryHex, secondaryHex, "#06D6A0", 0.65f, 35f, 0.80f)
        }
    }

    fun DrawScope.drawProceduralArt(spec: ProceduralSpec) {
        val c1 = parseHexColor(spec.color1Hex)
        val c2 = parseHexColor(spec.color2Hex)
        val c3 = parseHexColor(spec.color3Hex)
        val w = size.width
        val h = size.height
        val rad = spec.angleDeg * (PI / 180.0)
        val dx = (cos(rad) * w * 0.4f).toFloat()
        val dy = (sin(rad) * h * 0.4f).toFloat()

        when (spec.engine) {
            ProceduralEngine.AURORA_MESH -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF070B16), c1.copy(alpha = 0.72f), c2.copy(alpha = 0.78f), Color(0xFF060912)),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(c1.copy(alpha = 0.85f * spec.glow), Color.Transparent),
                        center = Offset((w * 0.25f + dx * 0.25f).coerceIn(0f, w), h * 0.28f),
                        radius = size.minDimension * (0.55f + spec.density * 0.35f)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(c2.copy(alpha = 0.80f * spec.glow), Color.Transparent),
                        center = Offset((w * 0.78f - dx * 0.2f).coerceIn(0f, w), h * 0.62f),
                        radius = size.minDimension * (0.52f + spec.density * 0.32f)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(c3.copy(alpha = 0.70f * spec.glow), Color.Transparent),
                        center = Offset(w * 0.46f, (h * 0.84f - dy * 0.2f).coerceIn(0f, h)),
                        radius = size.minDimension * 0.55f
                    )
                )
            }

            ProceduralEngine.VAPORWAVE_GRID -> {
                val horizonY = h * 0.56f
                // Retro twilight sky
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF100728), c2.copy(alpha = 0.85f), c1.copy(alpha = 0.90f), Color(0xFF120624)),
                        startY = 0f,
                        endY = horizonY
                    ),
                    size = androidx.compose.ui.geometry.Size(w, horizonY)
                )
                // Ground void
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF180833), Color(0xFF070312)),
                        startY = horizonY,
                        endY = h
                    ),
                    topLeft = Offset(0f, horizonY),
                    size = androidx.compose.ui.geometry.Size(w, h - horizonY)
                )
                // Striped Retro Sun
                val sunRadius = size.minDimension * (0.24f + spec.density * 0.08f)
                val sunCenter = Offset(w * 0.5f, horizonY - sunRadius * 0.38f)
                drawCircle(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFE066), c1, c2),
                        startY = sunCenter.y - sunRadius,
                        endY = sunCenter.y + sunRadius
                    ),
                    radius = sunRadius,
                    center = sunCenter
                )
                // Horizontal retro scanline cutouts across bottom half of sun
                for (i in 0..4) {
                    val sy = sunCenter.y + sunRadius * (0.08f + i * 0.17f)
                    drawLine(
                        color = Color(0xFF15072C),
                        start = Offset(sunCenter.x - sunRadius, sy),
                        end = Offset(sunCenter.x + sunRadius, sy),
                        strokeWidth = (2.5f + i * 1.4f)
                    )
                }
                // Perspective neon grid
                val gridLines = (7 + (spec.density * 8).toInt()).coerceIn(6, 15)
                val gridColor = c3.copy(alpha = 0.78f * spec.glow)
                for (i in 0..gridLines) {
                    val t = i.toFloat() / gridLines
                    val y = horizonY + (t * t) * (h - horizonY)
                    drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.6f)
                }
                val rays = (6 + (spec.density * 6).toInt()).coerceIn(6, 14)
                for (i in -rays..rays) {
                    val bottomX = w * 0.5f + i * (w * 0.18f)
                    drawLine(gridColor.copy(alpha = 0.62f), Offset(w * 0.5f, horizonY), Offset(bottomX, h), strokeWidth = 1.4f)
                }
            }

            ProceduralEngine.LUXURY_FACETS -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF0A0806), c3, Color(0xFF14100B)),
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                )
                val facetCount = (4 + (spec.density * 5).toInt()).coerceIn(4, 9)
                for (i in 0 until facetCount) {
                    val offsetFrac = i.toFloat() / facetCount
                    val path = Path().apply {
                        moveTo(w * (-0.2f + offsetFrac * 1.1f), 0f)
                        lineTo(w * (0.35f + offsetFrac * 1.0f), 0f)
                        lineTo(w * (0.05f + offsetFrac * 0.9f), h)
                        lineTo(w * (-0.45f + offsetFrac * 0.95f), h)
                        close()
                    }
                    val stripeColor = if (i % 2 == 0) c1 else c2
                    drawPath(
                        path = path,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                stripeColor.copy(alpha = 0.08f),
                                stripeColor.copy(alpha = 0.28f * spec.glow),
                                Color.Transparent
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(w, h)
                        )
                    )
                    drawLine(
                        color = c2.copy(alpha = 0.42f * spec.glow),
                        start = Offset(w * (0.35f + offsetFrac * 1.0f), 0f),
                        end = Offset(w * (0.05f + offsetFrac * 0.9f), h),
                        strokeWidth = 1.2f
                    )
                }
                // Warm golden glow center
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(c1.copy(alpha = 0.42f * spec.glow), Color.Transparent),
                        center = Offset(w * 0.52f, h * 0.36f),
                        radius = size.minDimension * 0.65f
                    )
                )
            }

            ProceduralEngine.PASTEL_BOKEH -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(c1.copy(alpha = 0.85f), c2.copy(alpha = 0.90f), c3.copy(alpha = 0.85f)),
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                )
                val orbs = listOf(
                    Triple(0.22f, 0.24f, 0.36f),
                    Triple(0.78f, 0.30f, 0.30f),
                    Triple(0.35f, 0.66f, 0.40f),
                    Triple(0.75f, 0.78f, 0.34f),
                    Triple(0.50f, 0.46f, 0.24f)
                )
                orbs.forEachIndexed { idx, (fx, fy, fr) ->
                    val col = when (idx % 3) {
                        0 -> Color.White
                        1 -> c1
                        else -> c3
                    }
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(col.copy(alpha = 0.62f * spec.glow), Color.Transparent),
                            center = Offset(w * fx, h * fy),
                            radius = size.minDimension * fr * (0.8f + spec.density * 0.4f)
                        )
                    )
                }
                // Delicate sparkle diamonds
                val sparkles = listOf(0.18f to 0.18f, 0.82f to 0.22f, 0.68f to 0.55f, 0.24f to 0.76f)
                sparkles.forEach { (sx, sy) ->
                    val cx = w * sx
                    val cy = h * sy
                    val r = 10f
                    drawLine(Color.White.copy(alpha = 0.85f), Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = 2f)
                    drawLine(Color.White.copy(alpha = 0.85f), Offset(cx, cy - r), Offset(cx, cy + r), strokeWidth = 2f)
                }
            }

            ProceduralEngine.TOPO_WAVES -> {
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF0A0F1A), c2.copy(alpha = 0.35f), Color(0xFF080C15)))
                )
                val rings = (6 + (spec.density * 8).toInt()).coerceIn(6, 14)
                for (i in 0 until rings) {
                    val baseY = h * (0.14f + i * (0.78f / rings))
                    val path = Path().apply {
                        moveTo(0f, baseY)
                        val steps = 24
                        for (s in 1..steps) {
                            val x = w * (s.toFloat() / steps)
                            val wave = sin((s.toFloat() / steps) * 2f * PI + i * 0.65 + rad).toFloat() * (22f + i * 2.5f)
                            lineTo(x, baseY + wave)
                        }
                    }
                    val strokeColor = if (i % 2 == 0) c1 else c3
                    drawPath(
                        path = path,
                        color = strokeColor.copy(alpha = (0.28f + (i.toFloat() / rings) * 0.52f) * spec.glow),
                        style = Stroke(width = 2.4f)
                    )
                }
            }

            ProceduralEngine.AMOLED_PRISM -> {
                drawRect(Color.Black)
                val cx = w * 0.5f
                val cy = h * 0.48f
                val beams = listOf(
                    Triple(c1, -0.35f, -0.6f),
                    Triple(c2, 0.55f, -0.5f),
                    Triple(c3, 0.45f, 0.65f),
                    Triple(c1, -0.5f, 0.55f)
                )
                beams.forEach { (col, bx, by) ->
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(col.copy(alpha = 0.88f * spec.glow), Color.Transparent),
                            start = Offset(cx, cy),
                            end = Offset(cx + w * bx, cy + h * by)
                        ),
                        start = Offset(cx, cy),
                        end = Offset(cx + w * bx, cy + h * by),
                        strokeWidth = size.minDimension * (0.09f + spec.density * 0.06f)
                    )
                }
                val diamondR = size.minDimension * 0.22f
                val diamond = Path().apply {
                    moveTo(cx, cy - diamondR)
                    lineTo(cx + diamondR * 0.72f, cy)
                    lineTo(cx, cy + diamondR)
                    lineTo(cx - diamondR * 0.72f, cy)
                    close()
                }
                drawPath(
                    path = diamond,
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.28f), c1.copy(alpha = 0.35f), c2.copy(alpha = 0.25f))
                    )
                )
                drawPath(path = diamond, color = Color.White.copy(alpha = 0.72f), style = Stroke(width = 2.5f))
            }
        }
    }

    fun renderHighResBitmap(spec: ProceduralSpec, width: Int = 1080, height: Int = 2340): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bitmap)
        val w = width.toFloat()
        val h = height.toFloat()
        val c1 = parseHexColor(spec.color1Hex).toArgb()
        val c2 = parseHexColor(spec.color2Hex).toArgb()
        val c3 = parseHexColor(spec.color3Hex).toArgb()
        val minDim = minOf(w, h)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        when (spec.engine) {
            ProceduralEngine.AURORA_MESH -> {
                paint.shader = LinearGradient(
                    0f, 0f, w, h,
                    intArrayOf(AndroidColor.parseColor("#070B16"), c1, c2, AndroidColor.parseColor("#060912")),
                    floatArrayOf(0f, 0.35f, 0.72f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, paint)

                val orb1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(w * 0.25f, h * 0.28f, minDim * 0.75f, withAlpha(c1, 210), AndroidColor.TRANSPARENT, Shader.TileMode.CLAMP)
                }
                canvas.drawCircle(w * 0.25f, h * 0.28f, minDim * 0.75f, orb1)
                val orb2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(w * 0.78f, h * 0.62f, minDim * 0.72f, withAlpha(c2, 195), AndroidColor.TRANSPARENT, Shader.TileMode.CLAMP)
                }
                canvas.drawCircle(w * 0.78f, h * 0.62f, minDim * 0.72f, orb2)
                val orb3 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(w * 0.45f, h * 0.84f, minDim * 0.65f, withAlpha(c3, 175), AndroidColor.TRANSPARENT, Shader.TileMode.CLAMP)
                }
                canvas.drawCircle(w * 0.45f, h * 0.84f, minDim * 0.65f, orb3)
            }

            ProceduralEngine.VAPORWAVE_GRID -> {
                val horizonY = h * 0.56f
                paint.shader = LinearGradient(
                    0f, 0f, 0f, horizonY,
                    intArrayOf(AndroidColor.parseColor("#100728"), c2, c1, AndroidColor.parseColor("#120624")),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, horizonY, paint)
                paint.shader = LinearGradient(
                    0f, horizonY, 0f, h,
                    AndroidColor.parseColor("#180833"), AndroidColor.parseColor("#070312"), Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, horizonY, w, h, paint)

                val sunR = minDim * (0.26f + spec.density * 0.08f)
                val sunCx = w * 0.5f
                val sunCy = horizonY - sunR * 0.35f
                paint.shader = LinearGradient(sunCx, sunCy - sunR, sunCx, sunCy + sunR, intArrayOf(AndroidColor.parseColor("#FFE066"), c1, c2), null, Shader.TileMode.CLAMP)
                canvas.drawCircle(sunCx, sunCy, sunR, paint)

                val cutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.parseColor("#15072C") }
                for (i in 0..4) {
                    val sy = sunCy + sunR * (0.08f + i * 0.17f)
                    cutPaint.strokeWidth = 9f + i * 4f
                    canvas.drawLine(sunCx - sunR, sy, sunCx + sunR, sy, cutPaint)
                }

                val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = withAlpha(c3, 210)
                    strokeWidth = 4.5f
                }
                val lines = (8 + (spec.density * 8).toInt()).coerceIn(6, 16)
                for (i in 0..lines) {
                    val t = i.toFloat() / lines
                    val y = horizonY + t * t * (h - horizonY)
                    canvas.drawLine(0f, y, w, y, gridPaint)
                }
                for (i in -10..10) {
                    canvas.drawLine(w * 0.5f, horizonY, w * 0.5f + i * w * 0.18f, h, gridPaint)
                }
            }

            ProceduralEngine.LUXURY_FACETS -> {
                paint.shader = LinearGradient(0f, 0f, w, h, intArrayOf(AndroidColor.parseColor("#0A0806"), c3, AndroidColor.parseColor("#15100B")), null, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, w, h, paint)
                val count = (5 + (spec.density * 4).toInt()).coerceIn(4, 9)
                for (i in 0 until count) {
                    val frac = i.toFloat() / count
                    val path = AndroidPath().apply {
                        moveTo(w * (-0.2f + frac * 1.1f), 0f)
                        lineTo(w * (0.35f + frac * 1.0f), 0f)
                        lineTo(w * (0.05f + frac * 0.9f), h)
                        lineTo(w * (-0.45f + frac * 0.95f), h)
                        close()
                    }
                    val stripe = if (i % 2 == 0) c1 else c2
                    val fp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = LinearGradient(0f, 0f, w, h, withAlpha(stripe, 80), AndroidColor.TRANSPARENT, Shader.TileMode.CLAMP)
                    }
                    canvas.drawPath(path, fp)
                    val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = withAlpha(c2, 120)
                        strokeWidth = 3f
                    }
                    canvas.drawLine(w * (0.35f + frac * 1.0f), 0f, w * (0.05f + frac * 0.9f), h, linePaint)
                }
            }

            ProceduralEngine.PASTEL_BOKEH -> {
                paint.shader = LinearGradient(0f, 0f, w, h, intArrayOf(c1, c2, c3), null, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, w, h, paint)
                listOf(
                    Triple(0.22f, 0.24f, 0.42f),
                    Triple(0.78f, 0.30f, 0.36f),
                    Triple(0.35f, 0.66f, 0.46f),
                    Triple(0.75f, 0.78f, 0.38f)
                ).forEachIndexed { idx, (fx, fy, fr) ->
                    val col = if (idx % 2 == 0) AndroidColor.WHITE else c3
                    val op = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = RadialGradient(w * fx, h * fy, minDim * fr, withAlpha(col, 165), AndroidColor.TRANSPARENT, Shader.TileMode.CLAMP)
                    }
                    canvas.drawCircle(w * fx, h * fy, minDim * fr, op)
                }
            }

            ProceduralEngine.TOPO_WAVES -> {
                paint.shader = LinearGradient(0f, 0f, 0f, h, AndroidColor.parseColor("#0A0F1A"), AndroidColor.parseColor("#080C15"), Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, w, h, paint)
                val rings = (8 + (spec.density * 8).toInt()).coerceIn(6, 16)
                val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 6f
                }
                for (i in 0 until rings) {
                    val baseY = h * (0.12f + i * (0.78f / rings))
                    val path = AndroidPath().apply {
                        moveTo(0f, baseY)
                        for (s in 1..30) {
                            val x = w * (s / 30f)
                            val wave = sin((s / 30f) * 2.0 * PI + i * 0.65).toFloat() * (65f + i * 6f)
                            lineTo(x, baseY + wave)
                        }
                    }
                    strokePaint.color = withAlpha(if (i % 2 == 0) c1 else c3, 185)
                    canvas.drawPath(path, strokePaint)
                }
            }

            ProceduralEngine.AMOLED_PRISM -> {
                canvas.drawColor(AndroidColor.BLACK)
                val cx = w * 0.5f
                val cy = h * 0.48f
                val beamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = minDim * 0.13f }
                listOf(Triple(c1, -0.35f, -0.6f), Triple(c2, 0.55f, -0.5f), Triple(c3, 0.45f, 0.65f), Triple(c1, -0.5f, 0.55f)).forEach { (col, bx, by) ->
                    beamPaint.shader = LinearGradient(cx, cy, cx + w * bx, cy + h * by, withAlpha(col, 220), AndroidColor.TRANSPARENT, Shader.TileMode.CLAMP)
                    canvas.drawLine(cx, cy, cx + w * bx, cy + h * by, beamPaint)
                }
                val r = minDim * 0.24f
                val diamond = AndroidPath().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r * 0.72f, cy)
                    lineTo(cx, cy + r)
                    lineTo(cx - r * 0.72f, cy)
                    close()
                }
                val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(cx - r, cy - r, cx + r, cy + r, withAlpha(AndroidColor.WHITE, 90), withAlpha(c1, 110), Shader.TileMode.CLAMP)
                }
                canvas.drawPath(diamond, fill)
                val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 6f
                    color = withAlpha(AndroidColor.WHITE, 200)
                }
                canvas.drawPath(diamond, edge)
            }
        }
        return bitmap
    }

    private fun withAlpha(color: Int, alpha: Int): Int {
        return AndroidColor.argb(
            alpha.coerceIn(0, 255),
            AndroidColor.red(color),
            AndroidColor.green(color),
            AndroidColor.blue(color)
        )
    }
}
