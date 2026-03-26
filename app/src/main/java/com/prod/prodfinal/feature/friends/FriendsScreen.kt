package com.prod.prodfinal.feature.friends

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import com.prod.prodfinal.core.design.theme.DarkBackground
import com.prod.prodfinal.core.design.theme.EnemyRed
import com.prod.prodfinal.core.design.theme.PrimaryYellow
import com.prod.prodfinal.core.design.theme.Success
import com.prod.prodfinal.core.ui.components.ErrorRetryView
import com.prod.prodfinal.core.ui.components.GameTopBar
import com.prod.prodfinal.core.ui.components.LoadingIndicator
import com.prod.prodfinal.core.ui.components.PlayerAvatar
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.domain.model.Friend
import com.prod.prodfinal.domain.model.FriendRequest
import com.prod.prodfinal.domain.model.FriendRequestDirection
import com.prod.prodfinal.domain.model.FriendStatus

@Composable
fun FriendsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToFriendProfile: (String) -> Unit = {},
    onNavigateToFriendlyMatch: (String) -> Unit = {},
    viewModel: FriendsViewModel = hiltViewModel()
) {
    val friendsState by viewModel.friendsState.collectAsStateWithLifecycle()
    val outgoingRequests by viewModel.outgoingRequests.collectAsStateWithLifecycle()
    val incomingRequests by viewModel.incomingRequests.collectAsStateWithLifecycle()
    val showAddDialog by viewModel.showAddDialog.collectAsStateWithLifecycle()
    val isAdding by viewModel.isAdding.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(5000)
            viewModel.loadFriendRequests()
        }
    }

    Scaffold(
        topBar = { GameTopBar(title = "Друзья", onNavigateBack = onNavigateBack) },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0),
        containerColor = DarkBackground,
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.showAddDialog() }) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Добавить друга")
            }
        }
    ) { paddingValues ->
        when (val state = friendsState) {
            is UiState.Loading -> LoadingIndicator(modifier = Modifier.padding(paddingValues))
            is UiState.Error -> ErrorRetryView(
                message = state.message,
                onRetry = {
                    viewModel.loadFriends()
                    viewModel.loadFriendRequests()
                },
                modifier = Modifier.padding(paddingValues)
            )
            is UiState.Empty -> {
                val hasRequests = incomingRequests.isNotEmpty() || outgoingRequests.isNotEmpty()
                if (hasRequests) {
                    LazyColumn(
                        modifier = Modifier
                            .padding(paddingValues)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FriendsRequestSections(
                            incomingRequests = incomingRequests,
                            outgoingRequests = outgoingRequests,
                            friends = emptyList(),
                            onAcceptRequest = { viewModel.acceptFriendRequest(it) },
                            onRejectRequest = { viewModel.rejectFriendRequest(it) },
                            onRemoveFriend = { viewModel.removeFriend(it) },
                            onViewFriendProfile = onNavigateToFriendProfile,
                            onChallengeFriend = onNavigateToFriendlyMatch
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .padding(paddingValues)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = null,
                            modifier = Modifier.size(72.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "У вас пока нет друзей",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { viewModel.showAddDialog() }) {
                            Text("Добавить друга")
                        }
                    }
                }
            }
            is UiState.Success -> LazyColumn(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FriendsRequestSections(
                    incomingRequests = incomingRequests,
                    outgoingRequests = outgoingRequests,
                    friends = state.data,
                    onAcceptRequest = { viewModel.acceptFriendRequest(it) },
                    onRejectRequest = { viewModel.rejectFriendRequest(it) },
                    onRemoveFriend = { viewModel.removeFriend(it) },
                    onViewFriendProfile = onNavigateToFriendProfile,
                    onChallengeFriend = onNavigateToFriendlyMatch
                )
            }
        }
    }

    if (showAddDialog) {
        AddFriendDialog(
            isAdding = isAdding,
            onDismiss = { viewModel.dismissAddDialog() },
            onAdd = { username -> viewModel.addFriend(username) }
        )
    }
}

