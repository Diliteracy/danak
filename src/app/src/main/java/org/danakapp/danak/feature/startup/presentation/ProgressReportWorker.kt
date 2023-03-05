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

@HiltWorker
class ProgressReportWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parameters: WorkerParameters,
    private val reportUsersProgress: ReportUsersProgress
) : CoroutineWorker(context, parameters) {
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