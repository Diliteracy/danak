package org.danakapp.danak.feature.asset_management.data.repository

import android.net.Uri
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.core.cache.AssetsExtraDataManager
import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.RequiredAssetsInfoDto
import org.danakapp.danak.feature.asset_management.data.toAssetFile
import org.danakapp.danak.feature.asset_management.domain.model.AssetInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetListInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.danakapp.danak.feature.asset_management.domain.model.AssetsInstallationState
import org.danakapp.danak.feature.asset_management.domain.repository.AssetDeliveryRepository
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import javax.inject.Inject

/**
 * A class that represents the device storage asset delivery repository.
 * This class is responsible for managing assets stored on the device, such as retrieving asset information, installing needed assets, and deleting unneeded assets.
 *
 * @property assetsExtraDataManager The manager for handling extra data related to assets.
 * @property unitExtraDataManager The manager for handling extra data related to units.
 */
class DeviceStorageAssetDeliveryRepository @Inject constructor(
    private val assetsExtraDataManager: AssetsExtraDataManager,
    private val unitExtraDataManager: UnitExtraDataManager
) : AssetDeliveryRepository {

    /**
     * Returns the type of assets delivery used by this repository.
     *
     * @return The device storage assets delivery type.
     */
    override fun getAssetsDeliveryType() = AssetsDeliveryType.DEVICE_STORAGE

    /**
     * Retrieves asset information for needed and unneeded assets stored on the device.
     *
     * @return object containing information about the assets.
     */
    override suspend fun retrieveAssetsInfo(): AssetListInfo {
        val currentVersionCode = BuildConfig.VERSION_CODE

        val assetsInfoString = AssetUtils.readTextFileFromApkAssets(
            fileName = "D_$currentVersionCode.json"
        ) ?: throw Exception("Assets info json file not found.")
        val gson = Gson()
        val type = object : TypeToken<RequiredAssetsInfoDto>() {}.type
        val requiredAssetsInfo = gson.fromJson<RequiredAssetsInfoDto>(assetsInfoString, type)

        assetsExtraDataManager.removeAllAssetsFromRequiredAssets()
        assetsExtraDataManager.addAssetsToRequiredAssets(
            requiredAssetsInfo.files.map {
                it.toAssetFile()
            }
        )

        assetsExtraDataManager.lastRetrievedAssetsInfoVersionCode = -1
        assetsExtraDataManager.totalAssetsSize = requiredAssetsInfo.size
        assetsExtraDataManager.installedAssetsSize = 0

        // when installing assets from device storage we do not care about what is needed or not
        // all assets will be replaced with assets that are already on device
        return AssetListInfo(neededAssets = emptyList(), unneededAssets = emptyList())
    }

    /**
     * Installs the needed assets on the device.
     */
    override suspend fun installAssets(assets: List<AssetInfo>) = channelFlow {
        val zipFileInputStream = assetsExtraDataManager.offlineZipFileURI?.let {
            AssetUtils.getInputStreamFromContentUri(
                Uri.parse(assetsExtraDataManager.offlineZipFileURI)
            )
        } ?: throw Exception("Zip file not found.")

        coroutineScope {
            withContext(Dispatchers.IO) {
                var zis: ZipInputStream? = null
                try {
                    zis = ZipInputStream(BufferedInputStream(zipFileInputStream))
                    var ze: ZipEntry?
                    val buffer = ByteArray(1024)
                    var totalBytesRead = 0L

                    while (zis.nextEntry.also { ze = it } != null && isActive) {
                        if (ze!!.isDirectory) {
                            continue
                        }

                        val filename = ze!!.name.substringAfter("/")
                        val destinationFile = File(AssetUtils.assetsRoot, filename)

                        destinationFile.canonicalFile.parentFile?.mkdirs()

                        FileOutputStream(destinationFile).use { fout ->
                            var count: Int
                            while (zis.read(buffer).also { count = it } != -1 && isActive) {
                                fout.write(buffer, 0, count)
                                totalBytesRead += count
                                trySend(
                                    AssetsInstallationState.Installing(
                                        totalAssetsSize = assetsExtraDataManager.totalAssetsSize,
                                        installedAssetsSize = totalBytesRead
                                    )
                                )
                            }
                        }

                        zis.closeEntry()
                    }
                    zis.close()

                    if (isActive) {
                        assetsExtraDataManager.lastInstalledVersionCode = BuildConfig.VERSION_CODE
                        assetsExtraDataManager.installedAssetsSize = 0
                        assetsExtraDataManager.removeAllAssetsFromNeededAssets()
                        unitExtraDataManager.setShouldUpdateUnitsInDb(true)
                        trySend(
                            AssetsInstallationState.Completed
                        )
                        close()
                    }
                } catch (e: Exception) {
                    trySend(
                        AssetsInstallationState.Failed(e)
                    )
                    close()
                } finally {
                    zis?.close()
                }
            }
        }
    }

    /**
     * Deletes the unneeded assets from the device.
     */
    override suspend fun deleteAssets(assets: List<AssetInfo>) {
        withContext(Dispatchers.IO) {
            // delete all asset files on device
            AssetUtils.assetsRoot.deleteRecursively()
            AssetUtils.assetsRoot.mkdirs()

            assetsExtraDataManager.removeAllAssetsFromUnNeededAssets()
        }
    }
}