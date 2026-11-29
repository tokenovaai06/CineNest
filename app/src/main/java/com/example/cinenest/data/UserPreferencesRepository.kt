package com.example.cinenest.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

// How the movie list is sorted. The choice is saved with DataStore.
enum class SortOrder(val label: String) {
    POPULAR("Popular"),
    RATING("Top rated"),
    YEAR("Newest"),
    TITLE("A-Z")
}

// One DataStore file for the whole app, created once from the application context
val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "user_preferences"
)

class UserPreferencesRepository(
    private val dataStore: DataStore<Preferences>
) {

    private val sortOrderKey = stringPreferencesKey("sort_order")

    // Emits the saved sort order, and again every time it changes
    val sortOrder: Flow<SortOrder> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences ->
            val savedName = preferences[sortOrderKey]
            SortOrder.entries.firstOrNull { it.name == savedName } ?: SortOrder.POPULAR
        }

    suspend fun setSortOrder(sortOrder: SortOrder) {
        dataStore.edit { preferences ->
            preferences[sortOrderKey] = sortOrder.name
        }
    }
}
