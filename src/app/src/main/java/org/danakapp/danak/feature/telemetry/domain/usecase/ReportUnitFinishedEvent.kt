package org.danakapp.danak.feature.telemetry.domain.usecase

import org.danakapp.danak.core.logger.Logger
import javax.inject.Inject

/**
 * The ReportUnitFinishedEvent class is responsible for handling the event when a unit is finished.
 */
class ReportUnitFinishedEvent @Inject constructor(
    private val logger: Logger
) {
    /**
     * This function is invoked when a unit is finished.
     *
     * @param attributes A map of additional attributes related to the event.
     *
     */
    operator fun invoke(attributes: Map<String, Any>) {
        try {
            logger.reportEvent("Unit finished", attributes)
        } catch (e: Exception) {
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
        }
    }
}