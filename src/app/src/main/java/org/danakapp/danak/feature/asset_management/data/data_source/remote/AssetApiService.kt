package org.danakapp.danak.feature.asset_management.data.data_source.remote

import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.AssetDownloaderAuthenticationResponse
import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.AssetDownloaderCredentialDto
import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.RequiredAssetsInfoDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * This interface represents the API service for remote asset management data source in the application.
 * It defines the endpoints for authenticating the asset downloader and retrieving assets information.
 */
interface AssetApiService {

    /**
     * Authenticates the asset downloader with the provided credentials.
     *
     * @param assetDownloaderCredentialDto The DTO containing the credentials for the asset downloader.
     *
     * @return The authentication response containing the access token.
     */
    @POST("/api/authenticate")
    suspend fun authenticateAssetDownloader(
        @Body assetDownloaderCredentialDto: AssetDownloaderCredentialDto
    ): AssetDownloaderAuthenticationResponse


    /**
     * Retrieves required asset information from the remote data source.
     * Uses Retrofit for HTTP requests and responses.
     *
     * @param token The access token for authentication. Must not be null or empty.
     * @param versionCode The version code for the assets to be retrieved. Must be a positive integer.
     *
     * @return The DTO containing the assets information.
     */
    @GET("/api/download-assets")
    suspend fun getAssetsInfo(
        @Header("Authorization") token: String,
        @Query("version") versionCode: Int,
        @Query("shouldIncludeSize") shouldIncludeSize: Boolean = true
    ): RequiredAssetsInfoDto
}