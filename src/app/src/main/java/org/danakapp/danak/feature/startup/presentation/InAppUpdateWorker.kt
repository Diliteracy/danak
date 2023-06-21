package org.danakapp.danak.feature.startup.presentation

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import org.danakapp.danak.feature.startup.domain.usecase.GetLastAvailableAppVersion

@HiltWorker
class InAppUpdateWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parameters: WorkerParameters,
    private val getLastAvailableAppVersion: GetLastAvailableAppVersion
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        return when (getLastAvailableAppVersion()) {
            GetLastAvailableAppVersion.State.Success -> {
                Result.success()
            }
            is GetLastAvailableAppVersion.State.Error -> {
                Result.retry()
            }
        }
    }
}