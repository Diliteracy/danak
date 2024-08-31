package org.danakapp.danak.feature.startup.data.data_source.remote

import org.danakapp.danak.feature.startup.data.data_source.remote.dto.AuthenticationResponse
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.CredentialDto
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.DiagnosticsActivityReportDto
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.ProgressReportDto
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface ProgressMonitoringApiService {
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
     * This method sends a progress report by making a POST request to the "/api/submit-activity" endpoint.
     *
     * @param progressReportDto The ProgressReportDto object containing the progress report data.
     * @return The ProgressReportDto object containing the progress data that is saved on server.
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