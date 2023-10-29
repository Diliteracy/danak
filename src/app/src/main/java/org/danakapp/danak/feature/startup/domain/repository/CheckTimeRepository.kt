package org.danakapp.danak.feature.startup.domain.repository

import org.danakapp.danak.feature.startup.data.data_source.remote.dto.CorrectTime

interface CheckTimeRepository {
    suspend fun getCorrectTime(timeZoneId: String): CorrectTime
}