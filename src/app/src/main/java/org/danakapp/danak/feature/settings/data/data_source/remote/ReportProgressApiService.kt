package org.danakapp.danak.feature.settings.data.data_source.remote

import org.danakapp.danak.feature.settings.data.data_source.remote.dto.ProgressReportDto
import org.danakapp.danak.feature.settings.data.data_source.remote.dto.DiagnosticsActivityReportDto
import org.danakapp.danak.feature.settings.data.data_source.remote.dto.AuthenticationResponse
import org.danakapp.danak.feature.settings.data.data_source.remote.dto.CredentialDto
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface ReportProgressApiService {
    /**
     * Authenticates the report progress service with the provided credentials.
     *
     * @param credentialDto The DTO containing the credentials for the report progress service.
     *
     * @return The authentication response containing the access token.
     */
    @POST("/api/authenticate")
    suspend fun authenticate(
        @Body credentialDto: CredentialDto
    ): AuthenticationResponse

    /**
     * * Sends a progress report by making a POST request to the "/api/submit-activity" endpoint.
     * This method is executed within a coroutine and suspends until a response is received.
     *
     * @param progressReportDto The progress report data to be sent.
     * @return A response object containing the result of the request.
     * @throws IOException If an I/O error occurs during the request.
     */
    @POST("/api/submit-activity")
    suspend fun sendProgressReport(@Body progressReportDto: ProgressReportDto): ProgressReportDto

    /**
     * This method sends a diagnostics activity report by making a POST request to the "/api/diagnostics/submit-diagnostic" endpoint.
     *
     * @param token The authorization token.
     * @param diagnosticsActivityReportDto Contains activity report data.
     */
    @POST("/api/diagnostics/submit-diagnostic")
    suspend fun sendDiagnosticsActivityReport(@Header("Authorization") token: String, @Body diagnosticsActivityReportDto: DiagnosticsActivityReportDto)
}