package com.example.coilretrofit.presentation.favorites

import androidx.lifecycle.viewModelScope
import com.example.coilretrofit.domain.model.Character
import com.example.coilretrofit.domain.repositories.FavoriteRepository
import com.example.coilretrofit.domain.use_case.favorite.IsFavoriteUseCase
import com.example.coilretrofit.domain.use_case.favorite.ObserveFavoritesUseCase
import com.example.coilretrofit.domain.use_case.favorite.ToggleFavoriteUseCase
import com.example.coilretrofit.presentation.base.BaseViewModel
import com.example.coilretrofit.presentation.event.DialogEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

class FavoritesViewModel @Inject constructor(
    private val repository: FavoriteRepository,
    private val observeFavoritesUseCase: ObserveFavoritesUseCase,
) : BaseViewModel() {
    private val _uiState = MutableStateFlow(
        FavoritesUiState()
    )
    val uiState = _uiState.asStateFlow()

    init {
        observeFavoritesUseCase()
            .onEach { favorite ->
                _uiState.update { fav ->
                    fav.copy(
                        isLoading = false,
                        favorites = favorite
                    )
                }
            }
            .launchIn(
                viewModelScope
            )
    }

    fun onCharacterClick(
        character: Character
    ) {
        sendDialogEvent(
            dialogEvent = DialogEvent.ShowCharacterDetails(
                characterId = character.id
            )
        )
    }

    fun onRemoveClick(
        character: Character
    ) {
        sendDialogEvent(
            dialogEvent = DialogEvent.ConfirmRemoteFavorite(
                characterId = character.id,
                characterName = character.name
            )
        )
    }

    fun onConfirmRemoveFavorite(
        id: Int
    ) {
        viewModelScope.launch {
            repository.deleteCharacter(id)
            showSnackBar("Removed from favorites")
        }
    }
}