package com.prod.prodfinal.feature.result

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.prod.prodfinal.core.design.theme.CardBackground
import com.prod.prodfinal.core.design.theme.CoinColor
import com.prod.prodfinal.core.design.theme.DarkBackground
import com.prod.prodfinal.core.design.theme.EnemyRed
import com.prod.prodfinal.core.design.theme.PrimaryYellow
import com.prod.prodfinal.core.design.theme.Success
import com.prod.prodfinal.core.ui.components.GameButton
import com.prod.prodfinal.core.ui.components.GameTopBar
import com.prod.prodfinal.core.ui.components.ScoreBadge
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun ResultScreen(
    onPlayAgain: () -> Unit,
    onBackToProfile: () -> Unit,
    viewModel: ResultViewModel = hiltViewModel()
) {
    val result by viewModel.result.collectAsStateWithLifecycle()

    var ratingTarget by remember { mutableStateOf(0) }
    var coinsTarget by remember { mutableStateOf(0) }
    val animatedRating by animateIntAsState(ratingTarget, animationSpec = tween(600), label = "rating")
    val animatedCoins by animateIntAsState(coinsTarget, animationSpec = tween(600), label = "coins")

    LaunchedEffect(result) {
        delay(400)
        ratingTarget = result.ratingChange
        coinsTarget = result.coinsReward
    }

    Scaffold(
        topBar = { GameTopBar(title = "Результат") },
        containerColor = DarkBackground,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0)
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(paddingValues).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                var titleVisible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { titleVisible = true }

                AnimatedVisibility(
                    visible = titleVisible,
                    enter = scaleIn(animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn()
                ) {
                    val titlePulse by rememberInfiniteTransition(label = "titlePulse").animateFloat(
                        initialValue = 1f,
                        targetValue = 1.08f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(800),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "titlePulseVal"
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp)
                            .graphicsLayer { scaleX = if (result.isWin) titlePulse else 1f; scaleY = if (result.isWin) titlePulse else 1f }
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        if (result.isWin) PrimaryYellow.copy(alpha = 0.2f) else EnemyRed.copy(alpha = 0.2f),
                                        if (result.isWin) PrimaryYellow.copy(alpha = 0f) else EnemyRed.copy(alpha = 0f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (result.isWin) "ПОБЕДА!" else "ПОРАЖЕНИЕ",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (result.isWin) Success else MaterialTheme.colorScheme.error,
                            fontSize = 40.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ScoreBadge(label = "Вы", value = "${result.playerScore}", modifier = Modifier.weight(1f))
                    ScoreBadge(label = "Противник", value = "${result.enemyScore}", color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${if (result.ratingChange >= 0) "+" else ""}${animatedRating}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (result.ratingChange >= 0) Success else MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = "Рейтинг",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "+${animatedCoins}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = CoinColor
                            )
                            Text(
                                text = "Монеты",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                GameButton(text = "Играть снова", onClick = onPlayAgain, modifier = Modifier.padding(vertical = 4.dp))
                GameButton(text = "Вернуться в профиль", onClick = onBackToProfile, modifier = Modifier.padding(vertical = 4.dp))
            }

            if (result.isWin) {
                ConfettiOverlay()
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f))
                )
            }
        }
    }
}

@Composable
private fun ConfettiOverlay() {
    data class Particle(val x: Float, val yStart: Float, val speed: Float, val size: Float, val isRect: Boolean)
    val particles = remember {
        List(45) {
            Particle(
                x = Random.nextFloat(),
                yStart = Random.nextFloat(),
                speed = Random.nextFloat(),
                size = 4f + Random.nextFloat() * 8f,
                isRect = Random.nextBoolean()
            )
        }
    }
    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2500), RepeatMode.Restart),
        label = "confettiProgress"
    )
    val alphaProgress by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "confettiAlpha"
    )
    val colors = listOf(PrimaryYellow, Color.Cyan, Color(0xFFFF6B6B), Color.Green, Color.Magenta, Color(0xFFFFD700))
    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEachIndexed { i, (x, yStart, speed, particleSize, isRect) ->
            val yPos = (yStart + progress * (0.4f + speed * 0.6f)) % 1.1f
            val color = colors[i % colors.size].copy(alpha = alphaProgress * 0.85f)
            val cx = x * size.width
            val cy = yPos * size.height
            if (isRect) {
                drawRect(
                    color = color,
                    topLeft = Offset(cx - particleSize, cy - particleSize * 0.6f),
                    size = Size(particleSize * 2, particleSize * 1.2f)
                )
            } else {
                drawCircle(
                    color = color,
                    radius = particleSize,
                    center = Offset(cx, cy)
                )
            }
        }
    }
}
