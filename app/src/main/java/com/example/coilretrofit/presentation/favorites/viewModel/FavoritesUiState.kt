package com.example.coilretrofit.presentation.favorites.viewModel

import com.example.coilretrofit.domain.model.Character

data class FavoritesUiState(
    val isLoading: Boolean = true,
    val favorites: List<Character> = emptyList()
)