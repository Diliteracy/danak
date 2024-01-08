package org.danakapp.danak.feature.settings.domain.usecase

import kotlinx.coroutines.CancellationException
import org.apache.commons.lang3.StringUtils
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.settings.domain.repository.UserListRepository
import javax.inject.Inject
import kotlin.math.ceil

/**
 * This class represents a use case for validating an explorer password.
 *
 * @param logger The logger instance used for error reporting.
 * @param userListRepository The repository for accessing user List data.
 */
class ValidateExplorerPassword @Inject constructor(
    private val logger: Logger,
    private val userListRepository: UserListRepository
) {

    /**
     * Validates an explorer password.
     *
     * @param password The explorer password to validate.
     * @param activeListId The ID of the active list for validation.
     * @param unitCountPerSession The number of units per session for calculating the total number of pages.
     * @return State object indicating the result of the validation process.
     */
    suspend operator fun invoke(
        password: String,
        activeListId: Long,
        unitCountPerSession: Int
    ): State {
        return try {
            val unitsCount = userListRepository.getUnitsCount(activeListId)
            val pagesCount = ceil((unitsCount / unitCountPerSession).toDouble()).toInt()
            val pageNumber = password.substring(8)
            when {
                pageNumber.isEmpty() ->
                    State.PageNumberIsEmpty
                !StringUtils.isNumeric(pageNumber) ->
                    State.PageNumberIsNotNumeric
                Integer.parseInt(pageNumber) <= 0 ->
                    State.PageNumberIsLessThanOne
                Integer.parseInt(pageNumber) > pagesCount ->
                    State.PageNumberIsMoreThanTotalPages
                else -> State.Succeed(Integer.parseInt(pageNumber))
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        data class Succeed(val pageNumber: Int) : State()
        object PageNumberIsEmpty : State()
        object PageNumberIsNotNumeric : State()
        object PageNumberIsLessThanOne : State()
        object PageNumberIsMoreThanTotalPages : State()
        data class Failed(val throwable: Throwable) : State()
    }
}