package org.danakapp.danak.feature.telemetry.domain.usecase

import org.danakapp.danak.core.logger.Logger
import javax.inject.Inject

class ReportUnitFinishedEvent @Inject constructor(
    private val logger: Logger
) {
    operator fun invoke(attributes: Map<String, Any>) {
        try {
            logger.reportEvent("Unit finished", attributes)
        } catch (e: Exception) {
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
        }
    }
}