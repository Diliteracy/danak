package org.danakapp.danak.feature.startup.domain.usecase

import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.CorrectTime
import org.danakapp.danak.feature.startup.domain.repository.CheckTimeRepository
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class GetCorrectTime @Inject constructor(
    private val logger: Logger,
    private val checkTimeRepository: CheckTimeRepository
) {

    suspend operator fun invoke(timeZoneId: String): Resource<CorrectTime?> {
        return try {
            val response =checkTimeRepository.getCorrectTime(timeZoneId)
            Resource.Success(response)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_getting_correct_time))
        }
    }

}