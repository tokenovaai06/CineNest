# CineNest

CineNest is an Android app that helps two people choose a movie for the evening. It loads popular movies from TMDB, keeps a personal list of favorite and watched movies on the phone, and has Movie Match: both players swipe through the same deck of movies, and the app shows the ones you both liked.

## Screenshots

| Home | Movie details | Shake to decide | Notes |
|---|---|---|---|
| <img src="docs/screenshots/home.png" width="200" alt="Home"> | <img src="docs/screenshots/details.png" width="200" alt="Movie details"> | <img src="docs/screenshots/shake.png" width="200" alt="Shake to decide"> | <img src="docs/screenshots/notes.png" width="200" alt="Notes"> |

| My list | Movie Match | Match results |
|---|---|---|
| <img src="docs/screenshots/mylist.png" width="240" alt="My list"> | <img src="docs/screenshots/swipe.png" width="240" alt="Movie Match"> | <img src="docs/screenshots/results.png" width="240" alt="Match results"> |

## Group Members

| Name              | Student ID  |
|-------------------|-------------|
| Tolkynov Dastan   | 240107050   |
| Tokenova Aidana   | 230107125   |

## Team Contributions

| Member | Contribution |
|---|---|
| Tolkynov Dastan | TMDB API with Retrofit, Room database, DataStore, background sync with WorkManager, `MovieViewModel`, `MatchViewModel` and `SyncViewModel`, movie list and details screens, movie card, personal movie notes, trailers, Shake to decide, Match rescue round, navigation and bottom tabs wiring, unit tests |
| Tokenova Aidana | Movie model, cinema theme, reusable components (top bar, rating badge, favorite button, poster, bottom bar, swipeable card), add movie screen with validation, Movie Match screens and animations, My list screen, favorites export and unit tests |

## Main Features

- Popular movies from the TMDB API with posters, year, genre and rating
- Loading, success, error and empty states with a Retry button and pull to refresh
- Pagination: the next page of movies loads when you scroll to the end
- Sort the list by popularity, rating, year or title; the choice is saved with DataStore
- Movie details screen with poster and full description
- Favorites and watched marks saved on the phone with Room
- My list tab with favorite movies
- Personal notes: write, edit and delete a note for any movie; all notes are on the Notes tab
- Movie Match: a pass-the-phone swiping game for two players with a list of matches
- Rescue round: when Match ends without matches, 5 movies of the liked genres are offered and the first common like wins
- Watch trailer button on the details screen that opens the TMDB trailer on YouTube
- Shake to decide: shake the phone or tap Spin to pick a random popular movie
- Bottom navigation: Home, Match, My list, Notes
- Background sync with WorkManager: new popular movies are downloaded every 12 hours when there is internet, with a Sync now button, last sync time and an on/off switch
- Export favorite movies to a text file (favorites.txt) in internal storage.
- Success and error messages after exporting favorites.

## Architecture

The project follows MVVM with a repository:

- `data/remote` - Retrofit service and TMDB response models
- `data/local` - Room database, entity and DAO (create, read, update, delete)
- `data/UserPreferencesRepository` - DataStore for the sort order, the auto sync switch and the last sync time
- `data/sync` - WorkManager worker (`CoroutineWorker`) and scheduler
- `data/MovieRepository` - loads movies from TMDB into Room; the screens read only from Room
- `data/AppContainer` - creates Retrofit, Room and the repository once (manual dependency injection)
- `viewmodel` - `MovieViewModel` for movies, loading and errors; `MatchViewModel` for the game logic; `SyncViewModel` for the background sync
- `ui/screens`, `ui/components` - stateless Compose screens and reusable components
- `ui/navigation` - routes, `NavHost` and bottom tabs

## How to Run

1. Get a free API key at https://www.themoviedb.org/settings/api
2. Add this line to `local.properties` in the project root: `TMDB_API_KEY=your_key_here`
3. Sync Gradle and run the app. `local.properties` is not committed, so the key stays private.

## Tests

`MatchViewModelTest` checks the Movie Match logic: building the deck, player turns, handoff, matches, reset and the rescue round.
`TrailerPickerTest` checks which video is used as the trailer.
`ShakeLogicTest` checks shake detection and the slowing spin.
`RescuePickerTest` checks which genres the rescue round searches.
`SyncRetryTest` checks when a failed background sync is tried again.
`FavoritesExporterTest` checks movie text formatting and verifies that an empty favorites list returns empty text.

## Tech Stack

- Kotlin, Jetpack Compose, Material Design 3
- MVVM, ViewModel, StateFlow, Kotlin Coroutines and Flow
- Navigation Compose
- Retrofit and kotlinx.serialization
- Room
- DataStore Preferences
- WorkManager
- Coil

This product uses the TMDB API but is not endorsed or certified by TMDB.
