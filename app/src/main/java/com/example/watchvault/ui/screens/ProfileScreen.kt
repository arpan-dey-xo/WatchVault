package com.example.watchvault.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.PauseCircleOutline
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.watchvault.ui.theme.AmberOnHold
import com.example.watchvault.ui.theme.CyanAccent
import com.example.watchvault.ui.theme.EmeraldSuccess
import com.example.watchvault.ui.theme.NavyCard
import com.example.watchvault.ui.theme.NavyCardElevated
import com.example.watchvault.ui.theme.NavyOutline
import com.example.watchvault.ui.theme.TextPrimary
import com.example.watchvault.ui.theme.TextSecondary
import com.example.watchvault.ui.theme.VioletPrimary
import com.example.watchvault.viewmodel.WatchVaultViewModel

@Composable
fun ProfileScreen(
    viewModel: WatchVaultViewModel
) {
    val stats by viewModel.stats.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Watchlist Statistics",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Local summary calculated from your personal JSON library",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Total Anime",
                    value = stats.totalAnime.toString(),
                    icon = Icons.Rounded.BookmarkAdded,
                    accent = VioletPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Episodes Watched",
                    value = stats.totalEpisodesWatched.toString(),
                    icon = Icons.Rounded.Tv,
                    accent = CyanAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Watching",
                    value = stats.watchingCount.toString(),
                    icon = Icons.Rounded.PlayCircleOutline,
                    accent = CyanAccent,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Completed",
                    value = stats.completedCount.toString(),
                    icon = Icons.Rounded.CheckCircleOutline,
                    accent = EmeraldSuccess,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Plan to Watch",
                    value = stats.planToWatchCount.toString(),
                    icon = Icons.Rounded.Schedule,
                    accent = VioletPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "On Hold",
                    value = stats.onHoldCount.toString(),
                    icon = Icons.Rounded.PauseCircleOutline,
                    accent = AmberOnHold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NavyCard,
                border = BorderStroke(1.dp, NavyOutline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Library Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )

                    val total = stats.totalAnime.coerceAtLeast(1)
                    BreakdownRow(
                        label = "Watching",
                        count = stats.watchingCount,
                        total = total,
                        hasData = stats.totalAnime > 0,
                        color = CyanAccent
                    )
                    BreakdownRow(
                        label = "Completed",
                        count = stats.completedCount,
                        total = total,
                        hasData = stats.totalAnime > 0,
                        color = EmeraldSuccess
                    )
                    BreakdownRow(
                        label = "Plan to Watch",
                        count = stats.planToWatchCount,
                        total = total,
                        hasData = stats.totalAnime > 0,
                        color = VioletPrimary
                    )
                    BreakdownRow(
                        label = "On Hold",
                        count = stats.onHoldCount,
                        total = total,
                        hasData = stats.totalAnime > 0,
                        color = AmberOnHold
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyCard),
        border = BorderStroke(1.dp, NavyOutline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun BreakdownRow(
    label: String,
    count: Int,
    total: Int,
    hasData: Boolean,
    color: Color
) {
    val ratio = if (hasData) (count.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = color
            )
        }
        LinearProgressIndicator(
            progress = { ratio },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = NavyCardElevated
        )
    }
}
