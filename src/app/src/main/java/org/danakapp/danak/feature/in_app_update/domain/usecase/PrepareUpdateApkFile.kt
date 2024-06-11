package org.danakapp.danak.feature.in_app_update.domain.usecase

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.onCompletion
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.core.logger.NetworkCallException
import org.danakapp.danak.feature.in_app_update.domain.repository.InAppUpdateRepository
import java.io.File
import javax.inject.Inject

/**
 * A class responsible for preparing the update APK file.
 */
class PrepareUpdateApkFile @Inject constructor(
    private val logger: Logger,
    private val inAppUpdateRepository: InAppUpdateRepository
) {

    /**
     * A class representing the invocation of a channel flow for preparing and downloading update APK files.
     */
    operator fun invoke() = channelFlow {
        try {
            val availableUpdateVersionName = inAppUpdateRepository.getAvailableUpdateVersionName()
            if (availableUpdateVersionName == null) {
                send(State.UpdateUnavailable)
            } else {
                val availableUpdateApkFile =
                    inAppUpdateRepository.getUpdateApkFile(availableUpdateVersionName)
                if (availableUpdateApkFile != null) {
                    send(State.ApkFileReady(availableUpdateApkFile))
                } else {
                    inAppUpdateRepository.downloadUpdateApkFile(availableUpdateVersionName)
                        .onCompletion {
                            if (it != null) {
                                send(State.Error(it))
                            } else {
                                val updateApkFile =
                                    inAppUpdateRepository.getUpdateApkFile(
                                        availableUpdateVersionName
                                    )
                                if (updateApkFile == null) {
                                    send(State.UpdateUnavailable)
                                } else {
                                    send(State.ApkFileReady(updateApkFile))
                                }
                            }
                        }
                        .collectLatest {
                            send(State.DownloadInProgress(progressPercentage = it))
                        }
                }
            }
        } catch (e: NetworkCallException) {
            logger.putEnvironmentValue("Request", e.requestDetails)
            e.responseCode?.let { logger.putEnvironmentValue("Response Code", it.toString()) }
            e.responseMessage?.let { logger.putEnvironmentValue("Response Message", it) }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            send(State.Error(e))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            send(State.Error(e))
        }
    }

    sealed class State {
        data class DownloadInProgress(val progressPercentage: Int) : State()
        data class ApkFileReady(val apkFile: File) : State()
        object UpdateUnavailable : State()
        data class Error(val error: Throwable) : State()
    }
}