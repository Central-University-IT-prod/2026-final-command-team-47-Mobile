package com.prod.prodfinal.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.prod.prodfinal.core.design.theme.BoardBackground
import com.prod.prodfinal.core.design.theme.DarkBackground
import com.prod.prodfinal.core.design.theme.PrimaryYellow
import com.prod.prodfinal.core.ui.components.ErrorRetryView
import com.prod.prodfinal.core.ui.components.LoadingIndicator
import com.prod.prodfinal.core.ui.components.PlayerAvatar
import com.prod.prodfinal.core.ui.components.ShimmerBox
import com.prod.prodfinal.core.util.UiState
import androidx.compose.runtime.LaunchedEffect
import com.prod.prodfinal.domain.model.CurrentSeason
import com.prod.prodfinal.domain.model.LeaderboardEntry
import com.prod.prodfinal.domain.model.SeasonLeaderboardEntry
import com.prod.prodfinal.domain.model.Player
import androidx.compose.material.icons.automirrored.filled.ExitToApp

@Composable
fun ProfileScreen(
    onNavigateToProgress: () -> Unit = {},
    onNavigateToFriends: () -> Unit = {},
    onNavigateToShop: () -> Unit = {},
    onNavigateToEcosystem: () -> Unit = {},
    onNavigateToPlayerProfile: (LeaderboardEntry) -> Unit = {},
    onLogout: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.logoutEvent.collect { onLogout() }
    }

    Scaffold(
        containerColor = DarkBackground,
        contentWindowInsets = WindowInsets(0)
    ) { paddingValues ->
        when (val state = profileState) {
            is UiState.Loading -> Column(
                modifier = Modifier.statusBarsPadding().fillMaxSize().padding(paddingValues).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShimmerBox(modifier = Modifier.fillMaxWidth().height(96.dp))
                ShimmerBox(modifier = Modifier.fillMaxWidth().height(120.dp))
                ShimmerBox(modifier = Modifier.fillMaxWidth().height(80.dp))
                ShimmerBox(modifier = Modifier.fillMaxWidth().height(200.dp))
            }
            is UiState.Error -> ErrorRetryView(
                message = state.message,
                onRetry = { viewModel.loadProfile() },
                modifier = Modifier.statusBarsPadding().padding(paddingValues)
            )
            is UiState.Empty -> ErrorRetryView(
                message = "Нет данных профиля",
                onRetry = { viewModel.loadProfile() },
                modifier = Modifier.statusBarsPadding().padding(paddingValues)
            )
            is UiState.Success -> ProfileWithTabs(
                player = state.data.player,
                season = state.data.season,
                viewModel = viewModel,
                onNavigateToProgress = onNavigateToProgress,
                onNavigateToFriends = onNavigateToFriends,
                onNavigateToShop = onNavigateToShop,
                onNavigateToEcosystem = onNavigateToEcosystem,
                onNavigateToPlayerProfile = onNavigateToPlayerProfile,
                onLogout = { viewModel.logout() },
                modifier = Modifier.statusBarsPadding().padding(paddingValues)
            )
        }
    }
}

