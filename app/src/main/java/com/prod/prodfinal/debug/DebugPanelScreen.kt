package com.prod.prodfinal.debug

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.prod.prodfinal.core.design.theme.Success
import com.prod.prodfinal.core.design.theme.Warning
import androidx.hilt.navigation.compose.hiltViewModel
import com.prod.prodfinal.core.ui.components.GameButton
import com.prod.prodfinal.core.ui.components.GameTopBar
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.data.api.dto.AllServicesHealthDto
import com.prod.prodfinal.data.api.dto.HealthResponseDto
import com.prod.prodfinal.data.api.dto.ServiceHealthResult
import com.prod.prodfinal.core.design.theme.PRODFinalTheme
import com.prod.prodfinal.domain.model.Card as GameCard
import com.prod.prodfinal.domain.model.CardRarity
import com.prod.prodfinal.domain.model.GameBoard
import com.prod.prodfinal.domain.model.MatchState
import com.prod.prodfinal.domain.model.MatchStatus
import com.prod.prodfinal.domain.model.Player
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun DebugPanelScreen(
    onNavigateBack: (() -> Unit)? = null,
    onNavigateToAdminPanel: (() -> Unit)? = null,
    onNavigateToLogs: (() -> Unit)? = null,
    viewModel: DebugViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sessionInfo by viewModel.sessionInfo.collectAsStateWithLifecycle()
    val useLocalBot by viewModel.useLocalBot.collectAsStateWithLifecycle()
    DebugPanelContent(
        uiState = uiState,
        sessionInfo = sessionInfo,
        useLocalBot = useLocalBot,
        onNavigateBack = onNavigateBack,
        onNavigateToAdminPanel = onNavigateToAdminPanel,
        onNavigateToLogs = onNavigateToLogs,
        onResetMatch = { viewModel.resetMatch() },
        onSimulateError = { viewModel.simulateError() },
        onSetUseLocalBot = { viewModel.setUseLocalBot(it) },
        onSetUseMockData = { viewModel.setUseMockData(it) },
        useMockData = viewModel.useMockData.collectAsStateWithLifecycle().value,
        onCheckHealth = { viewModel.checkHealth() }
    )
}

