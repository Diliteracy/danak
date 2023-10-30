package org.danakapp.danak.feature.startup.data.data_source.remote

import org.danakapp.danak.feature.startup.data.data_source.remote.dto.CorrectTime
import retrofit2.http.GET
import retrofit2.http.Path

/**
 *This is an interface called "CheckTimeApiService" that defines a suspend function called "getCorrectTime" that
takes a "String" parameter called "timeZoneId" and returns a "CorrectTime" object.

 *The "getCorrectTime" function is annotated with "@GET" and "@Path" annotations.
 *The "@GET" annotation specifies the HTTP GET method and the "{timeZone}" parameter in the URL path.
 *The "@Path" annotation specifies the path variable "timeZoneId" in the URL path.

 *The "getCorrectTime" function is used to retrieve the correct time for a given time zone ID.
It may involve making an API call to a server or database to retrieve the correct time.
 */
interface CheckTimeApiService {

    @GET("{timeZone}")
    suspend fun getCorrectTime(@Path("timeZone") timeZoneId: String): CorrectTime
}