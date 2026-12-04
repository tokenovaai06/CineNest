package com.example.cinenest.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cinenest.data.spinDelays
import com.example.cinenest.model.Movie
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ShakeUiState(
    val movie: Movie? = null,
    val isSpinning: Boolean = false
)

class ShakeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ShakeUiState())
    val uiState: StateFlow<ShakeUiState> = _uiState.asStateFlow()

    // Shows random posters one after another and stops on the last one
    fun spin(movies: List<Movie>) {
        if (movies.isEmpty() || _uiState.value.isSpinning) return
        _uiState.value = _uiState.value.copy(isSpinning = true)

        viewModelScope.launch {
            for (pause in spinDelays()) {
                val current = _uiState.value.movie
                // Never show the same poster twice in a row
                val next = movies.filter { it.id != current?.id }.randomOrNull() ?: movies.first()
                _uiState.value = ShakeUiState(movie = next, isSpinning = true)
                delay(pause)
            }
            _uiState.value = _uiState.value.copy(isSpinning = false)
        }
    }
}
