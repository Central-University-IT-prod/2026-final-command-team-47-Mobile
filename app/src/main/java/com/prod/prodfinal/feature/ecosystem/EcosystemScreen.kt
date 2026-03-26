package com.prod.prodfinal.feature.ecosystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NaturePeople
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prod.prodfinal.core.design.theme.DarkBackground
import com.prod.prodfinal.core.design.theme.PrimaryYellow
import com.prod.prodfinal.core.ui.components.ErrorRetryView
import com.prod.prodfinal.core.ui.components.GameButton
import com.prod.prodfinal.core.ui.components.GameTopBar
import com.prod.prodfinal.core.ui.components.LoadingIndicator
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.domain.model.EcosystemTask

@Composable
fun EcosystemScreen(
    onNavigateBack: () -> Unit,
    viewModel: EcosystemViewModel = hiltViewModel()
) {
    val tasksState by viewModel.tasksState.collectAsStateWithLifecycle()
    val loadingTaskId by viewModel.loadingTaskId.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        topBar = { GameTopBar(title = "Экосистема и награды", onNavigateBack = onNavigateBack) },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0),
        containerColor = DarkBackground
    ) { paddingValues ->
        when (val state = tasksState) {
            is UiState.Loading -> LoadingIndicator(modifier = Modifier.padding(paddingValues))
            is UiState.Error -> ErrorRetryView(
                message = state.message,
                onRetry = { viewModel.loadTasks() },
                modifier = Modifier.padding(paddingValues)
            )
            is UiState.Empty -> Column(
                modifier = Modifier.padding(paddingValues).fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Нет доступных заданий", style = MaterialTheme.typography.bodyLarge)
            }
            is UiState.Success -> LazyColumn(
                modifier = Modifier.padding(paddingValues).fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.data, key = { it.id }) { task ->
                    EcosystemTaskCard(
                        task = task,
                        isLoading = loadingTaskId == task.id,
                        onClaim = { viewModel.claimTask(task.id) },
                        onSimulate = { viewModel.simulateTask(task.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EcosystemTaskCard(
    task: EcosystemTask,
    isLoading: Boolean,
    onClaim: () -> Unit,
    onSimulate: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(44.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = PrimaryYellow,
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Default.NaturePeople,
                            contentDescription = null,
                            tint = PrimaryYellow,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f).padding(start = 12.dp)
                ) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Прогресс: ${task.currentProgress}/${task.targetProgress}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Награда: ${task.rewardCoins} монет",
                    style = MaterialTheme.typography.bodySmall,
                    color = PrimaryYellow
                )
            }
            LinearProgressIndicator(
                progress = { (task.currentProgress.toFloat() / task.targetProgress.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                color = PrimaryYellow,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (task.canClaim) {
                    GameButton(
                        text = if (isLoading) "Загрузка..." else "Получить награду",
                        onClick = onClaim,
                        modifier = Modifier.weight(1f),
                        enabled = !isLoading
                    )
                }
                if (!task.isClaimed && task.currentProgress < task.targetProgress) {
                    GameButton(
                        text = "Симулировать",
                        onClick = onSimulate,
                        modifier = Modifier.weight(1f),
                        enabled = !isLoading
                    )
                }
                if (task.isClaimed) {
                    Text(
                        text = "Получено",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
