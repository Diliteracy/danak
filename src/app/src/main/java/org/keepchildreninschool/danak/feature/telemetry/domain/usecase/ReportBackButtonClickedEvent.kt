package org.keepchildreninschool.danak.feature.telemetry.domain.usecase

import org.keepchildreninschool.danak.core.logger.Logger
import javax.inject.Inject

class ReportBackButtonClickedEvent @Inject constructor(
    private val logger: Logger
) {
    operator fun invoke(screenName: String, attributes: Map<String, Any>) {
        try {
            logger.reportEvent("$screenName's back button clicked", attributes)
        } catch (e: Exception) {
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
        }
    }
}