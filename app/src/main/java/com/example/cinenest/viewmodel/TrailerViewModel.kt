package com.example.cinenest.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cinenest.CineNestApplication
import com.example.cinenest.data.MovieRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

class TrailerViewModel(
    private val repository: MovieRepository
) : ViewModel() {

    // Movie id -> YouTube link. A movie without a link gets no Trailer button.
    private val _trailers = MutableStateFlow<Map<Int, String>>(emptyMap())
    val trailers: StateFlow<Map<Int, String>> = _trailers.asStateFlow()

    fun load(movieId: Int) {
        // Old movies added by the user have negative ids and are not on TMDB
        if (movieId <= 0 || movieId in _trailers.value) return

        viewModelScope.launch {
            try {
                val url = repository.getTrailerUrl(movieId)
                if (url != null) {
                    _trailers.update { it + (movieId to url) }
                }
            } catch (e: IOException) {
                // Offline: the button stays hidden, opening the movie again retries
            } catch (e: HttpException) {
                // Server error: same as offline
            } catch (e: SerializationException) {
                // Unexpected data: same as offline
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as CineNestApplication
                TrailerViewModel(application.container.movieRepository)
            }
        }
    }
}
