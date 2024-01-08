package org.danakapp.danak.feature.telemetry.domain.usecase

import org.danakapp.danak.core.logger.Logger
import javax.inject.Inject

/**
 * The ReportBackButtonClickedEvent class is responsible for handling the event when the back button is clicked on a screen.
 *
 */
class ReportBackButtonClickedEvent @Inject constructor(
    private val logger: Logger
) {

    /**
     * This function is invoked when the back button is clicked on a screen.
     *
     * @param screenName The name of the screen.
     * @param attributes A map of additional attributes related to the event.
     *
     */
    operator fun invoke(screenName: String, attributes: Map<String, Any>): State {
        return try {
            logger.reportEvent("$screenName's back button clicked", attributes)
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