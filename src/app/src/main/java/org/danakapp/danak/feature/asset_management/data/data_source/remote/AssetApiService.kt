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
/**
 * This interface represents the API service for remote asset management data source in the application.
 * It defines the endpoints for authenticating the asset downloader, retrieving asset information for first installation and updating assets.
 * It uses Retrofit for HTTP requests and responses.
 *
 * @since 1.0
 */
interface AssetApiService {

    /**
     * Authenticates the asset downloader with the provided credentials.
     *
     * @param assetDownloaderCredentialDto The DTO containing the credentials for the asset downloader.
     *
     * @return The authentication response containing the access token.
     *
     * @since 1.0
     */
    @POST("/api/authenticate")
    suspend fun authenticateAssetDownloader(
        @Body assetDownloaderCredentialDto: AssetDownloaderCredentialDto
    ): AssetDownloaderAuthenticationResponse


    /**
     * Retrieves asset information from the remote data source for first installation.
     * Uses Retrofit for HTTP requests and responses.
     *
     * @param token The access token for authentication. Must not be null or empty.
     * @param versionCode The version code for the assets to be retrieved for first installation. Must be a positive integer.
     *
     * @return The DTO containing the asset information for first installation.
     *
     * @throws IllegalArgumentException if the token is null or empty or if the versionCode is not a positive integer.
     *
     * @since 1.0
     */
    @GET("/api/download-assets")
    suspend fun getAssetsInfo(
        @Header("Authorization") token: String,
        @Query("version") versionCode: Int
    ): FirstInstallationAssetsInfoDto


    /**
     * Retrieves asset information from the remote data source for updating assets.
     * Uses Retrofit for HTTP requests and responses.
     *
     * @param token The access token for authentication. Must not be null or empty.
     * @param fromVersionCode The version code for the assets to be updated from. Must be a positive integer.
     * @param toVersionCode The version code for the assets to be updated to. Must be a positive integer.
     *
     * @return The DTO containing the asset information for updating assets.
     *
     * @throws IllegalArgumentException if the token is null or empty or if the fromVersionCode or toVersionCode is not a positive integer.
     *
     * @since 1.0
     */
    @GET("/api/update-assets")
    suspend fun getAssetsInfo(
        @Header("Authorization") token: String,
        @Query("fromVersion") fromVersionCode: Int,
        @Query("toVersion") toVersionCode: Int,
    ): UpdateAssetsInfoDto
}