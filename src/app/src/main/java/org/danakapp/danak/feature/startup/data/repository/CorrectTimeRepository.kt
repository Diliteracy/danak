package org.danakapp.danak.feature.startup.data.repository

import org.danakapp.danak.di.qualifiers.TimeApi
import org.danakapp.danak.feature.startup.data.data_source.remote.CheckTimeApiService
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.CorrectTime
import org.danakapp.danak.feature.startup.domain.repository.CheckTimeRepository
import javax.inject.Inject

/**
 *This is a Kotlin class called "CorrectTimeRepository" that is annotated with "@Inject" constructor.
 *It has a private property called "checkTimeApiService" of type "CheckTimeApiService".

 *The "CorrectTimeRepository" class implements the "CheckTimeRepository" interface and provides an implementation for the "getCorrectTime" function.
 *It calls the "getCorrectTime" function of the "checkTimeApiService" property with the "timeZoneId" parameter and returns the response.

 *The "getCorrectTime" function is a suspend function that returns a "CorrectTime" object.
 *It may involve making an API call to a server or database to retrieve the correct time.
 */
class CorrectTimeRepository @Inject constructor(
    @TimeApi private val checkTimeApiService: CheckTimeApiService
) : CheckTimeRepository {

    override suspend fun getCorrectTime(timeZoneId: String): CorrectTime {

        return checkTimeApiService.getCorrectTime(timeZoneId)
    }

}