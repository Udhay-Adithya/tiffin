package com.tiffin.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.tiffin.app.ui.theme.TiffinCream
import com.tiffin.app.ui.theme.TiffinSaffron
import com.tiffin.app.ui.theme.artworkPaletteFor
import kotlin.math.min

@Composable
internal fun KitchenArtwork(
    kitchenId: String,
    modifier: Modifier = Modifier,
) {
    val palette = artworkPaletteFor(kitchenId)
    Canvas(modifier = modifier.clearAndSetSemantics { }) {
        val width = size.width
        val height = size.height
        drawRect(color = palette.background)

        drawCircle(
            color = palette.foreground.copy(alpha = 0.16f),
            radius = height * 0.28f,
            center = Offset(width * 0.10f, height * 0.80f),
        )
        drawCircle(
            color = palette.foreground.copy(alpha = 0.14f),
            radius = height * 0.06f,
            center = Offset(width * 0.22f, height * 0.24f),
        )
        drawCircle(
            color = palette.foreground.copy(alpha = 0.14f),
            radius = height * 0.035f,
            center = Offset(width * 0.32f, height * 0.36f),
        )
        drawCircle(
            color = palette.accent,
            radius = height * 0.58f,
            center = Offset(width * 0.80f, height * 0.26f),
        )

        drawTiffinDabba(
            centerX = width * 0.78f,
            baseY = height * 0.88f,
            unit = height * 0.24f,
            body = palette.foreground,
            accent = palette.detail,
            steam = palette.foreground.copy(alpha = 0.72f),
        )
    }
}

@Composable
internal fun TiffinDabbaIllustration(
    modifier: Modifier = Modifier,
    bodyColor: Color = TiffinCream,
    accentColor: Color = TiffinSaffron,
    steamColor: Color = TiffinCream.copy(alpha = 0.72f),
) {
    Canvas(modifier = modifier.clearAndSetSemantics { }) {
        val side = min(size.width, size.height)
        drawTiffinDabba(
            centerX = size.width / 2f,
            baseY = size.height * 0.90f,
            unit = side * 0.27f,
            body = bodyColor,
            accent = accentColor,
            steam = steamColor,
        )
    }
}

private fun DrawScope.drawTiffinDabba(
    centerX: Float,
    baseY: Float,
    unit: Float,
    body: Color,
    accent: Color,
    steam: Color,
) {
    val tierWidth = unit * 1.62f
    val tierHeight = unit * 0.46f
    val gap = unit * 0.10f
    val left = centerX - tierWidth / 2f
    val totalTiersHeight = tierHeight * 3f + gap * 2f
    val topTierY = baseY - totalTiersHeight

    // Handle arch above the lid.
    val handleWidth = unit * 0.78f
    val handleHeight = unit * 0.62f
    drawArc(
        color = body,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(centerX - handleWidth / 2f, topTierY - handleHeight + unit * 0.10f),
        size = Size(handleWidth, handleHeight),
        style = Stroke(width = unit * 0.13f, cap = StrokeCap.Round),
    )

    // Stacked steel tiers.
    for (index in 0..2) {
        val tierTop = baseY - tierHeight * (index + 1) - gap * index
        drawRoundRect(
            color = body,
            topLeft = Offset(left, tierTop),
            size = Size(tierWidth, tierHeight),
            cornerRadius = CornerRadius(unit * 0.16f, unit * 0.16f),
        )
        drawCircle(
            color = accent.copy(alpha = 0.92f),
            radius = unit * 0.055f,
            center = Offset(centerX + tierWidth * 0.28f, tierTop + tierHeight / 2f),
        )
    }

    // Side clasp spanning all tiers.
    drawRoundRect(
        color = accent,
        topLeft = Offset(left - unit * 0.09f, topTierY + unit * 0.14f),
        size = Size(unit * 0.18f, totalTiersHeight - unit * 0.28f),
        cornerRadius = CornerRadius(unit * 0.09f, unit * 0.09f),
    )

    // Lid knob.
    drawRoundRect(
        color = body,
        topLeft = Offset(centerX - unit * 0.24f, topTierY - unit * 0.11f),
        size = Size(unit * 0.48f, unit * 0.15f),
        cornerRadius = CornerRadius(unit * 0.075f, unit * 0.075f),
    )

    // Steam curls.
    val steamBaseY = topTierY - handleHeight - unit * 0.03f
    listOf(-0.24f, 0.20f).forEach { offsetFraction ->
        val x = centerX + unit * offsetFraction
        val steamPath = Path().apply {
            moveTo(x, steamBaseY)
            cubicTo(
                x - unit * 0.16f,
                steamBaseY - unit * 0.12f,
                x + unit * 0.16f,
                steamBaseY - unit * 0.20f,
                x,
                steamBaseY - unit * 0.34f,
            )
        }
        drawPath(
            path = steamPath,
            color = steam,
            style = Stroke(width = unit * 0.065f, cap = StrokeCap.Round),
        )
    }
}
