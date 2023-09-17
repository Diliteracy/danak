package org.danakapp.danak.feature.startup.data.data_source.remote

import org.danakapp.danak.feature.startup.data.data_source.remote.dto.AppVersionDto
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.AuthenticationResponse
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.CredentialDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface AppVersionApiService {
    /**
     * Authenticates the user by making a POST request to the "/api/authenticate" endpoint.
     *
     * @param credentialDto The CredentialDto object containing the user's credentials.
     * @return An AuthenticationResponse object representing the authentication response.
     */
    @POST("/api/authenticate")
    suspend fun authenticate(
        @Body credentialDto: CredentialDto
    ): AuthenticationResponse

    /**
     * Retrieves the last available app version by making a GET request to the "/api/versions/last" endpoint.
     *
     * @param token The authorization token.
     * @return An AppVersionDto object representing the last available app version.
     */
    @GET("/api/versions/last")
    suspend fun getLastAvailableAppVersion(@Header("Authorization") token: String): AppVersionDto
}