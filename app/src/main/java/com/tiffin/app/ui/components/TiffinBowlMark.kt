package com.tiffin.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
internal fun TiffinBowlMark(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
) {
    Canvas(
        modifier = modifier
            .size(size)
            .clearAndSetSemantics { },
    ) {
        val width = this.size.width
        val height = this.size.height
        drawCircle(color = containerColor, radius = width / 2f)

        val bowlLeft = width * 0.27f
        val bowlRight = width * 0.73f
        val bowlTop = height * 0.47f
        val bowlBottom = height * 0.72f

        val bowl = Path().apply {
            moveTo(bowlLeft, bowlTop)
            lineTo(bowlRight, bowlTop)
            cubicTo(
                bowlRight,
                bowlTop + (bowlBottom - bowlTop) * 0.62f,
                width * 0.63f,
                bowlBottom,
                width * 0.5f,
                bowlBottom,
            )
            cubicTo(
                width * 0.37f,
                bowlBottom,
                bowlLeft,
                bowlTop + (bowlBottom - bowlTop) * 0.62f,
                bowlLeft,
                bowlTop,
            )
            close()
        }
        drawPath(path = bowl, color = contentColor)

        drawLine(
            color = contentColor,
            start = Offset(width * 0.23f, bowlTop),
            end = Offset(width * 0.77f, bowlTop),
            strokeWidth = width * 0.065f,
            cap = StrokeCap.Round,
        )

        val steamStart = bowlTop - height * 0.075f
        val steamEnd = bowlTop - height * 0.2f
        listOf(0.41f, 0.5f, 0.59f).forEach { fraction ->
            val x = width * fraction
            val steam = Path().apply {
                moveTo(x, steamStart)
                cubicTo(
                    x - width * 0.035f,
                    steamStart - height * 0.05f,
                    x + width * 0.035f,
                    steamStart - height * 0.09f,
                    x,
                    steamEnd,
                )
            }
            drawPath(
                path = steam,
                color = contentColor,
                style = Stroke(width = width * 0.032f, cap = StrokeCap.Round),
            )
        }
    }
}
