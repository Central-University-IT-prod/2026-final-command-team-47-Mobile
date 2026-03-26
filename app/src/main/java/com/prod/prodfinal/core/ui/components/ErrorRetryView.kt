package com.prod.prodfinal.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.prod.prodfinal.core.design.theme.TextPrimary
import com.prod.prodfinal.core.design.theme.TextSecondary
import com.prod.prodfinal.core.design.theme.Warning

@Composable
fun ErrorRetryView(
    message: String,           // kept for potential debug use, but NOT shown to user
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    isNetworkError: Boolean = false
) {
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        shakeOffset.animateTo(-8f, tween(60))
        shakeOffset.animateTo(8f, tween(60))
        shakeOffset.animateTo(-4f, tween(60))
        shakeOffset.animateTo(4f, tween(60))
        shakeOffset.animateTo(0f, tween(60))
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (isNetworkError) Icons.Default.WifiOff else Icons.Default.Warning,
            contentDescription = null,
            tint = Warning,
            modifier = Modifier
                .size(48.dp)
                .offset(x = shakeOffset.value.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Возникли технические неполадки",
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Попробуйте ещё раз",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        GameButton(
            text = "Повторить",
            onClick = onRetry,
            modifier = Modifier
                .padding(horizontal = 48.dp)
                .fillMaxWidth()
        )
    }
}
