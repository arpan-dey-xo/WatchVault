package com.example.watchvault.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.watchvault.ui.components.AnimeListCard
import com.example.watchvault.ui.components.EmptyStateView
import com.example.watchvault.ui.components.ErrorStateView
import com.example.watchvault.ui.components.LoadingIndicatorView
import com.example.watchvault.ui.theme.CyanAccent
import com.example.watchvault.ui.theme.NavyCard
import com.example.watchvault.ui.theme.NavyOutline
import com.example.watchvault.ui.theme.NavySurface
import com.example.watchvault.ui.theme.TextPrimary
import com.example.watchvault.ui.theme.TextSecondary
import com.example.watchvault.ui.theme.VioletPrimary
import com.example.watchvault.viewmodel.WatchVaultViewModel

private val suggestedQueries = listOf(
    "Naruto",
    "Frieren",
    "One Piece",
    "Attack on Titan",
    "Death Note",
    "Demon Slayer"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExploreScreen(
    viewModel: WatchVaultViewModel,
    onAnimeClick: (Int) -> Unit
) {
    val exploreState by viewModel.exploreState.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Explore Anime",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )
        Text(
            text = "Search titles powered by Tenrai API",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = exploreState.query,
            onValueChange = { viewModel.updateSearchQuery(it) },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Enter anime title...", color = TextSecondary) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = CyanAccent
                )
            },
            trailingIcon = {
                if (exploreState.query.isNotEmpty()) {
                    IconButton(onClick = { viewModel.clearSearch() }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = TextSecondary
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    keyboardController?.hide()
                    viewModel.searchAnime()
                }
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = NavySurface,
                unfocusedContainerColor = NavySurface,
                focusedBorderColor = VioletPrimary,
                unfocusedBorderColor = NavyOutline,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                keyboardController?.hide()
                viewModel.searchAnime()
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            enabled = exploreState.query.isNotBlank() && !exploreState.isLoading
        ) {
            Text("Search Anime")
        }

        Spacer(modifier = Modifier.height(14.dp))

        when {
            exploreState.isLoading -> {
                LoadingIndicatorView(message = "Searching anime...")
            }

            exploreState.errorMessage != null -> {
                ErrorStateView(
                    message = exploreState.errorMessage ?: "Search failed.",
                    onRetry = { viewModel.searchAnime() }
                )
            }

            !exploreState.hasSearched -> {
                Text(
                    text = "Quick Searches",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestedQueries.forEach { title ->
                        AssistChip(
                            onClick = {
                                keyboardController?.hide()
                                viewModel.searchAnime(title)
                            },
                            label = { Text(title, color = TextPrimary) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = NavyCard
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                EmptyStateView(
                    title = "Find your next series",
                    subtitle = "Type an anime name above or tap a quick search chip.",
                    icon = Icons.Rounded.Search
                )
            }

            exploreState.results.isEmpty() -> {
                EmptyStateView(
                    title = "No anime found",
                    subtitle = "No results matched \"${exploreState.query}\". Try another title or spelling.",
                    icon = Icons.Rounded.SearchOff
                )
            }

            else -> {
                Text(
                    text = "${exploreState.results.size} results for \"${exploreState.query}\"",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(exploreState.results, key = { it.malId }) { anime ->
                        AnimeListCard(
                            anime = anime,
                            onClick = { onAnimeClick(anime.malId) }
                        )
                    }
                }
            }
        }
    }
}
