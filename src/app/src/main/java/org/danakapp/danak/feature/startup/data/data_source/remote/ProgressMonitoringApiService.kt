package org.danakapp.danak.feature.startup.data.data_source.remote

import org.danakapp.danak.feature.startup.data.data_source.remote.dto.DiagnosticsActivityReportDto
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.ProgressReportDto
import retrofit2.http.Body
import retrofit2.http.POST

interface ProgressMonitoringApiService {
    /**
     * This method sends a progress report by making a POST request to the "/api/submit-activity" endpoint.
     *
     * @param progressReportDto The ProgressReportDto object containing the progress report data.
     * @return The ProgressReportDto object containing the progress data that is saved on server.
     */
    @POST("/api/submit-activity")
    suspend fun sendProgressReport(@Body progressReportDto: ProgressReportDto): ProgressReportDto

    // TODO: Change url
    /**
     * This method sends a diagnostics activity report by making a POST request to the "/api/submit-activity" endpoint.
     *
     * @param diagnosticsActivityReportDto Contains activity report data.
     */
    @POST("/api/submit-activity")
    suspend fun sendDiagnosticsActivityReport(@Body diagnosticsActivityReportDto: DiagnosticsActivityReportDto)
}