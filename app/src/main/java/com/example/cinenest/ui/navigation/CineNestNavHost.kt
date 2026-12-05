package com.example.cinenest.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.cinenest.ui.components.CineNestBottomBar
import com.example.cinenest.ui.screens.FavoritesScreen
import com.example.cinenest.ui.screens.MatchHandoffScreen
import com.example.cinenest.ui.screens.MatchIntroScreen
import com.example.cinenest.ui.screens.MatchResultsScreen
import com.example.cinenest.ui.screens.MatchSwipeScreen
import com.example.cinenest.ui.screens.MovieDetailsScreen
import com.example.cinenest.ui.screens.MovieListScreen
import com.example.cinenest.ui.screens.MovieNote
import com.example.cinenest.ui.screens.NotesScreen
import com.example.cinenest.viewmodel.MatchPhase
import com.example.cinenest.viewmodel.MatchViewModel
import com.example.cinenest.viewmodel.MovieViewModel
import com.example.cinenest.viewmodel.NotesViewModel
import com.example.cinenest.viewmodel.SyncViewModel
import com.example.cinenest.viewmodel.TrailerViewModel
import com.example.cinenest.viewmodel.ShakeViewModel
import com.example.cinenest.viewmodel.RescueViewModel
import com.example.cinenest.ui.screens.ShakeScreen
import androidx.compose.runtime.LaunchedEffect
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.ui.platform.LocalContext
import com.example.cinenest.data.exportFavorites
import android.widget.Toast
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

private val tabRoutes = setOf(Routes.MOVIE_LIST, Routes.MATCH, Routes.FAVORITES, Routes.NOTES)

