package org.keepchildreninschool.danak.feature.asset_management.domain.usecase

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.asset_management.domain.repository.UnitListRepository
import javax.inject.Inject

class UpdateUnitsAndListsInDatabase @Inject constructor(
    private val logger: Logger,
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
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            emit(Resource.Error(StringResource(R.string.error_updating_units_and_lists_in_database)))
        }
    }
}