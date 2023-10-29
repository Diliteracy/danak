package org.danakapp.danak.feature.startup.data.data_source.remote

import org.danakapp.danak.feature.startup.data.data_source.remote.dto.CorrectTime
import retrofit2.http.GET

interface CheckTimeApiService {

    @GET("Asia/Tehran")
    suspend fun getCorrectTime(): CorrectTime
}