@Composable
private fun DebugPanelContent(
    uiState: DebugUiState,
    sessionInfo: String,
    useLocalBot: Boolean,
    onNavigateBack: (() -> Unit)?,
    onNavigateToAdminPanel: (() -> Unit)?,
    onNavigateToLogs: (() -> Unit)?,
    onResetMatch: () -> Unit,
    onSimulateError: () -> Unit,
    onSetUseLocalBot: (Boolean) -> Unit,
    onSetUseMockData: (Boolean) -> Unit,
    useMockData: Boolean,
    onCheckHealth: () -> Unit
) {
    Scaffold(
        topBar = { GameTopBar(title = "Debug Panel", onNavigateBack = onNavigateBack) },
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 0.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(text = "Actions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Локальный бот (тест)",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = useLocalBot,
                    onCheckedChange = onSetUseLocalBot
                )
            }
            Text(
                text = "При включении «Играть с ботом» использует локальный MockMatchDataSource вместо бэкенда.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Моковые данные (без бэка)", style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = useMockData,
                    onCheckedChange = onSetUseMockData
                )
            }
            Text(
                text = "При включении API-запросы возвращают mock из assets. Изменения применяются сразу (кэш сбрасывается).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GameButton(text = "Reset Match", onClick = onResetMatch, modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            GameButton(text = "Simulate Error", onClick = onSimulateError)

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { onNavigateToAdminPanel?.invoke() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Warning),
                border = BorderStroke(1.dp, Warning)
            ) {
                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Открыть Admin Panel")
            }

            Spacer(modifier = Modifier.height(8.dp))
            GameButton(
                text = "Логи",
                onClick = { onNavigateToLogs?.invoke() },
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            Text(text = "Auth Session", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Text(
                    text = sessionInfo,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            Text(text = "Player Data", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            when (val state = uiState.playerState) {
                is UiState.Loading -> Text(text = "Loading...")
                is UiState.Error -> Text(text = "Error: ${state.message}", color = MaterialTheme.colorScheme.error)
                is UiState.Empty -> Text(text = "No data")
                is UiState.Success -> PlayerDebugCard(state.data)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            Text(text = "Match State", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            when (val state = uiState.matchState) {
                is UiState.Loading -> Text(text = "Loading...")
                is UiState.Error -> Text(text = "Error: ${state.message}", color = MaterialTheme.colorScheme.error)
                is UiState.Empty -> Text(text = "No active match", color = MaterialTheme.colorScheme.onSurfaceVariant)
                is UiState.Success -> MatchDebugCard(state.data)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            Text(text = "Cards (${(uiState.cardsState as? UiState.Success)?.data?.size ?: 0})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            when (val state = uiState.cardsState) {
                is UiState.Loading -> Text(text = "Loading...")
                is UiState.Error -> Text(text = "Error: ${state.message}", color = MaterialTheme.colorScheme.error)
                is UiState.Empty -> Text(text = "No cards")
                is UiState.Success -> state.data.forEach { card -> CardDebugItem(card) }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            Text(text = "Backend Health", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            GameButton(text = "Проверить сервер", onClick = onCheckHealth)
            Spacer(modifier = Modifier.height(8.dp))
            when (val state = uiState.healthState) {
                is UiState.Loading -> Text(text = "Проверка...")
                is UiState.Error -> Text(text = "Ошибка: ${state.message}", color = MaterialTheme.colorScheme.error)
                is UiState.Empty -> Text(text = "Нажмите кнопку для проверки", color = MaterialTheme.colorScheme.onSurfaceVariant)
                is UiState.Success -> AllServicesHealthCard(state.data)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DebugPanelScreenPreview() {
    val mockPlayer = Player(
        id = "user-1",
        username = "TestUser",
        phone = "",
        avatarUrl = "",
        status = "ACTIVE",
        rank = 5,
        rankTitle = "Новичок",
        rating = 1200,
        level = 1,
        experience = 0,
        wins = 10,
        losses = 5,
        winRate = 0.67f,
        totalCards = 25,
        coins = 500,
        matchesPlayed = 15
    )
    val mockCard = GameCard("card-1", "Тестовая карта", 5, 4, 3, 6, CardRarity.RARE)
    val mockMatch = MatchState(
        matchId = 1L,
        matchIdRaw = "match-1",
        board = GameBoard(),
        currentTurn = 1L,
        playerId = 1L,
        opponentId = 2L,
        opponentName = "BotPlayer",
        playerScore = 2,
        enemyScore = 1,
        status = MatchStatus.IN_PROGRESS,
        playerHand = listOf(mockCard),
        opponentHandSize = 4
    )
    val mockHealth = AllServicesHealthDto(
        match = com.prod.prodfinal.data.api.dto.ServiceHealthResult.Success(
            com.prod.prodfinal.data.api.dto.HealthResponseDto("UP", true, true, 0)
        ),
        player = com.prod.prodfinal.data.api.dto.ServiceHealthResult.Success(
            com.prod.prodfinal.data.api.dto.HealthResponseDto("UP", true, true, 0)
        ),
        cards = com.prod.prodfinal.data.api.dto.ServiceHealthResult.Success(
            com.prod.prodfinal.data.api.dto.HealthResponseDto("UP", true, true, 0)
        ),
        shop = com.prod.prodfinal.data.api.dto.ServiceHealthResult.Success(
            com.prod.prodfinal.data.api.dto.HealthResponseDto("UP", true, true, 0)
        )
    )
    val mockUiState = DebugUiState(
        playerState = UiState.Success(mockPlayer),
        cardsState = UiState.Success(listOf(mockCard)),
        matchState = UiState.Empty,
        healthState = UiState.Success(mockHealth)
    )
    PRODFinalTheme {
        DebugPanelContent(
            uiState = mockUiState,
            sessionInfo = "userId=user-1\nusername=TestUser\ncreatedAt=2024-01-15",
            useLocalBot = false,
            onNavigateBack = null,
            onNavigateToAdminPanel = null,
            onNavigateToLogs = null,
            onResetMatch = {},
            onSimulateError = {},
            onSetUseLocalBot = {},
            onSetUseMockData = {},
            useMockData = false,
            onCheckHealth = {}
        )
    }
}

@Composable
private fun PlayerDebugCard(player: Player) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = "Username: ${player.username}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Rating: ${player.rating}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Coins: ${player.coins}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Matches: ${player.matchesPlayed}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "W/L: ${player.wins}/${player.losses}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun MatchDebugCard(match: MatchState) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = "Match ID: ${match.matchId}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Status: ${match.status}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Score: ${match.playerScore} - ${match.enemyScore}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Hand size: ${match.playerHand.size}", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Board:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            for (row in 0..2) {
                val rowText = (0..2).joinToString(" | ") { col ->
                    val cell = match.board.getCell(row, col)
                    cell.card?.name?.take(6) ?: "empty"
                }
                Text(text = rowText, style = MaterialTheme.typography.bodySmall, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
            }
        }
    }
}

@Composable
private fun AllServicesHealthCard(data: AllServicesHealthDto) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ServiceHealthCard("Match (8080)", data.match)
        ServiceHealthCard("Player (8082)", data.player)
        ServiceHealthCard("Cards (8083)", data.cards)
        ServiceHealthCard("Shop (8084)", data.shop)
    }
}

@Composable
private fun ServiceHealthCard(serviceName: String, result: ServiceHealthResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            when (result) {
                is ServiceHealthResult.Success -> {
                    val health = result.health
                    val isHealthy = health.status.equals("UP", ignoreCase = true)
                    val statusColor = if (isHealthy) Success else MaterialTheme.colorScheme.error
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isHealthy) Icons.Default.CheckCircle else Icons.Default.Cancel,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = serviceName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHealthy) "Работает" else "Недоступен",
                            style = MaterialTheme.typography.labelMedium,
                            color = statusColor
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    HealthRow("Database", health.database)
                    HealthRow("Redis", health.redis)
                    if (health.queueSize > 0) {
                        Text(text = "В очереди: ${health.queueSize} игроков", style = MaterialTheme.typography.bodySmall)
                    }
                }
                is ServiceHealthResult.Error -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Cancel,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = serviceName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Недоступен",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = result.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun HealthRow(label: String, ok: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (ok) Icons.Default.CheckCircle else Icons.Default.Cancel,
            contentDescription = null,
            tint = if (ok) Success else MaterialTheme.colorScheme.error,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun CardDebugItem(card: GameCard) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Row(modifier = Modifier.padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = "${card.id}. ${card.name}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            Text(text = "[${card.top}/${card.right}/${card.bottom}/${card.left}]", style = MaterialTheme.typography.bodySmall, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
            Text(text = card.rarity.name, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(start = 8.dp))
        }
    }
}
