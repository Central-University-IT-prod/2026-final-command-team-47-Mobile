package com.prod.prodfinal.debug

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prod.prodfinal.core.design.theme.Error as ErrorColor
import com.prod.prodfinal.core.design.theme.NavyAccent
import com.prod.prodfinal.core.design.theme.NavyLight
import com.prod.prodfinal.core.design.theme.PrimaryYellow
import com.prod.prodfinal.core.design.theme.Success
import com.prod.prodfinal.core.design.theme.TextPrimary
import com.prod.prodfinal.core.design.theme.TextSecondary
import com.prod.prodfinal.core.design.theme.Warning
import com.prod.prodfinal.core.ui.components.GameTopBar

@Composable
fun AppLogsScreen(
    onNavigateBack: () -> Unit,
    viewModel: DebugViewModel = hiltViewModel()
) {
    val unifiedLogs by viewModel.unifiedLogs.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0),
        topBar = {
            GameTopBar(
                title = "Логи",
                onNavigateBack = onNavigateBack,
                actions = {
                    TextButton(onClick = { viewModel.clearAllLogs() }) {
                        Text("Очистить", color = Warning)
                    }
                }
            )
        }
    ) { paddingValues ->
        if (unifiedLogs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Нет записей",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(unifiedLogs, key = { entry ->
                    when (entry) {
                        is UnifiedLogEntry.Api -> "api-${entry.entry.timestampMillis}-${entry.entry.url}"
                        is UnifiedLogEntry.Error -> "err-${entry.entry.timestampMillis}-${entry.entry.message.hashCode()}"
                    }
                }) { entry ->
                    when (entry) {
                        is UnifiedLogEntry.Api -> ApiLogEntryCard(entry.entry)
                        is UnifiedLogEntry.Error -> ErrorLogEntryCard(entry.entry)
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorLogEntryCard(entry: DebugLogEntry) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NavyLight, RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = entry.tag,
                style = MaterialTheme.typography.labelMedium,
                color = Warning,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = entry.timestamp,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = entry.message.trimEnd(),
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            lineHeight = 16.sp
        )
    }
}

@Composable
private fun ApiLogEntryCard(entry: ApiLogEntry) {
    val isSuccess = entry.responseCode in 200..299
    val borderColor = if (isSuccess) Success else ErrorColor

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = NavyLight),
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .background(PrimaryYellow.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = entry.method,
                            style = MaterialTheme.typography.labelSmall,
                            color = PrimaryYellow
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .background(borderColor.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = entry.responseCode.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = borderColor
                        )
                    }
                }
                Text(
                    text = entry.timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }

            Text(
                text = entry.url,
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "${entry.durationMs}ms",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )

            entry.responseBody?.let { body ->
                if (body.isNotBlank()) {
                    HorizontalDivider(
                        color = NavyAccent,
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Text(
                        text = body.take(300),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
