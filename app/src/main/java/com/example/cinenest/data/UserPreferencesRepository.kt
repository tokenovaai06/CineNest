package com.example.cinenest.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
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

    private val autoSyncKey = booleanPreferencesKey("auto_sync")
    private val lastSyncTimeKey = longPreferencesKey("last_sync_time")

    // All saved values. If the file cannot be read, the defaults are used.
    private val safeData: Flow<Preferences> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }

    // Emits the saved sort order, and again every time it changes
    val sortOrder: Flow<SortOrder> = safeData
        .map { preferences ->
            val savedName = preferences[sortOrderKey]
            SortOrder.entries.firstOrNull { it.name == savedName } ?: SortOrder.POPULAR
        }

    // Background sync is on until the user turns it off
    val autoSync: Flow<Boolean> = safeData.map { preferences -> preferences[autoSyncKey] ?: true }

    // Time of the last successful background sync in milliseconds, 0 if there was none
    val lastSyncTime: Flow<Long> = safeData.map { preferences -> preferences[lastSyncTimeKey] ?: 0L }

    suspend fun setAutoSync(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[autoSyncKey] = enabled
        }
    }

    suspend fun setLastSyncTime(timeMillis: Long) {
        dataStore.edit { preferences ->
            preferences[lastSyncTimeKey] = timeMillis
        }
    }

    suspend fun setSortOrder(sortOrder: SortOrder) {
        dataStore.edit { preferences ->
            preferences[sortOrderKey] = sortOrder.name
        }
    }
}
