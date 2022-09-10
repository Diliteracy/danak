package org.keepchildreninschool.danak.feature.settings.domain.usecase

import kotlinx.coroutines.CancellationException
import org.apache.commons.lang3.StringUtils
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.settings.domain.repository.SettingsRepository
import javax.inject.Inject
import kotlin.math.ceil

class ValidateExplorerPassword @Inject constructor(
    private val logger: Logger,
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(
        password: String,
        activeListId: Long,
        unitCountPerSession: Int
    ): Resource<Int> {
        return try {
            val unitsCount = settingsRepository.getUnitsCount(activeListId)
            val pagesCount = ceil((unitsCount / unitCountPerSession).toDouble()).toInt()
            val pageNumber = password.substring(8)
            when {
                pageNumber.isEmpty() ->
                    Resource.Success(1)
                !StringUtils.isNumeric(pageNumber) ->
                    Resource.Error(StringResource(R.string.error_page_number_must_be_numeric))
                Integer.parseInt(pageNumber) < 0 ->
                    Resource.Error(StringResource(R.string.error_page_number_cannot_be_less_than_zero))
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