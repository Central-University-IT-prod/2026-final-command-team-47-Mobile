package com.prod.prodfinal.core.design.theme.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val CrossedSwords: ImageVector
    get() = ImageVector.Builder(
        name = "CrossedSwords",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = null,
            pathFillType = PathFillType.NonZero,
            stroke = androidx.compose.ui.graphics.SolidColor(Color.Unspecified),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(18.5f, 5.5f)
            lineTo(5.5f, 18.5f)
            moveTo(4f, 16f)
            lineTo(8f, 20f)
            moveTo(5.5f, 5.5f)
            lineTo(18.5f, 18.5f)
            moveTo(16f, 20f)
            lineTo(20f, 16f)
        }
    }.build()
