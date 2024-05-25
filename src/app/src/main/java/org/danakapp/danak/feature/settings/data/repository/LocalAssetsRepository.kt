package org.danakapp.danak.feature.settings.data.repository

import org.danakapp.danak.core.cache.AssetsExtraDataManager
import org.danakapp.danak.feature.settings.domain.repository.AssetsRepository
import javax.inject.Inject

/**
 * The LocalAssetsRepository class is responsible for managing local data about assets.
 */
class LocalAssetsRepository @Inject constructor(
    private val assetsExtraDataManager: AssetsExtraDataManager
) : AssetsRepository {
    override fun removeRequiredAssetsInfo() {
        assetsExtraDataManager.removeAllAssetsFromRequiredAssets()
    }

    override fun setLastRetrievedAssetsInfoVersionCode(versionCode: Int) {
        assetsExtraDataManager.lastRetrievedAssetsInfoVersionCode = versionCode
    }
}