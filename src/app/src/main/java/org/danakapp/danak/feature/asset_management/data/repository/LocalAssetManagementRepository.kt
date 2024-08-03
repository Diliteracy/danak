package org.danakapp.danak.feature.asset_management.data.repository

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.core.cache.AssetsExtraDataManager
import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.danakapp.danak.feature.asset_management.domain.repository.AssetManagementRepository
import org.danakapp.danak.util.md5
import java.net.URI
import javax.inject.Inject

/**
 * This class is responsible for managing local assets.
 * @param assetsExtraDataManager An instance of AssetsExtraDataManager used for storing and managing extra assets data.
 */
class LocalAssetManagementRepository @Inject constructor(
    private val assetsExtraDataManager: AssetsExtraDataManager
) : AssetManagementRepository {
    /**
     * Returns a list of available assets delivery types.
     * @return A list of AssetsDeliveryType objects representing the available delivery types.
     */
    override fun getAvailableAssetsDeliveryTypes(): List<AssetsDeliveryType> {
        return buildList {
            add(AssetsDeliveryType.HTTP2)
            if (BuildConfig.FLAVOR.lowercase().contains("dev")) add(AssetsDeliveryType.DEV)
            if (AssetUtils.isFileExistsInExternalFilesDirectory("${BuildConfig.VERSION_CODE}.zip")) {
                add(AssetsDeliveryType.DEVICE_STORAGE)
            }
        }
    }

    /**
     * Sets the zip file for offline assets installation.
     *
     * @param zipFileURI The URI of the zip file.
     */
    override fun setOfflineAssetsZipFile(zipFileURI: URI) {
        assetsExtraDataManager.offlineZipFileURI = zipFileURI.toString()
    }

    /**
     * Checks if given file's checksum match the required offline assets installation's zip file.
     *
     * @param zipFileURI The URI of the zip file.
     * @return True if the checksum is matched with required one, false otherwise.
     */
    override suspend fun isOfflineAssetsZipFileChecksumMatch(zipFileURI: URI): Boolean {
        val zipFileInputStream =
            AssetUtils.getInputStreamFromContentUri(Uri.parse(zipFileURI.toString()))
                ?: throw Exception("Zip file not found.")

        return withContext(Dispatchers.IO) {
            zipFileInputStream.md5() == BuildConfig.ASSETS_ZIP_FILE_CHECKSUM
        }
    }
}