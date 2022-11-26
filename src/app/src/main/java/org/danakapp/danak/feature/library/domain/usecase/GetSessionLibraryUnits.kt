package org.danakapp.danak.feature.library.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.library.domain.model.toUnit
import org.danakapp.danak.feature.library.domain.repository.LibraryRepository
import org.danakapp.danak.feature.library.domain.model.Unit
import javax.inject.Inject

class GetSessionLibraryUnits @Inject constructor(
    private val logger: Logger,
    private val libraryRepository: LibraryRepository
) {
    suspend operator fun invoke(): Resource<List<List<Unit>>> {
        try {
            val units = arrayListOf<List<Unit>>()
            for (i in 1..3) {
                units.add(libraryRepository.getLibraryUnits(i)!!.map { it!!.toUnit() })
            }
            return Resource.Success(units)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_library_units))
        }
    }
}