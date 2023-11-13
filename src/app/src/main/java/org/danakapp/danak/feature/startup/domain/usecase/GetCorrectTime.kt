package org.danakapp.danak.feature.startup.domain.usecase

import android.util.Log
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.CorrectTime
import org.danakapp.danak.feature.startup.domain.repository.CheckTimeRepository
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

/**
 *This class called "GetCorrectTime" that is annotated with "@Inject" constructor.
It has two private properties, "logger" and "checkTimeRepository",
which are of type "Logger" and "CheckTimeRepository", respectively.
The class also has a public function called "invoke" that takes a "String" parameter called "timeZoneId".

 *The "invoke" function is a suspend function that returns a "State" object.
It calls the "getCorrectTime" function of the "checkTimeRepository" property with the "timeZoneId" parameter and
returns a "State.Success" object with the response if the operation is successful.
If an exception is thrown during the operation, it logs the error using the "logger" property and returns a "State.Error" object with the exception.

 *The "State" class is a sealed class that has two subclasses,
"Success" and "Error". The "Success" class has a property called "correctTime" of type "CorrectTime?" and
the "Error" class has a property called "error" of type "Throwable".

 */
class GetCorrectTime @Inject constructor(
    private val logger: Logger,
    private val checkTimeRepository: CheckTimeRepository
) {

    suspend operator fun invoke(timeZoneId: String): State {
        return try {
            val response = checkTimeRepository.getCorrectTime(timeZoneId)

            State.Success(response)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Error(e)
        }
    }

    sealed class State {
        data class Success(val correctTime: CorrectTime?) : State()
        data class Error(val error: Throwable) : State()
    }
}