@Composable
private fun ProfileWithTabs(
    player: Player,
    season: CurrentSeason?,
    viewModel: ProfileViewModel,
    onNavigateToProgress: () -> Unit,
    onNavigateToFriends: () -> Unit,
    onNavigateToShop: () -> Unit,
    onNavigateToEcosystem: () -> Unit,
    onNavigateToPlayerProfile: (LeaderboardEntry) -> Unit,
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    LaunchedEffect(selectedTab) {
        if (selectedTab == 1) viewModel.loadLeaderboard()
    }
    Column(modifier = modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = DarkBackground,
            contentColor = PrimaryYellow,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = PrimaryYellow
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { viewModel.setSelectedTab(0) },
                text = { Text("Профиль") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { viewModel.setSelectedTab(1) },
                text = { Text("Таблица лидеров") }
            )
        }
        when (selectedTab) {
            0 -> ProfileContent(
                player = player,
                season = season,
                onNavigateToProgress = onNavigateToProgress,
                onNavigateToFriends = onNavigateToFriends,
                onNavigateToShop = onNavigateToShop,
                onNavigateToEcosystem = onNavigateToEcosystem,
                onLogout = onLogout
            )
            1 -> LeaderboardTab(
                state = leaderboardState,
                viewModel = viewModel,
                onRetry = { viewModel.loadLeaderboard() },
                onEntryClick = onNavigateToPlayerProfile,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
internal fun ProfileContent(
    player: Player,
    season: CurrentSeason? = null,
    onNavigateToProgress: () -> Unit,
    onNavigateToFriends: () -> Unit,
    onNavigateToShop: () -> Unit,
    onNavigateToEcosystem: () -> Unit,
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Profile hero card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = BoardBackground),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                PrimaryYellow.copy(alpha = 0.08f),
                                BoardBackground,
                                DarkBackground
                            )
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Avatar with ring
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(108.dp)
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(PrimaryYellow.copy(alpha = 0.25f), androidx.compose.ui.graphics.Color.Transparent)
                                    ),
                                    shape = CircleShape
                                )
                        )
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .border(2.dp, PrimaryYellow.copy(alpha = 0.6f), CircleShape)
                        ) {
                            PlayerAvatar(avatarUrl = player.avatarUrl, size = 100.dp)
                        }
                    }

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
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stats row 1
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatItem(label = "Рейтинг", value = "${player.rating}")
                        StatItem(label = "Победы", value = "${player.wins}")
                        StatItem(label = "Поражения", value = "${player.losses}")
                        StatItem(label = "Винрейт", value = "${player.winRate.toInt()}%")
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Subtle divider
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(1.dp)
                            .background(PrimaryYellow.copy(alpha = 0.15f))
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Stats row 2
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatItem(label = "Монеты", value = "${player.coins}")
                        StatItem(label = "Матчи", value = "${player.matchesPlayed}")
                        StatItem(label = "Карты", value = "${player.totalCards}")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Текущий сезон",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (season != null) {
            SeasonCard(season = season)
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BoardBackground),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Активный сезон не найден",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Разделы",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(8.dp))

        ProfileActionsSection(
            onNavigateToProgress = onNavigateToProgress,
            onNavigateToFriends = onNavigateToFriends,
            onNavigateToShop = onNavigateToShop,
            onNavigateToEcosystem = onNavigateToEcosystem
        )

        Spacer(modifier = Modifier.height(16.dp))

        var showLogoutConfirm by remember { mutableStateOf(false) }
        ProfileActionCard(
            icon = Icons.AutoMirrored.Filled.ExitToApp,
            label = "Выйти из аккаунта",
            onClick = { showLogoutConfirm = true }
        )

        if (showLogoutConfirm) {
            AlertDialog(
                onDismissRequest = { showLogoutConfirm = false },
                title = { Text("Выйти из аккаунта") },
                text = { Text("Вы уверены, что хотите выйти?") },
                confirmButton = {
                    TextButton(onClick = {
                        showLogoutConfirm = false
                        onLogout()
                    }) {
                        Text("Выйти", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutConfirm = false }) {
                        Text("Отмена", color = PrimaryYellow)
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}

private fun formatIsoDate(iso: String): String {
    val parts = iso.take(10).split("-")
    return if (parts.size == 3) "${parts[2]}.${parts[1]}.${parts[0]}" else iso.take(10)
}

@Composable
private fun SeasonCard(season: CurrentSeason) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BoardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(BoardBackground, DarkBackground)
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = PrimaryYellow,
                    modifier = Modifier.size(28.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = season.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryYellow
                    )
                    Text(
                        text = "${formatIsoDate(season.startsAt)} — ${formatIsoDate(season.endsAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (season.myPosition != null || season.mySeasonRating != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    season.myPosition?.let { pos ->
                        StatItem(label = "Место", value = "#$pos")
                    }
                    season.mySeasonRating?.let { rating ->
                        StatItem(label = "Сезонный рейтинг", value = "$rating")
                    }
                }
            }
            if (season.topPlayers.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Топ сезона",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                season.topPlayers.take(5).forEach { entry ->
                    SeasonLeaderRow(entry = entry)
                }
            }
        }
    }
}

@Composable
private fun SeasonLeaderRow(entry: SeasonLeaderboardEntry) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "#${entry.position}",
                style = MaterialTheme.typography.labelMedium,
                color = PrimaryYellow,
                modifier = Modifier.widthIn(min = 24.dp)
            )
            Text(
                text = entry.username,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = "${entry.seasonRating}",
            style = MaterialTheme.typography.bodyMedium,
            color = PrimaryYellow
        )
    }
}

private val SORT_BY_OPTIONS = listOf(
    "rating" to "Рейтинг",
    "wins" to "Победы",
    "losses" to "Поражения",
    "win_rate" to "Винрейт",
    "matches_played" to "Матчи",
    "level" to "Уровень",
    "coins" to "Монеты",
    "updated_at" to "Обновлено"
)

