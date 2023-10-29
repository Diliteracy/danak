package org.danakapp.danak.feature.startup.data.repository

import org.danakapp.danak.di.qualifiers.TimeApi
import org.danakapp.danak.feature.startup.data.data_source.remote.CheckTimeApiService
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.CorrectTime
import org.danakapp.danak.feature.startup.domain.repository.CheckTimeRepository
import javax.inject.Inject

class CorrectTimeRepository @Inject constructor(
    @TimeApi private val checkTimeApiService: CheckTimeApiService
) : CheckTimeRepository {

    override suspend fun getCorrectTime(timeZoneId: String): CorrectTime {

        return checkTimeApiService.getCorrectTime(timeZoneId)
    }

}