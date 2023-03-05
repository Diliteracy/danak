package org.danakapp.danak.feature.startup.data.data_source.remote

import org.danakapp.danak.feature.startup.data.data_source.remote.dto.ProgressReportDto
import retrofit2.http.Body
import retrofit2.http.POST

interface ProgressMonitoringApiService {
    @POST("/api/submit-activity")
    suspend fun sendProgressReport(@Body progressReportDto: ProgressReportDto)
}