package org.danakapp.danak.feature.library.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.library.domain.model.toUnit
import org.danakapp.danak.feature.library.domain.repository.LibraryRepository
import org.danakapp.danak.feature.library.domain.model.Unit
import javax.inject.Inject

/**
 * This class represents a use case for retrieving session library units.
 *
 * It is responsible for retrieving library units from the [LibraryRepository] and returning them as a [Resource] object.
 *
 * @param logger The logger used for error reporting.
 * @param libraryRepository The repository for accessing library data.
 * @see Logger
 * @see LibraryRepository
 * @see Resource
 */
class GetSessionLibraryUnits @Inject constructor(
    private val logger: Logger,
    private val libraryRepository: LibraryRepository
) {

    /**
     * Retrieves session library units.
     *
     * This method retrieves library units from the [LibraryRepository] for three levels (1, 2, 3) and returns them as a [Resource] object.
     * Each level's units are converted to [Unit] objects using the  toUnit()  extension function.
     *
     * @return A [Resource] object containing the retrieved library units.
     *         If the retrieval is successful, the [Resource] object will contain a list of lists of [Unit] objects.
     *         If an error occurs, the [Resource] object will contain an error message.
     * @throws CancellationException if the operation is cancelled.
     * @see LibraryRepository
     * @see Resource
     * @see Unit
     * @see toUnit
     */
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