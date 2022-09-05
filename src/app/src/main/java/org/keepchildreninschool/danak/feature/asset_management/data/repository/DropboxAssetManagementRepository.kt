package org.keepchildreninschool.danak.feature.asset_management.data.repository

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.keepchildreninschool.danak.core.cache.UnitExtraDataManager
import org.keepchildreninschool.danak.core.download.AssetManager
import org.keepchildreninschool.danak.feature.asset_management.data.model.AssetsDownloadStatus
import org.keepchildreninschool.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.keepchildreninschool.danak.feature.asset_management.domain.repository.AssetManagementRepository
import javax.inject.Inject

class DropboxAssetManagementRepository @Inject constructor(
    private val assetManager: AssetManager,
    private val unitExtraDataManager: UnitExtraDataManager
) : AssetManagementRepository {
    override fun getAssetsDeliveryType() =
        AssetsDeliveryType.values().firstOrNull { it.value == assetManager.assetType }
            ?: AssetsDeliveryType.DOWNLOAD

    override fun isAssetsAvailableOnDevice(): Boolean {
        val lastBundle = assetManager.service.lastBundle
        if (lastBundle == null || lastBundle.version < assetManager.versionCode)
            return false
        val items = assetManager.service.getItems(assetManager.versionCode, false)
        return items.isEmpty() && !unitExtraDataManager.shouldUpdateUnitsInDb()
    }

    override fun isOfflineInstallationAvailable(): Boolean {
        val undoneItems = assetManager.service.getItems(assetManager.versionCode, false)
        val lastBundle = assetManager.service.lastBundle

        val isBatchFolderExists = assetManager.externalBatchFolder.exists()
        val isBatchFolderNeeded = lastBundle == null // first time installing the app
                || lastBundle.version < assetManager.versionCode // updating
                || (lastBundle.version == assetManager.versionCode && undoneItems.size > 0) // install started before, but it didn't finish

        return isBatchFolderExists && isBatchFolderNeeded
    }

    override fun startOfflineInstallation(): Flow<AssetsDownloadStatus> {
        var status = AssetsDownloadStatus()
        return callbackFlow {
            assetManager.startOfflineInstallation(
                {
                    launch {
                        status = status.copy(isCurrentItemDone = true)
                        send(status)
                    }
                }, {
                    if (it)
                        launch {
                            status = status.copy(isAllItemsDone = true)
                            send(status)
                        }
                    else
                        launch {
                            status = status.copy(errors = arrayListOf(""))
                            send(status)
                        }
                }, {
                    launch {
                        status = status.copy(currentItemProgress = it, isCurrentItemDone = false)
                        send(status)
                    }
                }, {
                    launch {
                        status = status.copy(totalItems = it)
                        send(status)
                    }
                }, {
                    launch {
                        status = status.copy(doneItems = it)
                        send(status)
                    }
                }, {
                    launch {
                        status = status.copy(errors = it)
                        send(status)
                    }
                }
            )
            awaitClose {

            }
        }
    }

    override fun startOnlineInstallation(): Flow<AssetsDownloadStatus> {
        var status = AssetsDownloadStatus()
        return callbackFlow {
            assetManager.startOnlineInstallation(
                {
                    launch {
                        status = status.copy(isCurrentItemDone = true)
                        send(status)
                    }
                }, {
                    if (it)
                        launch {
                            status = status.copy(isAllItemsDone = true)
                            send(status)
                        }
                    else
                        launch {
                            status = status.copy(errors = arrayListOf(""))
                            send(status)
                        }
                }, {
                    launch {
                        status = status.copy(currentItemProgress = it, isCurrentItemDone = false)
                        send(status)
                    }
                }, {
                    launch {
                        status = status.copy(totalItems = it)
                        send(status)
                    }
                }, {
                    launch {
                        status = status.copy(doneItems = it)
                        send(status)
                    }
                }, {
                    launch {
                        status = status.copy(errors = it)
                        send(status)
                    }
                }
            )
            awaitClose {

            }
        }
    }
}