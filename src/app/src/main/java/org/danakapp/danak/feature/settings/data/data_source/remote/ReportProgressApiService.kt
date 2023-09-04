package org.danakapp.danak.feature.settings.data.data_source.remote

import org.danakapp.danak.feature.settings.data.data_source.remote.dto.ProgressReportDto
import retrofit2.http.Body
import retrofit2.http.POST

interface ReportProgressApiService {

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
}