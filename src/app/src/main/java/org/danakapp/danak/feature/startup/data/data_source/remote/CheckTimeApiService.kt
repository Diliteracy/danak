package org.danakapp.danak.feature.startup.data.data_source.remote

import org.danakapp.danak.feature.startup.data.data_source.remote.dto.CorrectTime
import retrofit2.http.GET
import retrofit2.http.Path

interface CheckTimeApiService {

    @GET("{timeZone}")
    suspend fun getCorrectTime(@Path("timeZone") timeZoneId:String): CorrectTime
}