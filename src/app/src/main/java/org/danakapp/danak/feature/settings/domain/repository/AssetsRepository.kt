package org.danakapp.danak.feature.settings.domain.repository

interface AssetsRepository {
    /**
     * Removes information about required assets which are saved on device.
     */
    fun removeRequiredAssetsInfo()

    /**
     * Sets last retrieved assets info version code on device.
     *
     * @param versionCode The version code to be saved.
     */
    fun setLastRetrievedAssetsInfoVersionCode(versionCode: Int)
}