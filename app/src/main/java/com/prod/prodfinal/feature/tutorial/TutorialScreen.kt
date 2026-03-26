package com.prod.prodfinal.feature.tutorial

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prod.prodfinal.core.design.theme.BoardBackground
import com.prod.prodfinal.core.design.theme.BoardCellBorder
import com.prod.prodfinal.core.design.theme.DarkBackground
import com.prod.prodfinal.core.design.theme.EnemyRed
import com.prod.prodfinal.core.design.theme.NavyAccent
import com.prod.prodfinal.core.design.theme.PrimaryYellow
import com.prod.prodfinal.core.design.theme.Success
import com.prod.prodfinal.core.design.theme.TextSecondary
import com.prod.prodfinal.core.ui.components.GameButton
import com.prod.prodfinal.core.ui.components.GameCard
import com.prod.prodfinal.core.ui.components.GameTopBar
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity

@Composable
fun TutorialScreen(
    fromFirstLaunch: Boolean = false,
    onNavigateBack: () -> Unit,
    onComplete: () -> Unit = {},
    viewModel: TutorialViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()
    val isLastStep = uiState.currentStep == uiState.steps.size - 1

    Scaffold(
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0),
        topBar = {
            GameTopBar(
                title = "Обучение",
                onNavigateBack = if (fromFirstLaunch) null else onNavigateBack
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(24.dp)
        ) {
            LinearProgressIndicator(
                progress = { (uiState.currentStep + 1).toFloat() / uiState.steps.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = PrimaryYellow,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "${uiState.currentStep + 1} / ${uiState.steps.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val step = uiState.steps[uiState.currentStep]
                Text(
                    text = step.text,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                step.visual?.let { visual ->
                    Spacer(modifier = Modifier.height(24.dp))
                    TutorialVisualContent(visual = visual)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                GameButton(
                    text = "Назад",
                    onClick = { viewModel.prevStep() },
                    enabled = uiState.currentStep > 0,
                    modifier = Modifier.weight(1f)
                )
                GameButton(
                    text = when {
                        isLastStep && fromFirstLaunch -> "Начать матч"
                        isLastStep -> "Готово"
                        else -> "Далее"
                    },
                    onClick = {
                        if (isLastStep) {
                            if (fromFirstLaunch) {
                                viewModel.completeTutorial()
                                onComplete()
                            } else {
                                onNavigateBack()
                            }
                        } else {
                            viewModel.nextStep()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TutorialVisualContent(visual: TutorialVisual) {
    when (visual) {
        is TutorialVisual.BoardPreview -> TutorialBoardPreview()
        is TutorialVisual.CardExample -> TutorialCardExample()
        is TutorialVisual.CaptureExample -> TutorialCaptureExample()
        is TutorialVisual.GameModes -> TutorialGameModesVisual()
    }
}

// ─── Board Preview ────────────────────────────────────────────────────────────

private val PLAYER_CARD = Card("p1", "Яндекс", top = 8, bottom = 4, left = 5, right = 7, rarity = CardRarity.EPIC)
private val ENEMY_CARD  = Card("e1", "Сбер",   top = 5, bottom = 6, left = 3, right = 4, rarity = CardRarity.RARE)
private val PLAYER_CARD2 = Card("p2", "ВК",    top = 6, bottom = 3, left = 7, right = 5, rarity = CardRarity.RARE)

// Layout: null = empty, true = player, false = enemy
private val BOARD_LAYOUT = arrayOf(
    arrayOf(true,  null,  false),
    arrayOf(null,  true,  null),
    arrayOf(false, null,  null)
)

@Composable
private fun TutorialBoardPreview() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Score row
        Row(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .background(NavyAccent, RoundedCornerShape(8.dp))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(PrimaryYellow, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Вы: 3", style = MaterialTheme.typography.labelMedium, color = PrimaryYellow)
            }
            Text("vs", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Бот: 2", style = MaterialTheme.typography.labelMedium, color = EnemyRed)
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(EnemyRed, CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Board grid
        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .aspectRatio(1f)
                .background(BoardBackground, RoundedCornerShape(12.dp))
                .border(1.dp, BoardCellBorder, RoundedCornerShape(12.dp))
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                for (row in 0..2) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        for (col in 0..2) {
                            val owner = BOARD_LAYOUT[row][col]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(DarkBackground.copy(alpha = 0.6f))
                                    .then(
                                        when (owner) {
                                            true  -> Modifier.border(1.5.dp, PrimaryYellow.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                            false -> Modifier.border(1.5.dp, EnemyRed.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                            null  -> Modifier.border(1.dp, BoardCellBorder, RoundedCornerShape(6.dp))
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                when (owner) {
                                    true -> GameCard(
                                        card = if (row == 1 && col == 1) PLAYER_CARD2 else PLAYER_CARD,
                                        modifier = Modifier.fillMaxSize(),
                                        isOnBoard = true
                                    )
                                    false -> GameCard(
                                        card = ENEMY_CARD,
                                        modifier = Modifier.fillMaxSize(),
                                        isOnBoard = true
                                    )
                                    null -> { /* empty */ }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Жёлтая рамка — ваши карты  •  Красная — карты бота",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

// ─── Card Example ─────────────────────────────────────────────────────────────

private val EXAMPLE_CARD = Card("ex", "Яндекс", top = 8, bottom = 3, left = 5, right = 7, rarity = CardRarity.EPIC)

@Composable
private fun TutorialCardExample() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Card with directional labels
        Box(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .aspectRatio(0.72f),
            contentAlignment = Alignment.Center
        ) {
            GameCard(
                card = EXAMPLE_CARD,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Direction legend
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyAccent, RoundedCornerShape(10.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatLabel("↑", "Верх", EXAMPLE_CARD.top)
            StatLabel("↓", "Низ", EXAMPLE_CARD.bottom)
            StatLabel("←", "Лево", EXAMPLE_CARD.left)
            StatLabel("→", "Право", EXAMPLE_CARD.right)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Числа 1–10 определяют силу карты\nна каждой из четырёх сторон",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun StatLabel(arrow: String, label: String, value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(arrow, style = MaterialTheme.typography.titleMedium, color = PrimaryYellow)
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Text(
            text = "$value",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = PrimaryYellow
        )
    }
}

// ─── Capture Example ──────────────────────────────────────────────────────────

private val ATTACKER = Card("att", "Яндекс", top = 4, bottom = 3, left = 2, right = 8, rarity = CardRarity.EPIC)
private val DEFENDER = Card("def", "Сбер",   top = 5, bottom = 6, left = 3, right = 4, rarity = CardRarity.RARE)

@Composable
private fun TutorialCaptureExample() {
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "alpha"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Cards side by side
        Row(
            modifier = Modifier.fillMaxWidth(0.95f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Player card
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Ваша карта",
                    style = MaterialTheme.typography.labelSmall,
                    color = PrimaryYellow,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Box(modifier = Modifier.aspectRatio(0.72f)) {
                    GameCard(card = ATTACKER, modifier = Modifier.fillMaxSize())
                }
            }

            // Arrow + comparison
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 20.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = PrimaryYellow.copy(alpha = pulse),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .background(PrimaryYellow.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                        .border(1.dp, PrimaryYellow.copy(alpha = pulse), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${ATTACKER.right} > ${DEFENDER.left}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryYellow
                    )
                }
            }

            // Enemy card
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Карта бота",
                    style = MaterialTheme.typography.labelSmall,
                    color = EnemyRed,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Box(modifier = Modifier.aspectRatio(0.72f)) {
                    GameCard(card = DEFENDER, modifier = Modifier.fillMaxSize())
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Result banner
        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .background(Success.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                .border(1.dp, Success.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Правое значение ${ATTACKER.right} > Левое значение ${DEFENDER.left} → Захват!",
                style = MaterialTheme.typography.labelMedium,
                color = Success,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Карта бота переходит под ваш контроль",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

// ─── Game Modes ───────────────────────────────────────────────────────────────

private val GAME_MODE_ITEMS = listOf(
    Triple("⚔️", "Обычный",       "Ваше число > числа врага → захват"),
    Triple("♟️", "Плюс",          "Равные суммы двух сторон → оба захвачены"),
    Triple("🔗", "Комбо",         "Захваченные карты атакуют соседей рекурсивно"),
    Triple("🌊", "Элементальный", "На стихийных клетках значения карты −1")
)

@Composable
private fun TutorialGameModesVisual() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GAME_MODE_ITEMS.forEachIndexed { index, (emoji, mode, desc) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (index == 0) PrimaryYellow.copy(alpha = 0.08f) else BoardBackground,
                        RoundedCornerShape(10.dp)
                    )
                    .border(
                        width = if (index == 0) 1.dp else 0.dp,
                        color = PrimaryYellow.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = emoji,
                    fontSize = 22.sp,
                    modifier = Modifier.width(32.dp),
                    textAlign = TextAlign.Center
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mode,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (index == 0) PrimaryYellow else MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}
