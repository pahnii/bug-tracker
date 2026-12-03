
package com.example.bugtracker.worker

import android.content.Context
import androidx.work.*
import com.example.bugtracker.BugTrackerApp
import java.io.IOException
import java.util.concurrent.TimeUnit
import retrofit2.HttpException

class IssueSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {

        val repository =
            (applicationContext as BugTrackerApp)
                .repository

        return try {

            repository.synchronize()

            Result.success()

        } catch (e: IOException) {

            Result.retry()

        } catch (e: HttpException) {

            when (e.code()) {

                408, 429, in 500..599 ->
                    Result.retry()

                else ->
                    Result.failure()
            }
        }
    }
}

fun scheduleIssueSync(context: Context) {

    val constraints = Constraints.Builder()
        .setRequiredNetworkType(
            NetworkType.CONNECTED
        )
        .build()

    val request =
        OneTimeWorkRequestBuilder<IssueSyncWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                30,
                TimeUnit.SECONDS
            )
            .build()

    WorkManager.getInstance(context)
        .enqueueUniqueWork(
            "issue_sync",
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            request
        )
}
