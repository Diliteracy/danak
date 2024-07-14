package org.danakapp.danak.feature.user_management.data.data_source

import org.danakapp.danak.feature.user_management.data.data_source.remote.dto.AuthenticationResponse
import org.danakapp.danak.feature.user_management.data.data_source.remote.dto.CredentialDto
import org.danakapp.danak.feature.user_management.data.data_source.remote.dto.UserActivitiesDto
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface RecoveryUserService {
    /**
     * Authenticates the recovery service with the provided credentials.
     *
     * @param credentialDto The DTO containing the credentials for the recovery service.
     *
     * @return The authentication response containing the access token.
     */
    @POST("/api/authenticate")
    suspend fun authenticateAssetDownloader(
        @Body credentialDto: CredentialDto
    ): AuthenticationResponse

    /**
     * Recover an user from the server.
     *
     * @param recoveryPhrase The recovery phrase that is needed for recovering user from server.
     */
    // TODO: remove android id
    @POST("/api/tablet-users/consume-recovery-phrase")
    suspend fun recoverUser(
        @Header("Authorization") token: String,
        @Query("androidId") ai: String,
        @Query("recoveryPhrase") recoveryPhrase: String
    ): UserActivitiesDto
}