@Composable
private fun LeaderboardTab(
    state: UiState<List<LeaderboardEntry>>,
    viewModel: ProfileViewModel,
    onRetry: () -> Unit,
    onEntryClick: (LeaderboardEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val username by viewModel.leaderboardUsername.collectAsStateWithLifecycle()
    val minRating by viewModel.leaderboardMinRating.collectAsStateWithLifecycle()
    val maxRating by viewModel.leaderboardMaxRating.collectAsStateWithLifecycle()
    val sortBy by viewModel.leaderboardSortBy.collectAsStateWithLifecycle()
    val sortDir by viewModel.leaderboardSortDir.collectAsStateWithLifecycle()
    var filtersExpanded by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = filtersExpanded,
                    onClick = { filtersExpanded = !filtersExpanded },
                    label = { Text("Фильтры") },
                    leadingIcon = {
                        Icon(
                            imageVector = if (filtersExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterChip(
                        selected = sortDir == "desc",
                        onClick = { viewModel.setLeaderboardSortDir("desc") },
                        label = { Text("↓", maxLines = 1) }
                    )
                    FilterChip(
                        selected = sortDir == "asc",
                        onClick = { viewModel.setLeaderboardSortDir("asc") },
                        label = { Text("↑", maxLines = 1) }
                    )
                    androidx.compose.material3.TextButton(onClick = { viewModel.loadLeaderboard() }) {
                        Text("Применить")
                    }
                }
            }
            AnimatedVisibility(
                visible = filtersExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = username,
                        onValueChange = { viewModel.setLeaderboardUsername(it) },
                        label = { Text("Поиск по нику") },
                        modifier = Modifier.fillMaxWidth().heightIn(max = 56.dp),
                        singleLine = true
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = minRating?.toString() ?: "",
                            onValueChange = { viewModel.setLeaderboardMinRating(it.toIntOrNull()) },
                            label = { Text("Мин") },
                            modifier = Modifier.weight(1f).heightIn(max = 56.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        OutlinedTextField(
                            value = maxRating?.toString() ?: "",
                            onValueChange = { viewModel.setLeaderboardMaxRating(it.toIntOrNull()) },
                            label = { Text("Макс") },
                            modifier = Modifier.weight(1f).heightIn(max = 56.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }
                }
            }
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(SORT_BY_OPTIONS, key = { it.first }) { (value, label) ->
                    FilterChip(
                        selected = sortBy == value,
                        onClick = { viewModel.setLeaderboardSortBy(value) },
                        label = { Text(label, maxLines = 1) }
                    )
                }
            }
        }

        when (val s = state) {
            is UiState.Loading -> Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator()
            }
            is UiState.Error -> ErrorRetryView(
                message = s.message,
                onRetry = onRetry,
                modifier = Modifier.padding(24.dp)
            )
            is UiState.Success -> LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(s.data, key = { it.userId }) { entry ->
                    LeaderboardRow(
                        entry = entry,
                        onClick = { onEntryClick(entry) }
                    )
                }
            }
            is UiState.Empty -> Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Нет данных",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LeaderboardRow(
    entry: LeaderboardEntry,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BoardBackground)
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "#${entry.position}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PrimaryYellow,
                maxLines = 1,
                modifier = Modifier.widthIn(min = 48.dp)
            )
            PlayerAvatar(
                avatarUrl = entry.avatarUrl ?: "",
                size = 36.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.username,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${entry.rankTitle ?: ""} • ${entry.rating}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${entry.wins}W / ${entry.losses}L",
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = "${entry.winRate.toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = PrimaryYellow
                )
            }
        }
    }
}

@Composable
private fun ProfileActionsSection(
    onNavigateToProgress: () -> Unit,
    onNavigateToFriends: () -> Unit,
    onNavigateToShop: () -> Unit,
    onNavigateToEcosystem: () -> Unit
) {
    val actions = listOf(
        Triple(Icons.Default.EmojiEvents, "Прогресс и достижения", onNavigateToProgress),
        Triple(Icons.Default.Group, "Друзья", onNavigateToFriends),
        Triple(Icons.Default.ShoppingBag, "Магазин", onNavigateToShop),
        Triple(Icons.Default.Park, "Экосистема и награды", onNavigateToEcosystem)
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        actions.forEach { (icon, label, onClick) ->
            ProfileActionCard(icon = icon, label = label, onClick = onClick)
        }
    }
}

@Composable
private fun ProfileActionCard(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BoardBackground)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PrimaryYellow,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun StatItem(
    label: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = PrimaryYellow)
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(24.dp)
                .height(2.dp)
                .background(PrimaryYellow)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f))
    }
}
