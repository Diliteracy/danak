package org.danakapp.danak.feature.startup.data.data_source.remote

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
}