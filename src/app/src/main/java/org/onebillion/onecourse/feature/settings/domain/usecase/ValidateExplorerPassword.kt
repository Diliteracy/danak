package org.onebillion.onecourse.feature.settings.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.apache.commons.lang3.StringUtils
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.settings.domain.repository.SettingsRepository
import javax.inject.Inject
import kotlin.math.ceil

class ValidateExplorerPassword @Inject constructor(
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
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_check_if_explorer_password_is_correct))
        }
    }
}