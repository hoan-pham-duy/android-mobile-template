package com.example.template

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.template.core.data.repository.UserPreferencesRepository
import com.example.template.core.model.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface MainActivityUiState {
    data object Loading : MainActivityUiState

    data class Success(val userPreferences: UserPreferences) : MainActivityUiState
}

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    val uiState: StateFlow<MainActivityUiState> = userPreferencesRepository.userPreferences
        .map { MainActivityUiState.Success(it) }
        .stateIn(
            scope = viewModelScope,
            // Eagerly, so the splash-screen condition sees the value without a collector.
            started = SharingStarted.Eagerly,
            initialValue = MainActivityUiState.Loading,
        )
}
