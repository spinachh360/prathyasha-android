package com.prathyasha.prayer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.prathyasha.prayer.ui.theme.GoldBright
import com.prathyasha.prayer.ui.theme.GoldDeep
import com.prathyasha.prayer.ui.theme.GoldPearlCream
import com.prathyasha.prayer.ui.theme.GoldPearlHighlight
import com.prathyasha.prayer.ui.theme.GoldRich
import com.prathyasha.prayer.ui.theme.Decade1Accent
import com.prathyasha.prayer.ui.theme.Decade1Bottom
import com.prathyasha.prayer.ui.theme.Decade1Mid
import com.prathyasha.prayer.ui.theme.Decade1Top
import com.prathyasha.prayer.ui.theme.Decade2Accent
import com.prathyasha.prayer.ui.theme.Decade2Bottom
import com.prathyasha.prayer.ui.theme.Decade2Mid
import com.prathyasha.prayer.ui.theme.Decade2Top
import com.prathyasha.prayer.ui.theme.Decade3Accent
import com.prathyasha.prayer.ui.theme.Decade3Bottom
import com.prathyasha.prayer.ui.theme.Decade3Mid
import com.prathyasha.prayer.ui.theme.Decade3Top
import com.prathyasha.prayer.ui.theme.Decade4Accent
import com.prathyasha.prayer.ui.theme.Decade4Bottom
import com.prathyasha.prayer.ui.theme.Decade4Mid
import com.prathyasha.prayer.ui.theme.Decade4Top
import com.prathyasha.prayer.ui.theme.Decade5Accent
import com.prathyasha.prayer.ui.theme.Decade5Bottom
import com.prathyasha.prayer.ui.theme.Decade5Mid
import com.prathyasha.prayer.ui.theme.Decade5Top
import com.prathyasha.prayer.ui.theme.DecadeGlowGold
import com.prathyasha.prayer.ui.theme.WoodDeep
import com.prathyasha.prayer.ui.theme.WoodEdge
import com.prathyasha.prayer.ui.theme.WoodGrain
import com.prathyasha.prayer.ui.theme.WoodGrainLight
import com.prathyasha.prayer.ui.theme.WoodHighlight
import com.prathyasha.prayer.ui.theme.WoodLitEdge
import com.prathyasha.prayer.ui.theme.WoodLitHighlight
import com.prathyasha.prayer.ui.theme.WoodLitMid
import com.prathyasha.prayer.ui.theme.WoodLitShadow
import com.prathyasha.prayer.ui.theme.WoodMid
import com.prathyasha.prayer.ui.theme.WoodShadow

/** Per-decade colour theme: accent/glow/background tint shifts subtly
 *  within the emerald family (never the navy of the reference prototype).
 *  Indexed by decade 0..4, so it works for every mystery set. */
internal data class DecadeTheme(
    val accent: Color,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color
)

internal val DecadeThemes = listOf(
    // 1 gold on base emerald
    DecadeTheme(Decade1Accent, Decade1Top, Decade1Mid, Decade1Bottom),
    // 2 soft blue-teal hint
    DecadeTheme(Decade2Accent, Decade2Top, Decade2Mid, Decade2Bottom),
    // 3 warm amber hint
    DecadeTheme(Decade3Accent, Decade3Top, Decade3Mid, Decade3Bottom),
    // 4 candle gold
    DecadeTheme(Decade4Accent, Decade4Top, Decade4Mid, Decade4Bottom),
    // 5 violet hint blended into emerald-charcoal
    DecadeTheme(Decade5Accent, Decade5Top, Decade5Mid, Decade5Bottom)
)

/**
 * Solid wooden bead: radial-gradient sphere (tan highlight top-left ->
 * warm brown -> dark walnut edge), subtle concentric grain arcs clipped
 * to the bead, soft drop shadow, deterministic per-bead variation.
 * Lit beads are the same wood warmed from within (honey-amber + halo).
 */
