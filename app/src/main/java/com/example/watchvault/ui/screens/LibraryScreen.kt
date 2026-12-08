package com.example.watchvault.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.watchvault.data.model.LibraryFilter
import com.example.watchvault.data.model.WatchlistItem
import com.example.watchvault.ui.components.AnimePosterImage
import com.example.watchvault.ui.components.EmptyStateView
import com.example.watchvault.ui.components.WatchStatusBadge
import com.example.watchvault.ui.components.WatchStatusPickerDialog
import com.example.watchvault.ui.components.statusColor
import com.example.watchvault.ui.theme.CyanAccent
import com.example.watchvault.ui.theme.ErrorRed
import com.example.watchvault.ui.theme.NavyCard
import com.example.watchvault.ui.theme.NavyCardElevated
import com.example.watchvault.ui.theme.NavyOutline
import com.example.watchvault.ui.theme.TextPrimary
import com.example.watchvault.ui.theme.TextSecondary
import com.example.watchvault.ui.theme.VioletContainer
import com.example.watchvault.ui.theme.VioletPrimary
import com.example.watchvault.viewmodel.WatchVaultViewModel

@Composable
fun LibraryScreen(
    viewModel: WatchVaultViewModel,
    onAnimeClick: (Int) -> Unit,
    onExploreClick: () -> Unit
) {
    val allItems by viewModel.watchlist.collectAsState()
    val filteredItems by viewModel.filteredWatchlist.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()

    var statusEditTarget by remember { mutableStateOf<WatchlistItem?>(null) }
    var deleteConfirmTarget by remember { mutableStateOf<WatchlistItem?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = "My Library",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Text(
                text = "${allItems.size} anime saved locally",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(LibraryFilter.entries) { filter ->
                val isSelected = filter == selectedFilter
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setLibraryFilter(filter) },
                    label = { Text(filter.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VioletContainer,
                        selectedLabelColor = CyanAccent,
                        containerColor = NavyCard,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = NavyOutline,
                        selectedBorderColor = VioletPrimary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredItems.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (allItems.isEmpty()) {
                    EmptyStateView(
                        title = "Your watchlist is empty",
                        subtitle = "Discover popular anime or search by title to start building your personal vault.",
                        icon = Icons.Rounded.Bookmarks
                    )
                    Button(
                        onClick = onExploreClick,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Explore Anime")
                    }
                } else {
                    EmptyStateView(
                        title = "No anime in ${selectedFilter.label}",
                        subtitle = "Switch category filters or update an anime's watching status.",
                        icon = Icons.Rounded.Bookmarks
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredItems, key = { it.malId }) { item ->
                    LibraryItemCard(
                        item = item,
                        onOpenDetails = { onAnimeClick(item.malId) },
                        onStatusClick = { statusEditTarget = item },
                        onDecrementEpisode = {
                            viewModel.updateEpisodesWatched(item.malId, item.episodesWatched - 1)
                        },
                        onIncrementEpisode = {
                            viewModel.updateEpisodesWatched(item.malId, item.episodesWatched + 1)
                        },
                        onDeleteClick = { deleteConfirmTarget = item }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    statusEditTarget?.let { target ->
        WatchStatusPickerDialog(
            title = target.title,
            currentStatus = target.status,
            onSelectStatus = { newStatus ->
                viewModel.updateWatchlistStatus(target.malId, newStatus)
                statusEditTarget = null
            },
            onDismiss = { statusEditTarget = null }
        )
    }

    deleteConfirmTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteConfirmTarget = null },
            containerColor = NavyCard,
            title = {
                Text(
                    text = "Remove from Library?",
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Remove \"${target.title}\" and its watching progress from your watchlist?",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.removeFromWatchlist(target.malId)
                        deleteConfirmTarget = null
                    }
                ) {
                    Text("Remove", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmTarget = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun LibraryItemCard(
    item: WatchlistItem,
    onOpenDetails: () -> Unit,
    onStatusClick: () -> Unit,
    onDecrementEpisode: () -> Unit,
    onIncrementEpisode: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val canDecrement = item.episodesWatched > 0
    val canIncrement = item.totalEpisodes == null || item.episodesWatched < item.totalEpisodes
    val accent = statusColor(item.status)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetails),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyCard),
        border = BorderStroke(1.dp, NavyOutline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnimePosterImage(
                imageUrl = item.imageUrl,
                contentDescription = item.title,
                modifier = Modifier
                    .width(84.dp)
                    .height(122.dp)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Remove anime",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                WatchStatusBadge(
                    status = item.status,
                    onClick = onStatusClick
                )

                val total = item.totalEpisodes
                if (total != null && total > 0) {
                    val progress = (item.episodesWatched.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = accent,
                        trackColor = NavyCardElevated
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val episodeLabel = if (total != null) {
                        "Ep ${item.episodesWatched} / $total"
                    } else {
                        "Ep ${item.episodesWatched}"
                    }
                    Text(
                        text = episodeLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = NavyCardElevated
                        ) {
                            IconButton(
                                onClick = onDecrementEpisode,
                                enabled = canDecrement,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Decrease episode count",
                                    tint = if (canDecrement) TextPrimary else TextSecondary.copy(alpha = 0.4f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = NavyCardElevated
                        ) {
                            IconButton(
                                onClick = onIncrementEpisode,
                                enabled = canIncrement,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Increase episode count",
                                    tint = if (canIncrement) CyanAccent else TextSecondary.copy(alpha = 0.4f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
