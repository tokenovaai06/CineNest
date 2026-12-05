package com.example.cinenest.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cinenest.CineNestApplication
import com.example.cinenest.data.MovieRepository
import com.example.cinenest.data.rescueGenres
import com.example.cinenest.model.Movie
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

data class RescueUiState(
    val isLoading: Boolean = false,
    val movies: List<Movie> = emptyList(),
    val errorMessage: String? = null
)

class RescueViewModel(
    private val repository: MovieRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RescueUiState())
    val uiState: StateFlow<RescueUiState> = _uiState.asStateFlow()

    fun findMovies(game: MatchUiState) {
        if (_uiState.value.isLoading) return
        _uiState.value = RescueUiState(isLoading = true)

        val genres = rescueGenres(
            playerOneLikes = game.deck.filter { it.id in game.playerOneLikes },
            playerTwoLikes = game.deck.filter { it.id in game.playerTwoLikes }
        )

        viewModelScope.launch {
            _uiState.value = try {
                val movies = repository.findRescueMovies(genres, game.deck.map { it.id }.toSet())
                if (movies.isEmpty()) {
                    RescueUiState(errorMessage = "No new movies found.")
                } else {
                    RescueUiState(movies = movies)
                }
            } catch (e: IOException) {
                RescueUiState(errorMessage = "No internet connection. Try again.")
            } catch (e: HttpException) {
                RescueUiState(errorMessage = "Server error (${e.code()}). Try again later.")
            } catch (e: SerializationException) {
                RescueUiState(errorMessage = "Unexpected data from the server.")
            }
        }
    }

    // Called when the found movies are used or the game is closed
    fun reset() {
        _uiState.value = RescueUiState()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as CineNestApplication
                RescueViewModel(application.container.movieRepository)
            }
        }
    }
}
