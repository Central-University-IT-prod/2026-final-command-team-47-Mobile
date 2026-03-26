package com.prod.prodfinal.feature.friends

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prod.prodfinal.core.design.theme.BoardBackground
import com.prod.prodfinal.core.design.theme.DarkBackground
import com.prod.prodfinal.core.design.theme.PrimaryYellow
import com.prod.prodfinal.core.ui.components.ErrorRetryView
import com.prod.prodfinal.core.ui.components.GameTopBar
import com.prod.prodfinal.core.ui.components.LoadingIndicator
import com.prod.prodfinal.core.ui.components.PlayerAvatar
import com.prod.prodfinal.core.util.UiState

@Composable
fun FriendProfileScreen(
    onNavigateBack: () -> Unit,
    viewModel: FriendProfileViewModel = hiltViewModel()
) {
    val profileState by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { GameTopBar(title = "Профиль друга", onNavigateBack = onNavigateBack) },
        containerColor = DarkBackground,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0)
    ) { paddingValues ->
        when (val s = profileState) {
            is UiState.Loading -> LoadingIndicator(modifier = Modifier.padding(paddingValues))
            is UiState.Error -> ErrorRetryView(
                message = s.message,
                onRetry = { viewModel.load() },
                modifier = Modifier.padding(paddingValues)
            )
            is UiState.Empty -> ErrorRetryView(
                message = "Профиль не найден",
                onRetry = { viewModel.load() },
                modifier = Modifier.padding(paddingValues)
            )
            is UiState.Success -> FriendProfileContent(
                player = (s as UiState.Success<com.prod.prodfinal.domain.model.Player>).data,
                modifier = Modifier.padding(paddingValues)
            )
        }
    }
}

@Composable
private fun FriendProfileContent(
    player: com.prod.prodfinal.domain.model.Player,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        PlayerAvatar(avatarUrl = player.avatarUrl, size = 96.dp)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = player.username,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = player.rankTitle,
            style = MaterialTheme.typography.titleMedium,
            color = PrimaryYellow,
            modifier = Modifier.padding(top = 4.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BoardBackground),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatItem(label = "Рейтинг", value = "${player.rating}")
                    StatItem(label = "Ранг", value = player.rankTitle)
                    StatItem(label = "Победы", value = "${player.wins}")
                    StatItem(label = "Поражения", value = "${player.losses}")
                    StatItem(label = "Винрейт", value = "${player.winRate.toInt()}%")
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatItem(label = "Матчи", value = "${player.matchesPlayed}")
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = PrimaryYellow
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f)
        )
    }
}