private fun LazyListScope.FriendsRequestSections(
    incomingRequests: List<FriendRequest>,
    outgoingRequests: List<FriendRequest>,
    friends: List<Friend>,
    onAcceptRequest: (String) -> Unit,
    onRejectRequest: (String) -> Unit,
    onRemoveFriend: (String) -> Unit,
    onViewFriendProfile: (String) -> Unit,
    onChallengeFriend: (String) -> Unit
) {
    if (incomingRequests.isNotEmpty()) {
        item {
            SectionHeader(
                title = "Входящие заявки",
                icon = Icons.Default.Person,
                tint = Success
            )
        }
        items(incomingRequests, key = { it.requesterId }) { request ->
            FriendRequestCard(
                request = request,
                direction = FriendRequestDirection.INCOMING,
                onAccept = { onAcceptRequest(request.requesterId) },
                onReject = { onRejectRequest(request.requesterId) }
            )
        }
    }
    if (outgoingRequests.isNotEmpty()) {
        item {
            SectionHeader(
                title = "Исходящие заявки",
                icon = Icons.AutoMirrored.Filled.Send,
                tint = PrimaryYellow
            )
        }
        items(outgoingRequests, key = { it.requesterId }) { request ->
            FriendRequestCard(
                request = request,
                direction = FriendRequestDirection.OUTGOING,
                onAccept = null,
                onReject = null
            )
        }
    }
    if (friends.isNotEmpty()) {
        item {
            SectionHeader(
                title = "Друзья",
                icon = Icons.Default.Group,
                tint = PrimaryYellow
            )
        }
        items(friends, key = { it.id }) { friend ->
            FriendCard(
                friend = friend,
                onViewProfile = { onViewFriendProfile(friend.userId) },
                onChallenge = { onChallengeFriend(friend.userId) },
                onRemove = { onRemoveFriend(friend.userId) }
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String, icon: ImageVector, tint: Color) {
    Row(
        modifier = Modifier.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = tint,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun FriendRequestCard(
    request: FriendRequest,
    direction: FriendRequestDirection,
    onAccept: (() -> Unit)?,
    onReject: (() -> Unit)?
) {
    val borderColor = when (direction) {
        FriendRequestDirection.INCOMING -> Success
        FriendRequestDirection.OUTGOING -> PrimaryYellow
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlayerAvatar(
                avatarUrl = request.avatarUrl,
                size = 48.dp,
                modifier = Modifier.padding(end = 12.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = request.username,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = when (request.direction) {
                            FriendRequestDirection.INCOMING -> "Ожидает ответа"
                            FriendRequestDirection.OUTGOING -> "Ожидает ответа"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (direction == FriendRequestDirection.INCOMING && onAccept != null && onReject != null) {
                IconButton(onClick = onAccept) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Принять",
                        tint = Success
                    )
                }
                IconButton(onClick = onReject) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Отклонить",
                        tint = EnemyRed
                    )
                }
            }
        }
    }
}

@Composable
private fun FriendCard(
    friend: Friend,
    onViewProfile: () -> Unit,
    onChallenge: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, PrimaryYellow.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onViewProfile),
                verticalAlignment = Alignment.CenterVertically
            ) {
            PlayerAvatar(
                avatarUrl = friend.avatarUrl,
                size = 48.dp,
                modifier = Modifier.padding(end = 12.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = friend.username,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    val (dotColor, statusLabel) = when (friend.status) {
                        FriendStatus.ONLINE -> Success to "В сети"
                        FriendStatus.OFFLINE -> MaterialTheme.colorScheme.onSurfaceVariant to "Не в сети"
                        FriendStatus.IN_GAME -> PrimaryYellow to "В игре"
                    }
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(dotColor, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = dotColor
                    )
                }
            }
            }
            OutlinedButton(
                onClick = onChallenge,
                modifier = Modifier.padding(end = 4.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text("Сразиться", style = MaterialTheme.typography.labelMedium)
            }
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Удалить друга",
                    tint = EnemyRed
                )
            }
        }
    }
}

@Composable
private fun AddFriendDialog(
    isAdding: Boolean,
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit
) {
    var username by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isAdding) onDismiss() },
        title = { Text("Добавить друга") },
        text = {
            Column {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Имя пользователя") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isAdding
                )
                if (isAdding) {
                    Row(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Отправка запроса...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (username.isNotBlank()) onAdd(username.trim()) },
                enabled = username.isNotBlank() && !isAdding
            ) {
                Text("Добавить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isAdding) { Text("Отмена") }
        }
    )
}
