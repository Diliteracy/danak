package org.keepchildreninschool.danak.feature.telemetry.domain.usecase

import org.keepchildreninschool.danak.core.logger.Logger
import javax.inject.Inject

class ReportEvent @Inject constructor(
    private val logger: Logger
) {
    operator fun invoke(eventName: String, attributes: Map<String, Any>) {
        try {
            logger.reportEvent(eventName, attributes)
        } catch (e: Exception) {
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
        }
    }
}