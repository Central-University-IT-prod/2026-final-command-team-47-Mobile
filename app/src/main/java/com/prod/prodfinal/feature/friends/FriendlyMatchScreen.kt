package com.prod.prodfinal.feature.friends

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prod.prodfinal.core.design.theme.PrimaryYellow
import com.prod.prodfinal.core.ui.components.GameButton
import com.prod.prodfinal.core.ui.components.GameTopBar
import com.prod.prodfinal.core.ui.components.PlayerAvatar
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.domain.model.MatchMode
import kotlinx.coroutines.launch

@Composable
fun FriendlyMatchScreen(
    onNavigateBack: () -> Unit,
    onNavigateToMatch: () -> Unit = {},
    viewModel: FriendlyMatchViewModel = hiltViewModel()
) {
    val friend by viewModel.friendState.collectAsStateWithLifecycle()
    val isStarting by viewModel.isStarting.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.navigateToMatch.collect { onNavigateToMatch() }
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = { GameTopBar(title = "Игра с другом", onNavigateBack = onNavigateBack) },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (val state = friend) {
                is UiState.Success -> {
                    val f = state.data
                    PlayerAvatar(
                        avatarUrl = f.avatarUrl,
                        size = 80.dp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = f.username,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                else -> {
                    Text(
                        text = "Соперник",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            GameButton(
                text = if (isStarting) "Поиск матча..." else "Начать матч",
                onClick = { viewModel.startMatch() },
                enabled = !isStarting
            )
        }
    }
}
