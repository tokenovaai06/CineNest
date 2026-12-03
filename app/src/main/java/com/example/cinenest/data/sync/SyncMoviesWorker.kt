package com.example.cinenest.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.cinenest.CineNestApplication
import java.io.IOException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

private const val MAX_ATTEMPTS = 3

// Background task: downloads the newest popular movies into Room, so they are
// there even if the user opens the app later without internet.
class SyncMoviesWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as CineNestApplication).container
        return try {
            // Only page 1 is updated. Pages the user already scrolled to stay in the database.
            container.movieRepository.loadPopularPage(1)
            container.userPreferencesRepository.setLastSyncTime(System.currentTimeMillis())
            Result.success()
        } catch (e: IOException) {
            retryOrFail(e)
        } catch (e: HttpException) {
            retryOrFail(e)
        } catch (e: SerializationException) {
            retryOrFail(e)
        }
    }

    private fun retryOrFail(error: Exception): Result =
        if (shouldRetry(error, runAttemptCount)) Result.retry() else Result.failure()
}

// Network problems and server errors can disappear by themselves, a wrong API key cannot.
// attempt starts at 0.
fun shouldRetry(error: Exception, attempt: Int): Boolean {
    if (attempt >= MAX_ATTEMPTS - 1) return false
    return when (error) {
        is IOException -> true
        is HttpException -> error.code() == 429 || error.code() >= 500
        else -> false
    }
}
