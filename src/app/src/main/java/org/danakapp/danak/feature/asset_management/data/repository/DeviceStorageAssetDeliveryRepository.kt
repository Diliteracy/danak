package org.danakapp.danak.feature.asset_management.data.repository

import android.net.Uri
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.apache.commons.io.FileUtils
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.core.cache.AssetsExtraDataManager
import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.RequiredAssetsInfoDto
import org.danakapp.danak.feature.asset_management.data.toAssetFile
import org.danakapp.danak.feature.asset_management.data.toAssetInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetListInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.danakapp.danak.feature.asset_management.domain.model.AssetsInstallationState
import org.danakapp.danak.feature.asset_management.domain.repository.AssetDeliveryRepository
import org.danakapp.danak.util.md5
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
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
        val lastRetrievedAssetsInfoVersionCode =
            assetsExtraDataManager.lastRetrievedAssetsInfoVersionCode

        // retrieve assets info from cache if correct cache already exists.
        if (!assetsExtraDataManager.requiredAssets.isNullOrEmpty() &&
            lastRetrievedAssetsInfoVersionCode == currentVersionCode
        ) {
            return AssetListInfo(
                neededAssets = assetsExtraDataManager.neededAssets.map {
                    it.toAssetInfo()
                },
                unneededAssets = assetsExtraDataManager.unneededAssets.map {
                    it.toAssetInfo()
                }
            )
        }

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

        val assetsRootPath = AssetUtils.assetsRoot.absolutePath
        val assetsRootPathLength =
            if (assetsRootPath.endsWith("/")) assetsRootPath.length else assetsRootPath.length + 1

        // determine unneeded asset files on device according to required asset files, then cache it.
        val unneededAssetFiles = determineUnneededAssets(requiredAssetsInfo, assetsRootPathLength)

        assetsExtraDataManager.removeAllAssetsFromUnNeededAssets()
        assetsExtraDataManager.addAssetsToUnneededAssets(
            unneededAssetFiles.map { it.toAssetFile() }
        )

        // determine needed asset files that are not available on device according to
        // required asset files, then cache it.
        val (totalNeededAssetsSize, neededAssetFiles) = determineNeededAssets(
            requiredAssetsInfo,
            assetsRootPath
        )

        assetsExtraDataManager.removeAllAssetsFromNeededAssets()
        assetsExtraDataManager.addAssetsToNeededAssets(
            neededAssetFiles.map { it.toAssetFile() }
        )
        assetsExtraDataManager.totalAssetsSize = totalNeededAssetsSize
        assetsExtraDataManager.installedAssetsSize = 0

        assetsExtraDataManager.lastRetrievedAssetsInfoVersionCode = currentVersionCode

        return AssetListInfo(neededAssets = neededAssetFiles, unneededAssets = unneededAssetFiles)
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

        withContext(Dispatchers.IO) {
            try {
                val zis = ZipInputStream(BufferedInputStream(zipFileInputStream))
                var ze: ZipEntry?
                val buffer = ByteArray(1024)
                var totalBytesRead = assetsExtraDataManager.installedAssetsSize
                val assetsInZip = assets.associateBy {
                    it.path.replaceBefore("/", "${BuildConfig.VERSION_CODE}")
                }

                while (zis.nextEntry.also { ze = it } != null) {
                    val filename = ze!!.name

                    if (ze!!.isDirectory || !assetsInZip.contains(filename)) {
                        continue
                    }

                    val destinationFile = File(AssetUtils.assetsRoot, filename)

                    destinationFile.canonicalFile.parentFile?.mkdirs()

                    val fout = FileOutputStream(destinationFile)
                    var count: Int
                    while (zis.read(buffer).also { count = it } != -1) {
                        fout.write(buffer, 0, count)
                        totalBytesRead += count
                        trySend(
                            AssetsInstallationState.Installing(
                                totalAssetsSize = assetsExtraDataManager.totalAssetsSize,
                                installedAssetsSize = totalBytesRead
                            )
                        )
                    }
                    fout.close()

                    if (destinationFile.md5() != assetsInZip[filename]!!.checksum) {
                        throw Exception("Checksum mismatch.")
                    }

                    assetsExtraDataManager.installedAssetsSize =
                        totalBytesRead
                    val assetInfoPair = assetsInZip[filename]!!.toAssetFile()
                    assetsExtraDataManager.removeAssetFromNeededAssets(assetInfoPair)
                    trySend(
                        AssetsInstallationState.Installing(
                            assetsExtraDataManager.totalAssetsSize,
                            totalBytesRead
                        )
                    )

                    zis.closeEntry()
                }
                zis.close()

                if (!assetsExtraDataManager.neededAssets.isNullOrEmpty()) {
                    throw Exception("Not all needed assets extracted from zip file.")
                }

                assetsExtraDataManager.lastInstalledVersionCode = BuildConfig.VERSION_CODE
                assetsExtraDataManager.installedAssetsSize = 0
                unitExtraDataManager.setShouldUpdateUnitsInDb(true)
                trySend(
                    AssetsInstallationState.Completed
                )
                close()
            } catch (e: IOException) {
                trySend(
                    AssetsInstallationState.Failed(e)
                )
                close()
            }
        }
    }

    /**
     * Deletes the unneeded assets from the device.
     */
    override suspend fun deleteAssets(assets: List<AssetInfo>) {
        withContext(Dispatchers.IO) {
            assets.forEach {
                val file = File(it.path)
                file.delete()
                val asset = it.toAssetFile()
                assetsExtraDataManager.removeAssetFromUnneededAssets(asset)
            }
        }
    }

    /**
     * Determines unneeded asset files on device according to required asset files.
     *
     * @param requiredAssetsInfo The required assets' info.
     * @param assetsRootPathLength The length of assets root path on device.
     *
     * @return List of asset info that are unneeded.
     */
    private suspend fun determineUnneededAssets(
        requiredAssetsInfo: RequiredAssetsInfoDto,
        assetsRootPathLength: Int
    ): List<AssetInfo> {
        val unneededAssetFiles = mutableListOf<AssetInfo>()
        withContext(Dispatchers.IO) {
            val availableFiles = FileUtils
                .listFiles(AssetUtils.assetsRoot, null, true)
            val requiredFilesPaths =
                requiredAssetsInfo.files.map { it.path.substringAfter("/") }.toSet()

            availableFiles.asSequence()
                .map { it.absolutePath }
                .filter { it.substring(assetsRootPathLength) !in requiredFilesPaths }
                .mapTo(unneededAssetFiles) { filePath ->
                    AssetInfo(
                        checksum = "",
                        path = filePath,
                        size = 0
                    )
                }
        }
        return unneededAssetFiles
    }

    /**
     * Determines needed asset files on device according to required asset files.
     *
     * @param requiredAssetsInfo The required assets' info.
     * @param assetsRootPath The assets root path on device.
     *
     * @return A Pair consisting a Long that is totalNeededAssetsSize and a list of AssetInfo that is needed assets.
     */
    private suspend fun determineNeededAssets(
        requiredAssetsInfo: RequiredAssetsInfoDto,
        assetsRootPath: String
    ): Pair<Long, List<AssetInfo>> {
        val mutex = Mutex() // For thread-safe operations on shared variables
        val fileChecker = CoroutineScope(Dispatchers.IO)

        var totalNeededAssetsSize = 0L
        val neededAssetFiles = mutableListOf<AssetInfo>()

        requiredAssetsInfo.files.asSequence()
            .map { assetFile ->
                assetFile to File(assetsRootPath, assetFile.path.substringAfter("/"))
            }
            .toList() // To fix the size of the sequence for concurrent processing
            .map { (assetFile, file) ->
                fileChecker.async {
                    val fileNeedsUpdate = withContext(Dispatchers.IO) {
                        !file.exists() || file.md5() != assetFile.checksum
                    }
                    if (fileNeedsUpdate) {
                        mutex.withLock {
                            totalNeededAssetsSize += assetFile.size
                            neededAssetFiles.add(assetFile.toAssetInfo())
                        }
                    }
                }
            }.forEach { it.await() } // Wait for all coroutines to complete
        fileChecker.coroutineContext.cancelChildren()

        return Pair(totalNeededAssetsSize, neededAssetFiles)
    }
}