internal fun DrawScope.drawWoodenBead(
    center: Offset,
    radius: Float,
    index: Int,
    lit: Boolean,
    groove: Boolean = false
) {
    if (radius <= 0f) return
    // Deterministic variation so beads don't look cloned.
    val v = ((index * 37) % 5 - 2) * 0.035f
    fun vary(c: Color): Color =
        if (v >= 0f) lerp(c, Color.White, v) else lerp(c, Color.Black, -v)

    // Soft drop shadow.
    drawOval(
        color = Color.Black.copy(alpha = 0.38f),
        topLeft = Offset(center.x - radius * 0.92f, center.y + radius * 0.55f),
        size = Size(radius * 1.84f, radius * 0.72f)
    )
    if (lit) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(DecadeGlowGold.copy(alpha = 0.42f), Color.Transparent),
                center = center,
                radius = radius * 2.15f
            ),
            radius = radius * 2.15f,
            center = center
        )
    }
    val bodyColors = if (lit) {
        listOf(
            vary(WoodLitHighlight), vary(WoodLitMid),
            vary(WoodLitEdge), vary(WoodLitShadow)
        )
    } else {
        listOf(
            vary(WoodHighlight), vary(WoodMid),
            vary(WoodEdge), vary(WoodDeep)
        )
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = bodyColors,
            center = Offset(center.x - radius * 0.34f, center.y - radius * 0.36f),
            radius = radius * 1.45f
        ),
        radius = radius,
        center = center
    )
    // Concentric grain arcs, clipped inside the bead.
    val clip = Path().apply {
        addOval(
            androidx.compose.ui.geometry.Rect(
                center.x - radius, center.y - radius,
                center.x + radius, center.y + radius
            )
        )
    }
    clipPath(clip) {
        val grain = WoodGrain.copy(alpha = if (lit) 0.20f else 0.26f)
        val grainLight = WoodGrainLight.copy(alpha = if (lit) 0.22f else 0.14f)
        for (g in 0 until 3) {
            val gr = radius * (0.42f + g * 0.26f)
            val gc = Offset(
                center.x + radius * 0.16f * ((index + g) % 3 - 1),
                center.y + radius * 0.10f * ((index * 2 + g) % 3 - 1)
            )
            drawArc(
                color = if (g % 2 == 0) grain else grainLight,
                startAngle = ((index * 47 + g * 83) % 360).toFloat(),
                sweepAngle = 210f,
                useCenter = false,
                topLeft = Offset(gc.x - gr, gc.y - gr),
                size = Size(gr * 2f, gr * 2f),
                style = Stroke(width = (radius * 0.055f).coerceAtLeast(0.7f))
            )
        }
        // Small wood knot on some beads.
        if (index % 3 == 1) {
            drawCircle(
                color = WoodGrain.copy(alpha = 0.30f),
                radius = radius * 0.13f,
                center = Offset(center.x + radius * 0.34f, center.y + radius * 0.30f)
            )
        }
    }
    if (groove) {
        // Carved ring groove (Our Father bead).
        drawCircle(
            color = WoodGrain.copy(alpha = 0.38f),
            radius = radius * 0.62f,
            center = center,
            style = Stroke(width = (radius * 0.09f).coerceAtLeast(1f))
        )
        drawArc(
            color = WoodGrainLight.copy(alpha = 0.28f),
            startAngle = 200f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(center.x - radius * 0.62f, center.y - radius * 0.62f),
            size = Size(radius * 1.24f, radius * 1.24f),
            style = Stroke(width = (radius * 0.045f).coerceAtLeast(0.7f))
        )
    }
    // Dark walnut rim + specular highlight.
    drawCircle(
        color = WoodShadow.copy(alpha = 0.55f),
        radius = radius,
        center = center,
        style = Stroke(width = (radius * 0.07f).coerceAtLeast(0.8f))
    )
    drawCircle(
        color = Color.White.copy(alpha = if (lit) 0.80f else 0.48f),
        radius = radius * 0.17f,
        center = Offset(center.x - radius * 0.36f, center.y - radius * 0.40f)
    )
}

/**
 * Ornate gold cross with flared, budded (trefoil-style) ends, matching the
 * reference design Robin chose: tall vertical, crossbar above centre, every
 * arm widening into a rounded flare at its tip. Drawn as a single Path with
 * a vertical gold gradient and a deep-gold outline.
 */
