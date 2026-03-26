package com.prod.prodfinal.debug

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.hilt.navigation.compose.hiltViewModel
import com.prod.prodfinal.core.ui.components.CardArtwork
import com.prod.prodfinal.core.design.theme.CardGradientCommonStart
import com.prod.prodfinal.core.design.theme.CardGradientEpicStart
import com.prod.prodfinal.core.design.theme.CardGradientLegendaryStart
import com.prod.prodfinal.core.design.theme.CardGradientRareStart
import com.prod.prodfinal.core.design.theme.PrimaryYellow
import com.prod.prodfinal.core.design.theme.Success
import com.prod.prodfinal.core.design.theme.TextPrimary
import com.prod.prodfinal.core.design.theme.TextSecondary
import com.prod.prodfinal.core.ui.components.ErrorRetryView
import com.prod.prodfinal.core.ui.components.GameTopBar
import com.prod.prodfinal.core.ui.components.LoadingIndicator
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.data.api.dto.shop.AdminBoosterResponseDto
import com.prod.prodfinal.data.api.dto.shop.AdminEcosystemTaskResponseDto
import com.prod.prodfinal.data.api.dto.shop.DropPoolEntryRequestDto
import com.prod.prodfinal.data.api.dto.shop.DropPoolEntryResponseDto
import com.prod.prodfinal.domain.model.BoosterPack
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import com.prod.prodfinal.domain.model.EcosystemTask

