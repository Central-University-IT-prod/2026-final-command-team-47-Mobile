package com.prod.prodfinal.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.prod.prodfinal.core.design.theme.DarkBackground

@Composable
fun FadingEdgeBox(
    modifier: Modifier = Modifier,
    fadeHeight: Dp = 48.dp,
    fadeColor: Color = DarkBackground,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier) {
        content()
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(fadeHeight)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, fadeColor)
                    )
                )
        )
    }
}
