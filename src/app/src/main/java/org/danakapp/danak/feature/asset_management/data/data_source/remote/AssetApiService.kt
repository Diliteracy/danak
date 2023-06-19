package org.danakapp.danak.feature.asset_management.data.data_source.remote

import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.AssetDownloaderAuthenticationResponse
import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.AssetDownloaderCredentialDto
import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.FirstInstallationAssetsInfoDto
import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.UpdateAssetsInfoDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface AssetApiService {
    @POST("/api/authenticate")
    suspend fun authenticateAssetDownloader(
        @Body assetDownloaderCredentialDto: AssetDownloaderCredentialDto
    ): AssetDownloaderAuthenticationResponse

    @GET("/api/download-assets")
    suspend fun getAssetsInfo(
        @Header("Authorization") token: String,
        @Query("version") versionCode: Int
    ): FirstInstallationAssetsInfoDto

    @GET("/api/update-assets")
    suspend fun getAssetsInfo(
        @Header("Authorization") token: String,
        @Query("fromVersion") fromVersionCode: Int,
        @Query("toVersion") toVersionCode: Int,
    ): UpdateAssetsInfoDto
}