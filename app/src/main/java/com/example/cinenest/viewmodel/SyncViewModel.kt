package com.example.cinenest.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cinenest.CineNestApplication
import com.example.cinenest.data.UserPreferencesRepository
import com.example.cinenest.data.sync.SyncScheduler
import com.example.cinenest.data.sync.SyncStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SyncUiState(
    val autoSync: Boolean = true,
    val lastSyncTime: Long = 0L,
    val status: SyncStatus = SyncStatus.IDLE
)

class SyncViewModel(
    private val userPreferences: UserPreferencesRepository,
    private val scheduler: SyncScheduler
) : ViewModel() {

    val uiState: StateFlow<SyncUiState> = combine(
        userPreferences.autoSync,
        userPreferences.lastSyncTime,
        scheduler.syncNowStatus
    ) { autoSync, lastSyncTime, status ->
        SyncUiState(autoSync = autoSync, lastSyncTime = lastSyncTime, status = status)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SyncUiState()
    )

    fun syncNow() {
        scheduler.syncNow()
    }

    // The choice is saved with DataStore and the periodic task is started or stopped
    fun setAutoSync(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setAutoSync(enabled)
            if (enabled) scheduler.schedulePeriodicSync() else scheduler.cancelPeriodicSync()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as CineNestApplication
                SyncViewModel(
                    userPreferences = application.container.userPreferencesRepository,
                    scheduler = application.container.syncScheduler
                )
            }
        }
    }
}