internal fun DrawScope.drawOrnateCross(
    center: Offset,
    heightPx: Float,
    alpha: Float,
    glow: Boolean = false
) {
    if (alpha <= 0.01f || heightPx <= 0f) return
    val h = heightPx
    val shaft = 0.072f * h      // half-width of the narrow shaft
    val flare = 0.142f * h      // half-width at the flared tips
    val arm = 0.295f * h        // half-length of the crossbar
    val armHalf = 0.072f * h    // half-thickness of the crossbar shaft
    val armFlare = 0.132f * h   // half-thickness at crossbar tips
    val barY = -0.17f * h       // crossbar centre, above middle
    val top = -0.5f * h
    val bottom = 0.5f * h

    val path = Path().apply {
        // Top tip (flared), left to right with a gently domed top edge.
        moveTo(-flare, top + 0.03f * h)
        quadraticTo(-flare, top, -flare * 0.45f, top)
        quadraticTo(0f, top - 0.018f * h, flare * 0.45f, top)
        quadraticTo(flare, top, flare, top + 0.03f * h)
        // Concave neck into the right side of the shaft.
        quadraticTo(flare * 0.92f, top + 0.10f * h, shaft, top + 0.14f * h)
        lineTo(shaft, barY - armHalf)
        // Out along the top of the crossbar, flaring at the right tip.
        quadraticTo(arm * 0.72f, barY - armHalf, arm - 0.03f * h, barY - armFlare)
        quadraticTo(arm, barY - armFlare, arm, barY - armFlare * 0.45f)
        quadraticTo(arm + 0.018f * h, barY, arm, barY + armFlare * 0.45f)
        quadraticTo(arm, barY + armFlare, arm - 0.03f * h, barY + armFlare)
        quadraticTo(arm * 0.72f, barY + armHalf, shaft, barY + armHalf)
        // Down the shaft, flaring into the bottom tip.
        lineTo(shaft, bottom - 0.14f * h)
        quadraticTo(flare * 0.92f, bottom - 0.10f * h, flare, bottom - 0.03f * h)
        quadraticTo(flare, bottom, flare * 0.45f, bottom)
        quadraticTo(0f, bottom + 0.018f * h, -flare * 0.45f, bottom)
        quadraticTo(-flare, bottom, -flare, bottom - 0.03f * h)
        quadraticTo(-flare * 0.92f, bottom - 0.10f * h, -shaft, bottom - 0.14f * h)
        lineTo(-shaft, barY + armHalf)
        // Left crossbar tip, mirrored.
        quadraticTo(-arm * 0.72f, barY + armHalf, -arm + 0.03f * h, barY + armFlare)
        quadraticTo(-arm, barY + armFlare, -arm, barY + armFlare * 0.45f)
        quadraticTo(-arm - 0.018f * h, barY, -arm, barY - armFlare * 0.45f)
        quadraticTo(-arm, barY - armFlare, -arm + 0.03f * h, barY - armFlare)
        quadraticTo(-arm * 0.72f, barY - armHalf, -shaft, barY - armHalf)
        lineTo(-shaft, top + 0.14f * h)
        quadraticTo(-flare * 0.92f, top + 0.10f * h, -flare, top + 0.03f * h)
        close()
    }

    withTransform({ translate(center.x, center.y) }) {
        if (glow) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GoldBright.copy(alpha = 0.45f * alpha),
                        Color.Transparent
                    ),
                    center = Offset(0f, -0.05f * h),
                    radius = 0.85f * h
                ),
                radius = 0.85f * h,
                center = Offset(0f, -0.05f * h)
            )
            // Soft halo copies of the cross itself for a radiant edge.
            for (scale in listOf(1.14f, 1.07f)) {
                withTransform({ scale(scale, scale, Offset(0f, 0f)) }) {
                    drawPath(
                        path = path,
                        color = GoldBright.copy(alpha = 0.16f * alpha)
                    )
                }
            }
        }
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(
                    GoldPearlCream.copy(alpha = alpha),
                    GoldBright.copy(alpha = alpha),
                    GoldRich.copy(alpha = alpha),
                    GoldDeep.copy(alpha = alpha)
                ),
                startY = top,
                endY = bottom
            )
        )
        drawPath(
            path = path,
            color = GoldDeep.copy(alpha = 0.85f * alpha),
            style = Stroke(width = (h * 0.016f).coerceAtLeast(1f), join = StrokeJoin.Round)
        )
        // Bright centre ridge for a polished-metal feel.
        drawLine(
            color = GoldPearlHighlight.copy(alpha = 0.55f * alpha),
            start = Offset(0f, top + 0.05f * h),
            end = Offset(0f, bottom - 0.05f * h),
            strokeWidth = (h * 0.02f).coerceAtLeast(1f),
            cap = StrokeCap.Round
        )
    }
}
