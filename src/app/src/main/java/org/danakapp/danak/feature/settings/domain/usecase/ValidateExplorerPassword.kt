package org.danakapp.danak.feature.settings.domain.usecase

import kotlinx.coroutines.CancellationException
import org.apache.commons.lang3.StringUtils
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.settings.domain.repository.UserListRepository
import javax.inject.Inject
import kotlin.math.ceil

/**
 * This class represents a use case for validating an explorer password.
 *
 * It is responsible for validating an explorer password by invoking methods from the [SettingsRepository].
 * The class is designed to be used as a function call, taking the password, active list ID, and unit count per session as parameters.
 *
 * @param logger The logger instance used for error reporting.
 * @param settingsRepository The repository for accessing settings data.
 * @see Logger
 * @see SettingsRepository
 */
class ValidateExplorerPassword @Inject constructor(
    private val logger: Logger,
    private val userListRepository: UserListRepository
) {

    /**
     * Validates an explorer password.
     *
     * This method validates an explorer password by calling methods from the [SettingsRepository].
     * It first retrieves the total unit count for the specified active list using the [getUnitsCount] method.
     * It then calculates the total number of pages based on the unit count per session.
     *
     * The method extracts the page number from the password string and performs the following checks:
     * - If the page number is empty, it returns [Resource.Success] with a value of 1.
     * - If the page number is not numeric, it returns [Resource.Error] with an error message indicating that the page number must be numeric.
     * - If the page number is less than or equal to 0, it returns [Resource.Error] with an error message indicating that the page number cannot be less than or equal to zero.
     * - If the page number is greater than the total number of pages, it returns [Resource.Error] with an error message indicating that the page number cannot be greater than the total number of pages.
     * - If all checks pass, it returns [Resource.Success] with the parsed integer value of the page number.
     *
     * If an exception occurs during the validation process, it logs the error using the [logger] and returns [Resource.Error] with an error message.
     *
     * @param password The explorer password to validate.
     * @param activeListId The ID of the active list for validation.
     * @param unitCountPerSession The number of units per session for calculating the total number of pages.
     * @return A [Resource] object indicating the result of the validation process.
     * @see Resource
     */
    suspend operator fun invoke(
        password: String,
        activeListId: Long,
        unitCountPerSession: Int
    ): Resource<Int> {
        return try {
            val unitsCount = userListRepository.getUnitsCount(activeListId)
            val pagesCount = ceil((unitsCount / unitCountPerSession).toDouble()).toInt()
            val pageNumber = password.substring(8)
            when {
                pageNumber.isEmpty() ->
                    Resource.Success(1)
                !StringUtils.isNumeric(pageNumber) ->
                    Resource.Error(StringResource(R.string.error_page_number_must_be_numeric))
                Integer.parseInt(pageNumber) <= 0 ->
                    Resource.Error(StringResource(R.string.error_page_number_cannot_be_less_than_or_equal_to_zero))
                Integer.parseInt(pageNumber) > pagesCount ->
                    Resource.Error(StringResource(R.string.error_page_number_cannot_be_more_than_pages_count))
                else -> Resource.Success(Integer.parseInt(pageNumber))
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_check_if_explorer_password_is_correct))
        }
    }
}