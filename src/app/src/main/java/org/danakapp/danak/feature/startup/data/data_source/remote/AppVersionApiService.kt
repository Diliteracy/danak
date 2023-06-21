package org.danakapp.danak.feature.startup.data.data_source.remote

import org.danakapp.danak.feature.startup.data.data_source.remote.dto.AppVersionDto
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.AuthenticationResponse
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.CredentialDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface AppVersionApiService {
    @POST("/api/authenticate")
    suspend fun authenticate(
        @Body credentialDto: CredentialDto
    ): AuthenticationResponse

    @GET("/api/versions/last")
    suspend fun getLastAvailableAppVersion(@Header("Authorization") token: String): AppVersionDto
}