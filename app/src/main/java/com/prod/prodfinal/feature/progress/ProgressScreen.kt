package com.prod.prodfinal.feature.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.prod.prodfinal.core.design.theme.BoardBackground
import com.prod.prodfinal.core.design.theme.DarkBackground
import com.prod.prodfinal.core.design.theme.PrimaryYellow
import com.prod.prodfinal.core.design.theme.SecondaryYellow
import com.prod.prodfinal.core.design.theme.TextSecondary
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.prod.prodfinal.core.design.theme.Success
import com.prod.prodfinal.core.ui.components.AchievementCard
import com.prod.prodfinal.core.ui.components.ErrorRetryView
import com.prod.prodfinal.core.ui.components.GameTopBar
import com.prod.prodfinal.core.ui.components.LoadingIndicator
import com.prod.prodfinal.core.ui.components.ScoreBadge
import com.prod.prodfinal.core.ui.components.ShimmerBox
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.domain.model.Progress

@Composable
fun ProgressScreen(
    onNavigateBack: () -> Unit,
    viewModel: ProgressViewModel = hiltViewModel()
) {
    val progressState by viewModel.progressState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { GameTopBar(title = "Прогресс", onNavigateBack = onNavigateBack) },
        containerColor = DarkBackground,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0)
    ) { paddingValues ->
        when (val state = progressState) {
            is UiState.Loading -> Column(
                modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShimmerBox(modifier = Modifier.fillMaxWidth().height(100.dp))
                ShimmerBox(modifier = Modifier.fillMaxWidth().height(56.dp))
                ShimmerBox(modifier = Modifier.fillMaxWidth().height(80.dp))
                ShimmerBox(modifier = Modifier.fillMaxWidth().height(80.dp))
                ShimmerBox(modifier = Modifier.fillMaxWidth().height(80.dp))
            }
            is UiState.Error -> ErrorRetryView(message = state.message, onRetry = { viewModel.loadProgress() }, modifier = Modifier.padding(paddingValues))
            is UiState.Empty -> ErrorRetryView(message = "Нет данных о прогрессе", onRetry = { viewModel.loadProgress() }, modifier = Modifier.padding(paddingValues))
            is UiState.Success -> ProgressContent(progress = state.data, modifier = Modifier.padding(paddingValues))
        }
    }
}

@Composable
private fun ProgressContent(progress: Progress, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {

        // Level hero card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF1C2A55), Color(0xFF0F1A38), DarkBackground)
                        ),
                        androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "УРОВЕНЬ",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryYellow.copy(alpha = 0.75f),
                                letterSpacing = 2.sp
                            )
                            Text(
                                text = "${progress.level}",
                                fontSize = 60.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryYellow,
                                lineHeight = 60.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(PrimaryYellow.copy(alpha = 0.18f), Color.Transparent)
                                    ),
                                    CircleShape
                                )
                                .border(2.dp, PrimaryYellow.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "♦", fontSize = 28.sp, color = PrimaryYellow)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val xpFraction = (progress.experience.toFloat() / progress.experienceToNext.coerceAtLeast(1)).coerceIn(0f, 1f)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Опыт", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Text(
                            text = "${progress.experience} / ${progress.experienceToNext} XP",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(5.dp))
                            .background(PrimaryYellow.copy(alpha = 0.1f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(xpFraction)
                                .fillMaxHeight()
                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(5.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(PrimaryYellow, SecondaryYellow)
                                    )
                                )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ScoreBadge(label = "Матчи", value = "${progress.totalMatches}", modifier = Modifier.weight(1f))
            ScoreBadge(label = "Винрейт", value = "${progress.winRate.toInt()}%", color = Success, modifier = Modifier.weight(1f))
            ScoreBadge(label = "Серия", value = "${progress.currentStreak}", modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Достижения",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = PrimaryYellow
        )
        Spacer(modifier = Modifier.height(8.dp))

        progress.achievements.forEach { achievement ->
            AchievementCard(
                achievement = achievement,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
        }
    }
}
