package org.danakapp.danak.feature.library.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.library.domain.model.Unit
import org.danakapp.danak.feature.library.domain.model.toUnit
import org.danakapp.danak.feature.library.domain.repository.LibraryRepository
import javax.inject.Inject

/**
 * This class represents a use case for retrieving session library units.
 *
 * It is responsible for retrieving library units from the [LibraryRepository].
 */
class GetSessionLibraryUnits @Inject constructor(
    private val logger: Logger,
    private val libraryRepository: LibraryRepository
) {

    /**
     * Retrieves session library units.
     *
     * This method retrieves library units from the [LibraryRepository] for three levels (1, 2, 3).
     *
     * @return State object containing the retrieved library units.
     */
    suspend operator fun invoke(): State {
        return try {
            val units = arrayListOf<List<Unit>>()
            for (i in 1..3) {
                units.add(libraryRepository.getLibraryUnits(i)!!.map { it!!.toUnit() })
            }
            State.Succeed(units)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        data class Succeed(val units: List<List<Unit>>) : State()
        data class Failed(val throwable: Throwable) : State()
    }
}