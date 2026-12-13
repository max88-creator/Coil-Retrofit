package com.example.coilretrofit.presentation.character

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.coilretrofit.presentation.components.CharacterCard
import com.example.coilretrofit.presentation.components.EmptyState
import com.example.coilretrofit.presentation.components.LoadingState
import com.example.coilretrofit.presentation.components.RickAndMortySearchBar

//разобрать rememberLazyListState()
@Composable
fun CharacterScreen(
    viewModel: CharacterViewModel = hiltViewModel()
) {
    val state by viewModel.characterUiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= state.characters.size - 2 && state.hasNextPage
        }
    }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            viewModel.onLoadMore()
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Characters",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.primary
        )
        RickAndMortySearchBar(
            value = state.searchQuery,
            onValueChange = viewModel:: onSearchQueryChange
        )
        when {
            state.isLoading -> {
                LoadingState(
                    modifier = Modifier
                        .fillMaxSize()
                )
            }
            state.errorMessage != null && state.characters.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = state.errorMessage.orEmpty(),
                        color = MaterialTheme.colorScheme.error
                    )
                    Button(
                        onClick = viewModel::onRetry,
                        modifier = Modifier
                            .padding(top = 12.dp)
                    ) {
                        Text(
                            text = "Retry"
                        )
                    }
                }
            }
            state.characters.isEmpty() -> {
                EmptyState(
                    modifier = Modifier
                        .fillMaxSize(),
                    message = "Empty"
                )
            }
            else -> {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = state.characters,
                        key = { it.id }
                    ) { character ->
                        CharacterCard(
                            character = character,
                            onDetailsScreenClick = {
                                viewModel.onCharacterClick(character)
                            },
                            onFavoriteClick = {
                                viewModel.onFavoriteClick(character)
                            },
                            isFavorite = character.id in state.favoriteId
                        )
                    }
                    if (state.isLoadingMore) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                LoadingState()
                            }
                        }
                    }
                }
            }
        }
    }
}
