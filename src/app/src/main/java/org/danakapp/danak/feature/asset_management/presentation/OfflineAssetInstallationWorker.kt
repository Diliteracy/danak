package org.danakapp.danak.feature.asset_management.presentation

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.takeWhile
import org.danakapp.danak.R
import org.danakapp.danak.feature.asset_management.domain.usecase.InstallAssetsOffline
import org.danakapp.danak.util.throttleLatest


/**
 * Represents a worker class responsible for offline asset installation.
 * This class is used to perform the installation of assets in the background.
 * It is constructed using dependency injection with the help of AssistedInject.
 *
 * @param context The context in which the worker is running.
 * @param parameters The parameters for the worker.
 * @param workManager The WorkManager instance to manage the worker.
 * @param installAssetsOffline The InstallAssetsOffline instance to install assets offline.
 *
 * @throws Exception if there is an error during asset installation.
 */
@HiltWorker
class OfflineAssetInstallationWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parameters: WorkerParameters,
    private val workManager: WorkManager,
    private val installAssetsOffline: InstallAssetsOffline
) : CoroutineWorker(context, parameters) {

    /**
     * This method performs the asset installation work.
     *
     * @return The result of the asset installation work.
     *
     * @throws Exception if there is an error during asset installation.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    override suspend fun doWork(): Result {
        return try {
            var result: Result? = null
            installAssetsOffline()
                .takeWhile { !isStopped }
                .throttleLatest(1000)
                .mapLatest {
                    when (it) {
                        InstallAssetsOffline.State.Preparing -> {
                            notifyPreparingState()
                        }

                        is InstallAssetsOffline.State.Installing -> {
                            notifyInstallingState(it.installedAssetsSize, it.totalAssetsSize)
                        }

                        InstallAssetsOffline.State.Completed -> {
                            result = Result.success()
                            return@mapLatest
                        }

                        is InstallAssetsOffline.State.Failed -> {
                            notifyFailedState(it.throwable)

                            result = Result.failure()
                            return@mapLatest
                        }
                    }
                }
                .flowOn(Dispatchers.Main)
                .collect()
            result ?: Result.failure()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    /**
     * This method is responsible for notifying the user that the asset installation process is in the preparing state.
     */
    private suspend fun notifyPreparingState() {
        val data = Data.Builder()
            .putString(
                "state",
                InstallAssetsOffline.State.Preparing::class.simpleName
            )
            .build()
        setProgress(data)
    }

    /**
     * This method is responsible for notifying the user that the asset installation process is in the installing state and the progress percentage.
     *
     * @param installedAssetsSize The size in bytes of the assets that have already been installed.
     * @param totalAssetsSize The total size in bytes of all assets being installed.
     */
    private suspend fun notifyInstallingState(installedAssetsSize: Long, totalAssetsSize: Long) {
        val data = Data.Builder()
            .putString(
                "state",
                InstallAssetsOffline.State.Installing::class.simpleName
            )
            .putLong("totalAssetsSize", totalAssetsSize)
            .putLong("installedAssetsSize", installedAssetsSize)
            .build()
        setProgress(data)
    }

    /**
     * This method is responsible for notifying the user that the asset installation process has failed.
     *
     * @param throwable The Throwable object containing the error message.
     *
     * @return Nothing
     *
     * @throws Exception if there is an error during the notification process.
     */
    private suspend fun notifyFailedState(throwable: Throwable) {
        val data = Data.Builder()
            .putString(
                "state",
                InstallAssetsOffline.State.Failed::class.simpleName
            )
            .putString("errorMessage", applicationContext.getString(R.string.error_install_assets))
            .build()
        setProgress(data)
    }
}