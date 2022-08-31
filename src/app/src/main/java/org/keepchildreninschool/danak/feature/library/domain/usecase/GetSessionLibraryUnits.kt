package org.keepchildreninschool.danak.feature.library.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.feature.library.domain.model.toUnit
import org.keepchildreninschool.danak.feature.library.domain.repository.LibraryRepository
import org.keepchildreninschool.danak.feature.library.domain.model.Unit
import javax.inject.Inject

class GetSessionLibraryUnits @Inject constructor(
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
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_library_units))
        }
    }
}