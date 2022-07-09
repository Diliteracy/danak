package org.onebillion.onecourse.feature.library.domain.usecase

import com.yandex.metrica.YandexMetrica
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.library.domain.model.Unit
import org.onebillion.onecourse.feature.library.domain.model.toUnit
import org.onebillion.onecourse.feature.library.domain.repository.LibraryRepository
import org.onebillion.onecourse.feature.play_zone.domain.model.PlayZoneUnit
import org.onebillion.onecourse.feature.play_zone.domain.model.toPlayZoneUnit
import org.onebillion.onecourse.feature.play_zone.domain.repository.PlayZoneRepository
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
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e.cause)
            return Resource.Error(StringResource(R.string.error_get_library_units))
        }
    }
}