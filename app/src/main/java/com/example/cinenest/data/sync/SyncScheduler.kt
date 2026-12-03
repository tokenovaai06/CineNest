package com.example.cinenest.data.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val PERIODIC_SYNC_NAME = "periodic_movie_sync"
private const val SYNC_NOW_NAME = "movie_sync_now"
private const val SYNC_INTERVAL_HOURS = 12L

// What the "Sync now" task is doing at the moment
enum class SyncStatus { IDLE, WAITING, RUNNING, FAILED }

class SyncScheduler(context: Context) {

    private val workManager = WorkManager.getInstance(context)

    // Both tasks run only when the phone has internet
    private val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    val syncNowStatus: Flow<SyncStatus> =
        workManager.getWorkInfosForUniqueWorkFlow(SYNC_NOW_NAME).map { infos ->
            when (infos.firstOrNull()?.state) {
                WorkInfo.State.ENQUEUED, WorkInfo.State.BLOCKED -> SyncStatus.WAITING
                WorkInfo.State.RUNNING -> SyncStatus.RUNNING
                WorkInfo.State.FAILED -> SyncStatus.FAILED
                else -> SyncStatus.IDLE
            }
        }

    // Repeats every 12 hours, also after the app is closed
    fun schedulePeriodicSync() {
        val request = PeriodicWorkRequestBuilder<SyncMoviesWorker>(SYNC_INTERVAL_HOURS, TimeUnit.HOURS)
            .setInitialDelay(SYNC_INTERVAL_HOURS, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()
        // KEEP: opening the app again does not restart the 12 hour timer
        workManager.enqueueUniquePeriodicWork(PERIODIC_SYNC_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    fun cancelPeriodicSync() {
        workManager.cancelUniqueWork(PERIODIC_SYNC_NAME)
    }

    fun syncNow() {
        val request = OneTimeWorkRequestBuilder<SyncMoviesWorker>()
            .setConstraints(constraints)
            .build()
        workManager.enqueueUniqueWork(SYNC_NOW_NAME, ExistingWorkPolicy.REPLACE, request)
    }
}
