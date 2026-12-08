package com.example.watchvault.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.watchvault.ui.components.AnimePosterImage
import com.example.watchvault.ui.components.ErrorStateView
import com.example.watchvault.ui.components.LoadingIndicatorView
import com.example.watchvault.ui.components.WatchStatusBadge
import com.example.watchvault.ui.components.WatchStatusPickerDialog
import com.example.watchvault.ui.theme.CyanAccent
import com.example.watchvault.ui.theme.NavyBackground
import com.example.watchvault.ui.theme.NavyCard
import com.example.watchvault.ui.theme.NavyCardElevated
import com.example.watchvault.ui.theme.NavyOutline
import com.example.watchvault.ui.theme.NavySurface
import com.example.watchvault.ui.theme.StarGold
import com.example.watchvault.ui.theme.TextPrimary
import com.example.watchvault.ui.theme.TextSecondary
import com.example.watchvault.ui.theme.VioletPrimary
import com.example.watchvault.viewmodel.WatchVaultViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AnimeDetailsScreen(
    animeId: Int,
    viewModel: WatchVaultViewModel,
    onBack: () -> Unit
) {
    val detailsState by viewModel.detailsState.collectAsState()
    val watchlist by viewModel.watchlist.collectAsState()
    val context = LocalContext.current

    var showStatusPicker by remember { mutableStateOf(false) }

    LaunchedEffect(animeId) {
        viewModel.loadAnimeDetails(animeId)
    }

    val anime = detailsState.anime
    val savedEntry = watchlist.find { it.malId == animeId }

    Scaffold(
        containerColor = NavyBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = anime?.displayTitle ?: "Anime Details",
                        maxLines = 1,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                },
                actions = {
                    if (anime != null) {
                        IconButton(
                            onClick = {
                                val shareText = buildString {
                                    append("Check out ${anime.displayTitle} on WatchVault!")
                                    anime.score?.let { append(" (Score: $it)") }
                                    anime.url?.let { append("\n$it") }
                                }
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(
                                    Intent.createChooser(sendIntent, "Share anime")
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share anime",
                                tint = CyanAccent
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavySurface
                )
            )
        }
    ) { innerPadding ->
        when {
            detailsState.isLoading && anime == null -> {
                LoadingIndicatorView(
                    message = "Loading anime details...",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }

            detailsState.errorMessage != null && anime == null -> {
                ErrorStateView(
                    message = detailsState.errorMessage ?: "Unable to load details.",
                    onRetry = { viewModel.loadAnimeDetails(animeId) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }

            anime != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AnimePosterImage(
                            imageUrl = anime.bestImageUrl,
                            contentDescription = anime.displayTitle,
                            modifier = Modifier
                                .width(136.dp)
                                .height(198.dp)
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = anime.displayTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )

                            if (!anime.titleEnglish.isNullOrBlank() &&
                                anime.titleEnglish != anime.displayTitle
                            ) {
                                Text(
                                    text = anime.titleEnglish,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }

                            anime.score?.let { score ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = NavyCardElevated
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = StarGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = String.format(Locale.US, "%.2f", score),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        anime.rank?.let { rank ->
                                            Text(
                                                text = "• Rank #$rank",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            val typeAndStatus = listOfNotNull(anime.type, anime.status)
                            if (typeAndStatus.isNotEmpty()) {
                                Text(
                                    text = typeAndStatus.joinToString(" • "),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CyanAccent
                                )
                            }

                            if (savedEntry != null) {
                                WatchStatusBadge(
                                    status = savedEntry.status,
                                    onClick = { showStatusPicker = true }
                                )
                            }
                        }
                    }

                    if (savedEntry == null) {
                        Button(
                            onClick = { showStatusPicker = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add to Watchlist")
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showStatusPicker = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, VioletPrimary)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = VioletPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Change Status", color = TextPrimary)
                            }

                            OutlinedButton(
                                onClick = { viewModel.removeFromWatchlist(anime.malId) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, NavyOutline)
                            ) {
                                Text("Remove", color = TextSecondary)
                            }
                        }
                    }

                    val metadataItems = buildList {
                        anime.episodes?.let { add("Episodes" to it.toString()) }
                        anime.duration?.takeIf { it.isNotBlank() }?.let { add("Duration" to it) }
                        anime.rating?.takeIf { it.isNotBlank() }?.let { add("Rating" to it) }
                        anime.aired?.string?.takeIf { it.isNotBlank() }?.let { add("Aired" to it) }
                        val seasonYear = listOfNotNull(
                            anime.season?.replaceFirstChar { it.uppercase() },
                            anime.year?.toString()
                        ).joinToString(" ")
                        if (seasonYear.isNotBlank()) add("Season" to seasonYear)
                        if (anime.studios.isNotEmpty()) {
                            add("Studio" to anime.studios.joinToString(", ") { it.name })
                        }
                        anime.source?.takeIf { it.isNotBlank() }?.let { add("Source" to it) }
                    }

                    if (metadataItems.isNotEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = NavyCard,
                            border = BorderStroke(1.dp, NavyOutline)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Information",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                metadataItems.forEach { (label, value) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary,
                                            modifier = Modifier.width(88.dp)
                                        )
                                        Text(
                                            text = value,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (anime.genreNames.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Genres",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                anime.genreNames.forEach { genre ->
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = NavyCardElevated,
                                        border = BorderStroke(1.dp, NavyOutline)
                                    ) {
                                        Text(
                                            text = genre,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = CyanAccent,
                                            modifier = Modifier.padding(
                                                horizontal = 12.dp,
                                                vertical = 6.dp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (!anime.synopsis.isNullOrBlank()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Synopsis",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = anime.synopsis,
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showStatusPicker && anime != null) {
        WatchStatusPickerDialog(
            title = if (savedEntry == null) "Add to Watchlist" else "Update Status",
            currentStatus = savedEntry?.status,
            onSelectStatus = { chosenStatus ->
                viewModel.addOrUpdateInWatchlist(anime, chosenStatus)
                showStatusPicker = false
            },
            onDismiss = { showStatusPicker = false }
        )
    }
}
