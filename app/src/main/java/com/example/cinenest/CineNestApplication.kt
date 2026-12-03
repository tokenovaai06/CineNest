package com.example.cinenest

import android.app.Application
import com.example.cinenest.data.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class CineNestApplication : Application() {

    lateinit var container: AppContainer

    // Lives as long as the app process
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        applicationScope.launch {
            if (container.userPreferencesRepository.autoSync.first()) {
                container.syncScheduler.schedulePeriodicSync()
            }
        }
    }
}
