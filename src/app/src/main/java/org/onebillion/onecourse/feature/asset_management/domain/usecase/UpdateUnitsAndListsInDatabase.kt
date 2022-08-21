package org.onebillion.onecourse.feature.asset_management.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.asset_management.domain.repository.UnitListRepository
import javax.inject.Inject

class UpdateUnitsAndListsInDatabase @Inject constructor(
    private val unitListRepository: UnitListRepository
) {
    operator fun invoke() = flow<Resource<Unit?>> {
        try {
            emit(Resource.Loading())

            unitListRepository.updateUnitsAndListsInDatabase()

            emit(Resource.Success(null))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            emit(Resource.Error(StringResource(R.string.error_updating_units_and_lists_in_database)))
        }
    }
}