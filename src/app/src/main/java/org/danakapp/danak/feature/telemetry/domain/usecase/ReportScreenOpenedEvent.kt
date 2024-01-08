package org.danakapp.danak.feature.telemetry.domain.usecase

import org.danakapp.danak.core.logger.Logger
import javax.inject.Inject

/**
 * The ReportScreenOpenedEvent class is responsible for handling the event when a screen is opened.
 */
class ReportScreenOpenedEvent @Inject constructor(
    private val logger: Logger
) {

    /**
     * This function is invoked when a screen is opened.
     *
     * @param screenName The name of the screen that is opened.
     * @param attributes A map of additional attributes related to the event.
     *
     */
    operator fun invoke(screenName: String, attributes: Map<String, Any>): State {
        return try {
            logger.reportEvent("$screenName opened", attributes)
            State.Succeed
        } catch (e: Exception) {
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        object Succeed : State()
        data class Failed(val throwable: Throwable) : State()
    }
}