@Composable
fun CineNestNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    movieViewModel: MovieViewModel = viewModel(factory = MovieViewModel.Factory),
    matchViewModel: MatchViewModel = viewModel(),
    syncViewModel: SyncViewModel = viewModel(factory = SyncViewModel.Factory),
    notesViewModel: NotesViewModel = viewModel(factory = NotesViewModel.Factory),
    trailerViewModel: TrailerViewModel = viewModel(factory = TrailerViewModel.Factory),
    shakeViewModel: ShakeViewModel = viewModel(),
    rescueViewModel: RescueViewModel = viewModel(factory = RescueViewModel.Factory)
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uiState by movieViewModel.uiState.collectAsState()
    val matchState by matchViewModel.uiState.collectAsState()
    val syncState by syncViewModel.uiState.collectAsState()
    val notes by notesViewModel.notes.collectAsState()
    val trailers by trailerViewModel.trailers.collectAsState()
    val shakeState by shakeViewModel.uiState.collectAsState()
    val rescueState by rescueViewModel.uiState.collectAsState()

    // The rescue round starts as soon as its movies are downloaded
    LaunchedEffect(rescueState.movies) {
        if (rescueState.movies.isNotEmpty()) {
            matchViewModel.startRescue(rescueState.movies)
            rescueViewModel.reset()
        }
    }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (currentRoute in tabRoutes) {
                CineNestBottomBar(
                    currentRoute = currentRoute,
                    onTabSelected = { tab ->
                        navController.navigate(tab.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.MOVIE_LIST,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(route = Routes.MOVIE_LIST) {
                MovieListScreen(
                    movies = uiState.movies,
                    isLoading = uiState.isLoading,
                    errorMessage = uiState.errorMessage,
                    isLoadingMore = uiState.isLoadingMore,
                    loadMoreFailed = uiState.loadMoreFailed,
                    sortOrder = uiState.sortOrder,
                    onSortOrderChange = { movieViewModel.setSortOrder(it) },
                    onRefresh = { movieViewModel.refresh() },
                    onLoadMore = { movieViewModel.loadMore() },
                    onMovieClick = { movieId ->
                        navController.navigate(Routes.movieDetails(movieId))
                    },
                    onFavoriteClick = { movieId -> movieViewModel.toggleFavorite(movieId) },
                    syncState = syncState,
                    onSyncNow = { syncViewModel.syncNow() },
                    onAutoSyncChange = { enabled -> syncViewModel.setAutoSync(enabled) },
                    onShakeClick = { navController.navigate(Routes.SHAKE) }
                )
            }

            composable(
                route = Routes.MOVIE_DETAILS,
                arguments = listOf(navArgument("movieId") { type = NavType.IntType })
            ) { entry ->
                val movieId = entry.arguments?.getInt("movieId") ?: 0
                val movie = uiState.movies.find { it.id == movieId }
                LaunchedEffect(movieId) { trailerViewModel.load(movieId) }
                val trailerUrl = trailers[movieId]
                MovieDetailsScreen(
                    movie = movie,
                    onTrailerClick = trailerUrl?.let { url -> { context.openLink(url) } },
                    onFavoriteClick = { movieViewModel.toggleFavorite(movieId) },
                    onWatchedClick = { movieViewModel.toggleWatched(movieId) },
                    onNavigateBack = { navController.goBack(from = entry) },
                    note = notes.find { it.movieId == movieId }?.text,
                    onSaveNote = { text -> notesViewModel.saveNote(movieId, text) },
                    onDeleteNote = { notesViewModel.deleteNote(movieId) },
                    // Custom movies have negative ids, only they can be deleted
                    onDeleteClick = if (movieId < 0) {
                        {
                            notesViewModel.deleteNote(movieId)
                            movieViewModel.deleteMovie(movieId)
                            navController.goBack(from = entry)
                        }
                    } else {
                        null
                    }
                )
            }

            composable(route = Routes.MATCH) {
                // Match screens have no top bar, so they need room for the status bar
                val matchModifier = Modifier.statusBarsPadding()
                when (matchState.phase) {
                    MatchPhase.INTRO -> MatchIntroScreen(
                        onStart = { matchViewModel.start(uiState.movies) },
                        modifier = matchModifier
                    )
                    MatchPhase.PLAYER_ONE, MatchPhase.PLAYER_TWO -> {
                        val movie = matchState.currentMovie
                        if (movie != null) {
                            MatchSwipeScreen(
                                playerName = matchState.currentPlayerName,
                                movie = movie,
                                position = matchState.currentIndex + 1,
                                total = matchState.deck.size,
                                onLike = { matchViewModel.like() },
                                onSkip = { matchViewModel.skip() },
                                modifier = matchModifier
                            )
                        }
                    }
                    MatchPhase.HANDOFF -> MatchHandoffScreen(
                        nextPlayerName = "Player 2",
                        onReady = { matchViewModel.playerReady() },
                        modifier = matchModifier
                    )
                    MatchPhase.RESULTS -> MatchResultsScreen(
                        matches = matchState.matches,
                        onMovieClick = { movieId ->
                            navController.navigate(Routes.movieDetails(movieId))
                        },
                        onPlayAgain = {
                            rescueViewModel.reset()
                            matchViewModel.playAgain()
                        },
                        modifier = matchModifier,
                        isRescueWin = matchState.isRescueRound,
                        // Only one rescue round per game
                        onRescueClick = if (matchState.isRescueRound) {
                            null
                        } else {
                            { rescueViewModel.findMovies(matchState) }
                        },
                        isRescueLoading = rescueState.isLoading,
                        rescueError = rescueState.errorMessage
                    )
                }
            }

            composable(route = Routes.SHAKE) { entry ->
                ShakeScreen(
                    movie = shakeState.movie,
                    isSpinning = shakeState.isSpinning,
                    // uiState.movies are the popular movies shown on Home
                    onSpin = { shakeViewModel.spin(uiState.movies) },
                    onMovieClick = { movieId ->
                        navController.navigate(Routes.movieDetails(movieId))
                    },
                    onNavigateBack = { navController.goBack(from = entry) }
                )
            }

            composable(route = Routes.NOTES) {
                NotesScreen(
                    notes = notes.mapNotNull { note ->
                        uiState.movies.find { it.id == note.movieId }?.let { MovieNote(it, note.text) }
                    },
                    onMovieClick = { movieId ->
                        navController.navigate(Routes.movieDetails(movieId))
                    }
                )
            }

            composable(route = Routes.FAVORITES) {
                val favorites = uiState.movies.filter { it.isFavorite }

                FavoritesScreen(
                    movies = favorites,
                    onMovieClick = { movieId ->
                        navController.navigate(Routes.movieDetails(movieId))
                    },
                    onFavoriteClick = { movieId ->
                        movieViewModel.toggleFavorite(movieId)
                    },
                    onExportClick = {
                        scope.launch {
                            try {
                                val file = withContext(Dispatchers.IO) {
                                    exportFavorites(context, favorites)
                                }

                                Toast.makeText(
                                    context,
                                    "Favorites exported to ${file.name}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } catch (e: IOException) {
                                Toast.makeText(
                                    context,
                                    "Export failed",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                )
            }
        }
    }
}

// Opens the YouTube app, or a browser if YouTube is not installed
private fun Context.openLink(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, "No app can open the trailer", Toast.LENGTH_SHORT).show()
    }
}

// False while the screen is already closing
private fun NavBackStackEntry.isOnScreen(): Boolean =
    lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)

// A fast double tap on Back used to close two screens and leave the app empty
private fun NavHostController.goBack(from: NavBackStackEntry) {
    if (from.isOnScreen()) popBackStack()
}
