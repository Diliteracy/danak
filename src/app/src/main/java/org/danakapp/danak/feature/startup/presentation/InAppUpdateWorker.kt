package org.danakapp.danak.feature.startup.presentation

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import org.danakapp.danak.feature.startup.domain.usecase.GetLastAvailableAppVersion

/**
 * This class represents a worker for performing in-app updates.
 *
 * It is annotated with @HiltWorker to enable dependency injection using Hilt.
 *
 * @param context The context of the worker.
 * @param parameters The parameters for the worker.
 * @param getLastAvailableAppVersion The use case for retrieving the last available app version.
 * @see CoroutineWorker
 * @see HiltWorker
 */
@HiltWorker
class InAppUpdateWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parameters: WorkerParameters,
    private val getLastAvailableAppVersion: GetLastAvailableAppVersion
) : CoroutineWorker(context, parameters) {

    /**
     * Performs the actual work of the worker.
     *
     * This method is called by the WorkManager to execute the worker's task.
     * It calls the [getLastAvailableAppVersion] use case to retrieve the last available app version.
     *
     * @return The result of the worker's execution.
     *         Returns [Result.success] if the last available app version retrieval is successful.
     *         Returns [Result.retry] if an error occurs during the retrieval.
     * @see CoroutineWorker
     * @see GetLastAvailableAppVersion
     * @see Result
     */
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