@Composable
fun AdminPanelScreen(
    onNavigateBack: () -> Unit,
    viewModel: AdminPanelViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { GameTopBar(title = "Панель администратора", onNavigateBack = onNavigateBack) },
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0)
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader("Карты")
                    OutlinedButton(onClick = { viewModel.showCreateCardDialog() }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Создать карту")
                    }
                }
            }

            when (val state = uiState.cardsState) {
                is UiState.Loading -> item { LoadingIndicator() }
                is UiState.Error -> item {
                    ErrorRetryView(message = state.message, onRetry = { viewModel.loadAll() })
                }
                is UiState.Empty -> item {
                    Text("Нет карт", style = MaterialTheme.typography.bodyMedium)
                }
                is UiState.Success -> items(state.data, key = { it.id }) { card ->
                    CardEditorRow(
                        card = card,
                        onSave = { top, bottom, left, right, reason ->
                            viewModel.updateCard(card.id, top, bottom, left, right, reason)
                        },
                        onUnlock = { viewModel.unlockCard(card.id) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
                Column(modifier = Modifier.fillMaxWidth()) {
                    SectionHeader("Редактирование магазина")
                    OutlinedButton(onClick = { viewModel.showCreateBoosterDialog() }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Добавить бустер")
                    }
                }
                Text(
                    text = "Бустеры магазина. Редактирование требует авторизации (Bearer JWT).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            if (uiState.adminBoosters.isNotEmpty()) {
                items(uiState.adminBoosters, key = { it.id }) { booster ->
                    AdminBoosterRow(
                        booster = booster,
                        onEdit = { viewModel.showEditBoosterDialog(booster) },
                        onEditPool = { viewModel.showDropPoolDialog(booster) }
                    )
                }
            } else {
                items(uiState.storefrontBoosters, key = { it.id }) { pack ->
                    BoosterPackRow(pack = pack)
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader("Задания")
                    OutlinedButton(onClick = { viewModel.showCreateTaskDialog() }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Добавить задание")
                    }
                }
                Text(
                    text = "Задания экосистемы. Редактирование требует авторизации (Bearer JWT).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            if (uiState.adminTasks.isNotEmpty()) {
                items(uiState.adminTasks, key = { it.id }) { task ->
                    AdminTaskRow(
                        task = task,
                        onEdit = { viewModel.showEditTaskDialog(task) }
                    )
                }
            } else {
                items(uiState.ecosystemTasks, key = { it.id }) { task ->
                    EcosystemTaskRow(task = task)
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeader("Сезон")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { viewModel.showSeasonDialog() }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Создать/обновить сезон")
                    }
                    OutlinedButton(onClick = { viewModel.showRolloverDialog() }) {
                        Text("Rollover сезона")
                    }
                }
                Text(
                    text = "Сезон (8085). Требуется Bearer JWT (авторизованный пользователь).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (uiState.showCreateCardDialog) {
        CreateCardDialog(
            onDismiss = { viewModel.dismissCreateCardDialog() },
            onCreate = { id, name, rarity, top, bottom, left, right, artworkUrl ->
                viewModel.createCard(id, name, rarity, top, bottom, left, right, artworkUrl)
            }
        )
    }

    if (uiState.showBoosterDialog) {
        BoosterDialog(
            editing = uiState.editingBooster,
            errorMessage = uiState.boosterErrorMessage,
            onDismiss = { viewModel.dismissBoosterDialog() },
            onNext = { name, description, priceCoins, cardsPerPack, guaranteedCards, enabled, displayOrder ->
                viewModel.proceedToDropPool(
                    BoosterDraft(name, description, priceCoins, cardsPerPack, guaranteedCards, enabled, displayOrder)
                )
            },
            onSave = { id, name, description, priceCoins, cardsPerPack, guaranteedCards, enabled, displayOrder ->
                viewModel.upsertBooster(id!!, name, description, priceCoins, cardsPerPack, guaranteedCards, enabled, displayOrder)
            }
        )
    }

    if (uiState.showTaskDialog) {
        TaskDialog(
            editing = uiState.editingTask,
            onDismiss = { viewModel.dismissTaskDialog() },
            onSave = { id, title, description, actionLabel, rewardCoins, targetProgress, simulationProgressStep, enabled, displayOrder ->
                viewModel.upsertTask(id?.takeIf { it.isNotBlank() }, title, description, actionLabel, rewardCoins, targetProgress, simulationProgressStep, enabled, displayOrder)
            }
        )
    }

    if (uiState.showSeasonDialog) {
        SeasonDialog(
            errorMessage = uiState.seasonErrorMessage,
            onDismiss = { viewModel.dismissSeasonDialog() },
            onSave = { name, startsAt, endsAt -> viewModel.upsertSeason(name, startsAt, endsAt) }
        )
    }

    if (uiState.showRolloverDialog) {
        RolloverDialog(
            errorMessage = uiState.seasonErrorMessage,
            onDismiss = { viewModel.dismissRolloverDialog() },
            onSave = { name, startsAt, endsAt -> viewModel.rolloverSeason(name, startsAt, endsAt) }
        )
    }

    if (uiState.showDropPoolDialog && (uiState.dropPoolBooster != null || uiState.dropPoolDraft != null)) {
        val cards = (uiState.cardsState as? UiState.Success)?.data ?: emptyList()
        val boosterName = uiState.dropPoolBooster?.name ?: uiState.dropPoolDraft?.name ?: ""
        val guaranteedCards = uiState.dropPoolBooster?.guaranteedCards ?: uiState.dropPoolDraft?.guaranteedCards ?: 0
        DropPoolDialog(
            boosterName = boosterName,
            guaranteedCards = guaranteedCards,
            entries = uiState.dropPoolEntries,
            catalogCards = cards,
            saveState = uiState.dropPoolSaveState,
            onDismiss = { viewModel.dismissDropPoolDialog() },
            onSave = { viewModel.saveDropPool(it) }
        )
    }
}

@Composable
private fun CreateCardDialog(
    onDismiss: () -> Unit,
    onCreate: (id: String, name: String, rarity: CardRarity, top: Int, bottom: Int, left: Int, right: Int, artworkUrl: String?) -> Unit
) {
    var id by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var rarity by remember { mutableStateOf(CardRarity.COMMON) }
    var top by remember { mutableStateOf("5") }
    var bottom by remember { mutableStateOf("5") }
    var left by remember { mutableStateOf("5") }
    var right by remember { mutableStateOf("5") }
    var artworkUrl by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Создать карту") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = id,
                    onValueChange = { id = it },
                    label = { Text("ID (обязательно)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Название") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Редкость:", style = MaterialTheme.typography.labelMedium)
                    CardRarity.entries.forEach { r ->
                        val selected = rarity == r
                        TextButton(
                            onClick = { rarity = r },
                            colors = if (selected) ButtonDefaults.textButtonColors(
                                contentColor = PrimaryYellow
                            ) else ButtonDefaults.textButtonColors()
                        ) {
                            Text(r.displayName, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatField("↑ Верх", top, { top = it }, Modifier.weight(1f))
                    StatField("↓ Низ", bottom, { bottom = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatField("← Лево", left, { left = it }, Modifier.weight(1f))
                    StatField("→ Право", right, { right = it }, Modifier.weight(1f))
                }
                OutlinedTextField(
                    value = artworkUrl,
                    onValueChange = { artworkUrl = it },
                    label = { Text("URL арта (опционально)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (id.isNotBlank() && name.isNotBlank()) {
                    val t = top.toIntOrNull()?.coerceIn(1, 10) ?: 5
                    val b = bottom.toIntOrNull()?.coerceIn(1, 10) ?: 5
                    val l = left.toIntOrNull()?.coerceIn(1, 10) ?: 5
                    val r = right.toIntOrNull()?.coerceIn(1, 10) ?: 5
                    onCreate(id.trim(), name.trim(), rarity, t, b, l, r, artworkUrl.takeIf { it.isNotBlank() })
                }
            }) { Text("Создать") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = PrimaryYellow,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}

@Composable
private fun CardEditorRow(
    card: Card,
    onSave: (top: Int, bottom: Int, left: Int, right: Int, reason: String) -> Unit,
    onUnlock: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardArtwork(
                artworkUrl = card.artworkUrl,
                cardName = card.name,
                rarity = card.rarity,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop,
                shape = CircleShape,
                compact = true
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = card.name,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!card.isLocked) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Разблокирована",
                            tint = Success,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "↑${card.top}  ↓${card.bottom}  ←${card.left}  →${card.right}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (card.isLocked) {
                IconButton(
                    onClick = onUnlock,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LockOpen,
                        contentDescription = "Разблокировать карту ${card.name}",
                        tint = PrimaryYellow,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            IconButton(
                onClick = { showDialog = true },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Изменить карту ${card.name}",
                    tint = PrimaryYellow,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }

    if (showDialog) {
        CardEditDialog(
            card = card,
            onDismiss = { showDialog = false },
            onSave = { top, bottom, left, right, reason ->
                onSave(top, bottom, left, right, reason)
                showDialog = false
            }
        )
    }
}

@Composable
private fun DropPoolDialog(
    boosterName: String,
    guaranteedCards: Int,
    entries: List<DropPoolEntryResponseDto>,
    catalogCards: List<Card>,
    saveState: UiState<Unit>,
    onDismiss: () -> Unit,
    onSave: (List<DropPoolEntryRequestDto>) -> Unit
) {
    data class EntryRow(val cardId: String, val cardName: String, val poolType: String, val weight: Int, val enabled: Boolean)

    var localEntries by remember(boosterName) { mutableStateOf(emptyList<EntryRow>()) }
    LaunchedEffect(entries) {
        if (entries.isNotEmpty() && localEntries.isEmpty()) {
            localEntries = entries.map { e ->
                EntryRow(e.cardId, e.cardName, e.poolType, e.weight, e.enabled)
            }
        }
    }
    var selectedCard by remember { mutableStateOf<Card?>(null) }
    var selectedPoolType by remember { mutableStateOf("STANDARD") }
    var addWeight by remember { mutableStateOf("1") }
    var expandedCard by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Пул карт: $boosterName") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 500.dp)
                    .widthIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Добавить карту", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = selectedCard?.name ?: "Выберите карту",
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedCard = true },
                            label = { Text("Карта") },
                            trailingIcon = {
                                IconButton(onClick = { expandedCard = true }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Открыть")
                                }
                            }
                        )
                        DropdownMenu(
                            expanded = expandedCard,
                            onDismissRequest = { expandedCard = false },
                            modifier = Modifier.heightIn(max = 300.dp)
                        ) {
                            catalogCards.forEach { card ->
                                DropdownMenuItem(
                                    text = { Text("${card.name} (${card.id})", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    onClick = {
                                        selectedCard = card
                                        expandedCard = false
                                    }
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Тип:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    listOf("STANDARD" to "Станд.", "GUARANTEED" to "Гарант.").forEach { (type, label) ->
                        FilterChip(
                            selected = selectedPoolType == type,
                            onClick = { selectedPoolType = type },
                            label = { Text(label, maxLines = 1) }
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    OutlinedTextField(
                        value = addWeight,
                        onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 3) addWeight = it },
                        label = { Text("Вес") },
                        modifier = Modifier.width(80.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                FilledTonalButton(
                    onClick = {
                        val card = selectedCard
                        if (card != null) {
                            val w = addWeight.toIntOrNull()?.coerceIn(1, 999) ?: 1
                            localEntries = localEntries + EntryRow(card.id, card.name, selectedPoolType, w, true)
                            addWeight = "1"
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Добавить")
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                if (localEntries.isEmpty()) {
                    Text("Добавьте несколько карт перед сохранением", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Text("Записи в пуле (${localEntries.size})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                localEntries.forEachIndexed { index, entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.cardName, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${entry.cardId} • ${if (entry.poolType == "GUARANTEED") "Гарант." else "Станд."} • вес ${entry.weight}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        IconButton(
                            onClick = { localEntries = localEntries.filterIndexed { i, _ -> i != index } },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                validationError?.let { msg ->
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                if (saveState is UiState.Error) {
                    Text(saveState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    validationError = null
                    val toSave = localEntries.toList()
                    if (toSave.isEmpty()) return@TextButton
                    if (toSave.none { it.poolType == "STANDARD" }) {
                        validationError = "Добавьте хотя бы одну карту в пул «Станд.» — стандартный пул не может быть пустым"
                        return@TextButton
                    }
                    if (guaranteedCards > 0 && toSave.none { it.poolType == "GUARANTEED" }) {
                        validationError = "Бустер с гарантированными картами должен содержать хотя бы одну карту в пуле «Гарант.»"
                        return@TextButton
                    }
                    onSave(
                        toSave.map { e ->
                            DropPoolEntryRequestDto(
                                cardId = e.cardId,
                                poolType = e.poolType,
                                weight = e.weight,
                                enabled = e.enabled
                            )
                        }
                    )
                }
            ) {
                if (saveState is UiState.Loading) {
                    LoadingIndicator()
                } else {
                    Text("Сохранить")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

private fun millisToIsoStart(millis: Long): String {
    val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
    return "${date}T00:00:00Z"
}

private fun millisToIsoEnd(millis: Long): String {
    val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
    return "${date}T23:59:59Z"
}

private fun formatDateForDisplay(millis: Long): String {
    val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
    return date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeasonDialog(
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSave: (name: String, startsAt: String, endsAt: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var startMillis by remember { mutableStateOf<Long?>(null) }
    var endMillis by remember { mutableStateOf<Long?>(null) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    if (showStartPicker) {
        val state = androidx.compose.material3.rememberDatePickerState(
            initialSelectedDateMillis = startMillis ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { startMillis = it }
                    showStartPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showStartPicker = false }) { Text("Отмена") } }
        ) {
            DatePicker(state = state)
        }
    }
    if (showEndPicker) {
        val state = androidx.compose.material3.rememberDatePickerState(
            initialSelectedDateMillis = endMillis ?: (System.currentTimeMillis() + 30L * 86400000)
        )
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { endMillis = it }
                    showEndPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showEndPicker = false }) { Text("Отмена") } }
        ) {
            DatePicker(state = state)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Создать/обновить сезон") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (errorMessage != null) {
                    Text(errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Название") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Сезон 1") }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = startMillis?.let { formatDateForDisplay(it) } ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Начало") },
                        modifier = Modifier.weight(1f).clickable { showStartPicker = true },
                        trailingIcon = {
                            IconButton(onClick = { showStartPicker = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Выбрать дату")
                            }
                        }
                    )
                    OutlinedTextField(
                        value = endMillis?.let { formatDateForDisplay(it) } ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Конец") },
                        modifier = Modifier.weight(1f).clickable { showEndPicker = true },
                        trailingIcon = {
                            IconButton(onClick = { showEndPicker = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Выбрать дату")
                            }
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val start = startMillis
                val end = endMillis
                if (name.isNotBlank() && start != null && end != null) {
                    onSave(name.trim(), millisToIsoStart(start), millisToIsoEnd(end))
                }
            }) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RolloverDialog(
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSave: (name: String, startsAt: String, endsAt: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var startMillis by remember { mutableStateOf<Long?>(null) }
    var endMillis by remember { mutableStateOf<Long?>(null) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    if (showStartPicker) {
        val state = androidx.compose.material3.rememberDatePickerState(
            initialSelectedDateMillis = startMillis ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { startMillis = it }
                    showStartPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showStartPicker = false }) { Text("Отмена") } }
        ) {
            DatePicker(state = state)
        }
    }
    if (showEndPicker) {
        val state = androidx.compose.material3.rememberDatePickerState(
            initialSelectedDateMillis = endMillis ?: (System.currentTimeMillis() + 30L * 86400000)
        )
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { endMillis = it }
                    showEndPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showEndPicker = false }) { Text("Отмена") } }
        ) {
            DatePicker(state = state)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rollover сезона") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Завершит текущий сезон и откроет новый с reset рейтинга.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (errorMessage != null) {
                    Text(errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Название нового сезона") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Сезон 2") }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = startMillis?.let { formatDateForDisplay(it) } ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Начало") },
                        modifier = Modifier.weight(1f).clickable { showStartPicker = true },
                        trailingIcon = {
                            IconButton(onClick = { showStartPicker = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Выбрать дату")
                            }
                        }
                    )
                    OutlinedTextField(
                        value = endMillis?.let { formatDateForDisplay(it) } ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Конец") },
                        modifier = Modifier.weight(1f).clickable { showEndPicker = true },
                        trailingIcon = {
                            IconButton(onClick = { showEndPicker = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Выбрать дату")
                            }
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val start = startMillis
                val end = endMillis
                if (name.isNotBlank() && start != null && end != null) {
                    onSave(name.trim(), millisToIsoStart(start), millisToIsoEnd(end))
                }
            }) { Text("Выполнить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

private fun rarityColor(rarity: CardRarity): Color = when (rarity) {
    CardRarity.COMMON -> CardGradientCommonStart
    CardRarity.RARE -> CardGradientRareStart
    CardRarity.EPIC -> CardGradientEpicStart
    CardRarity.LEGENDARY -> CardGradientLegendaryStart
}

@Composable
private fun CardEditDialog(
    card: Card,
    onDismiss: () -> Unit,
    onSave: (top: Int, bottom: Int, left: Int, right: Int, reason: String) -> Unit
) {
    var top by remember { mutableStateOf(card.top.toString()) }
    var bottom by remember { mutableStateOf(card.bottom.toString()) }
    var left by remember { mutableStateOf(card.left.toString()) }
    var right by remember { mutableStateOf(card.right.toString()) }
    var reason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(card.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatField("↑ Верх", top, { top = it }, Modifier.weight(1f))
                    StatField("↓ Низ", bottom, { bottom = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatField("← Лево", left, { left = it }, Modifier.weight(1f))
                    StatField("→ Право", right, { right = it }, Modifier.weight(1f))
                }
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Причина изменения (обязательно)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val t = top.toIntOrNull()?.coerceIn(1, 10) ?: card.top
                val b = bottom.toIntOrNull()?.coerceIn(1, 10) ?: card.bottom
                val l = left.toIntOrNull()?.coerceIn(1, 10) ?: card.left
                val r = right.toIntOrNull()?.coerceIn(1, 10) ?: card.right
                if (reason.isNotBlank()) onSave(t, b, l, r, reason.trim())
            }) { Text("Сохранить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

@Composable
private fun StatField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { if (it.length <= 2) onValueChange(it) },
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = modifier
    )
}

@Composable
private fun BoosterDialog(
    editing: AdminBoosterResponseDto?,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onNext: (name: String, description: String?, priceCoins: Int, cardsPerPack: Int, guaranteedCards: Int, enabled: Boolean, displayOrder: Int) -> Unit,
    onSave: (id: String, name: String, description: String?, priceCoins: Int, cardsPerPack: Int, guaranteedCards: Int, enabled: Boolean, displayOrder: Int) -> Unit
) {
    var id by remember(editing) { mutableStateOf(editing?.id ?: "") }
    var name by remember { mutableStateOf(editing?.name ?: "") }
    var description by remember { mutableStateOf(editing?.description ?: "") }
    var priceCoins by remember { mutableStateOf(editing?.priceCoins?.toString() ?: "100") }
    var cardsPerPack by remember { mutableStateOf(editing?.cardsPerPack?.toString() ?: "5") }
    var guaranteedCards by remember { mutableStateOf(editing?.guaranteedCards?.toString() ?: "0") }
    var enabled by remember { mutableStateOf(editing?.enabled ?: true) }
    var displayOrder by remember { mutableStateOf(editing?.displayOrder?.toString() ?: "0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editing != null) "Редактировать бустер" else "Добавить бустер") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                OutlinedTextField(
                    value = id,
                    onValueChange = { id = it },
                    label = { Text(if (editing != null) "ID (для редактирования)" else "ID (опционально — только для редактирования существующего)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = editing == null,
                    placeholder = { if (editing == null) Text("Оставьте пустым для создания нового") }
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Название") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Описание (опционально)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = priceCoins,
                    onValueChange = { priceCoins = it },
                    label = { Text("Цена (монеты)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = cardsPerPack,
                    onValueChange = { cardsPerPack = it },
                    label = { Text("Карт в пачке") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = guaranteedCards,
                    onValueChange = { guaranteedCards = it },
                    label = { Text("Гарантированных карт") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = displayOrder,
                    onValueChange = { displayOrder = it },
                    label = { Text("Порядок отображения") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Включен", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val price = priceCoins.toIntOrNull()?.coerceAtLeast(0) ?: 100
                val cards = cardsPerPack.toIntOrNull()?.coerceIn(1, 20) ?: 5
                val guar = guaranteedCards.toIntOrNull()?.coerceIn(0, cards) ?: 0
                val order = displayOrder.toIntOrNull()?.coerceAtLeast(0) ?: 0
                if (name.isNotBlank()) {
                    if (editing != null) {
                        onSave(editing.id, name.trim(), description.takeIf { it.isNotBlank() }, price, cards, guar, enabled, order)
                    } else {
                        onNext(name.trim(), description.takeIf { it.isNotBlank() }, price, cards, guar, enabled, order)
                    }
                }
            }) { Text(if (editing != null) "Сохранить" else "Далее") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

@Composable
private fun TaskDialog(
    editing: AdminEcosystemTaskResponseDto?,
    onDismiss: () -> Unit,
    onSave: (id: String?, title: String, description: String?, actionLabel: String, rewardCoins: Int, targetProgress: Int, simulationProgressStep: Int, enabled: Boolean, displayOrder: Int) -> Unit
) {
    var id by remember(editing) { mutableStateOf(editing?.id ?: "") }
    var title by remember { mutableStateOf(editing?.title ?: "") }
    var description by remember { mutableStateOf(editing?.description ?: "") }
    var actionLabel by remember { mutableStateOf(editing?.actionLabel ?: "") }
    var rewardCoins by remember { mutableStateOf(editing?.rewardCoins?.toString() ?: "50") }
    var targetProgress by remember { mutableStateOf(editing?.targetProgress?.toString() ?: "5") }
    var simulationProgressStep by remember { mutableStateOf(editing?.simulationProgressStep?.toString() ?: "1") }
    var enabled by remember { mutableStateOf(editing?.enabled ?: true) }
    var displayOrder by remember { mutableStateOf(editing?.displayOrder?.toString() ?: "0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editing != null) "Редактировать задание" else "Добавить задание") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = id,
                    onValueChange = { id = it },
                    label = { Text(if (editing != null) "ID (для редактирования)" else "ID (опционально — только для редактирования существующего)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = editing == null,
                    placeholder = { if (editing == null) Text("Оставьте пустым для создания нового") }
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Заголовок") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Описание (опционально)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = actionLabel,
                    onValueChange = { actionLabel = it },
                    label = { Text("Метка действия") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = rewardCoins,
                    onValueChange = { rewardCoins = it },
                    label = { Text("Награда (монеты)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = targetProgress,
                    onValueChange = { targetProgress = it },
                    label = { Text("Целевой прогресс") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = simulationProgressStep,
                    onValueChange = { simulationProgressStep = it },
                    label = { Text("Шаг симуляции прогресса") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = displayOrder,
                    onValueChange = { displayOrder = it },
                    label = { Text("Порядок отображения") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Включено", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val reward = rewardCoins.toIntOrNull()?.coerceAtLeast(1) ?: 50
                val target = targetProgress.toIntOrNull()?.coerceAtLeast(1) ?: 5
                val step = simulationProgressStep.toIntOrNull()?.coerceAtLeast(1) ?: 1
                val order = displayOrder.toIntOrNull()?.coerceAtLeast(0) ?: 0
                if (title.isNotBlank() && actionLabel.isNotBlank()) {
                    onSave(if (editing != null) editing.id else id.takeIf { it.isNotBlank() }?.trim(), title.trim(), description.takeIf { it.isNotBlank() }, actionLabel.trim(), reward, target, step, enabled, order)
                }
            }) { Text("Сохранить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

@Composable
private fun BoosterPackRow(pack: BoosterPack) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = pack.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "ID: ${pack.id}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Text(
                    text = "${pack.price} монет",
                    style = MaterialTheme.typography.labelMedium,
                    color = PrimaryYellow
                )
            }
        }
    }
}

@Composable
private fun AdminBoosterRow(
    booster: AdminBoosterResponseDto,
    onEdit: () -> Unit,
    onEditPool: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = booster.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "ID: ${booster.id}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Text(
                    text = "${booster.priceCoins} монет • ${booster.cardsPerPack} карт • ${booster.guaranteedCards} гарант. • ${booster.dropEntries} в пуле",
                    style = MaterialTheme.typography.labelMedium,
                    color = PrimaryYellow
                )
                if (!booster.enabled) {
                    Text(text = "Отключен", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
            }
            TextButton(onClick = onEditPool) {
                Text("Пул карт", style = MaterialTheme.typography.labelSmall)
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Default.Edit, contentDescription = "Редактировать", tint = PrimaryYellow, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun AdminTaskRow(
    task: AdminEcosystemTaskResponseDto,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = task.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "ID: ${task.id}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Text(
                    text = task.description ?: "",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Награда: ${task.rewardCoins} монет • Цель: ${task.targetProgress}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                if (!task.enabled) {
                    Text(text = "Отключено", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Default.Edit, contentDescription = "Редактировать", tint = PrimaryYellow, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun EcosystemTaskRow(task: EcosystemTask) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = task.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "ID: ${task.id}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Награда: ${task.rewardCoins} монет • Прогресс: ${task.currentProgress}/${task.targetProgress}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            if (task.isCompleted) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Выполнено",
                    tint = Success,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
