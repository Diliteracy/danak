package org.danakapp.danak.feature.startup.presentation

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import org.danakapp.danak.core.Resource
import org.danakapp.danak.feature.startup.domain.usecase.ReportUsersProgress

/**
 * This class represents a worker for reporting users' progress.
 *
 * It is annotated with @HiltWorker to enable dependency injection using Hilt.
 *
 * @param context The context of the worker.
 * @param parameters The parameters for the worker.
 * @param reportUsersProgress The use case for reporting users' progress.
 * @see CoroutineWorker
 * @see HiltWorker
 */
@HiltWorker
class ProgressReportWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parameters: WorkerParameters,
    private val reportUsersProgress: ReportUsersProgress
) : CoroutineWorker(context, parameters) {

    /**
     * Performs the actual work of the worker.
     *
     * This method is called by the WorkManager to execute the worker's task.
     * It retrieves the device ID using the [Settings.Secure.ANDROID_ID] and reports users' progress
     * using the [reportUsersProgress] use case.
     *
     * @return The result of the worker's execution.
     *         Returns [Result.success] if the reporting of users' progress is successful.
     *         Returns [Result.retry] if an error occurs during the reporting.
     * @see CoroutineWorker
     * @see ReportUsersProgress
     * @see Result
     */
    @SuppressLint("HardwareIds")
    override suspend fun doWork(): Result {
        val deviceId = Settings.Secure
            .getString(applicationContext.contentResolver, Settings.Secure.ANDROID_ID)
        return when (reportUsersProgress(deviceId)) {
            is Resource.Error -> {
                Result.retry()
            }
            is Resource.Success -> {
                Result.success()
            }
            else -> {
                Result.retry()
            }
        }
    }
}