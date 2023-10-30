package org.danakapp.danak.feature.startup.domain.repository

import org.danakapp.danak.feature.startup.data.data_source.remote.dto.CorrectTime

/**
 * This is an interface called "CheckTimeRepository" that defines a suspend function
called "getCorrectTime" that takes a "String" parameter called "timeZoneId" and returns a "CorrectTime" object.

 *The "getCorrectTime" function is used to retrieve the correct time for a given time zone ID.
It may involve making an API call to a server or database to retrieve the correct time.
 */

interface CheckTimeRepository {
    suspend fun getCorrectTime(timeZoneId: String): CorrectTime
}