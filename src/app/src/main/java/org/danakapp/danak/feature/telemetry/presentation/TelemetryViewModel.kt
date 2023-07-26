package org.danakapp.danak.feature.telemetry.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import org.danakapp.danak.core.SessionData
import org.danakapp.danak.core.unit.OpenType
import org.danakapp.danak.feature.telemetry.domain.usecase.ReportBackButtonClickedEvent
import org.danakapp.danak.feature.telemetry.domain.usecase.ReportScreenOpenedEvent
import org.danakapp.danak.feature.telemetry.domain.usecase.ReportUnitFinishedEvent
import org.danakapp.danak.feature.telemetry.domain.usecase.SetErrorEnvironmentValues
import javax.inject.Inject

/**
 * The TelemetryViewModel class is a Hilt ViewModel used for handling telemetry data.
 *
 * @constructor Creates an instance of the TelemetryViewModel class.
 */
@HiltViewModel
class TelemetryViewModel @Inject constructor(
    private val stateHandle: SavedStateHandle,
    private val setErrorEnvironmentValues: SetErrorEnvironmentValues,
    private val reportScreenOpenedEvent: ReportScreenOpenedEvent,
    private val reportBackButtonClickedEvent: ReportBackButtonClickedEvent,
    private val reportUnitFinishedEvent: ReportUnitFinishedEvent
) : ViewModel() {


    /**
     * This function is used to report the resumption of a screen.
     *
     * @param screenName The name of the screen.
     *
     */
    fun reportScreenResume(screenName: String) {
        setErrorEnvironmentValues(populateEnvironmentValues(screenName))
        reportScreenOpenedEvent(screenName, populateEnvironmentValues(screenName))
    }


    /**
     * This function is used to report the click of the back button on a screen.
     *
     * @param screenName The name of the screen.
     *
     */
    fun reportBackButtonClick(screenName: String) {
        reportBackButtonClickedEvent(screenName, populateEnvironmentValues(screenName))
    }

    /**
     * This function is used to report the completion of a unit on a screen.
     *
     * @param screenName The name of the screen.
     *
     */
    fun reportUnitFinished(screenName: String) {
        reportUnitFinishedEvent(populateEnvironmentValues(screenName))
    }


    /**
     * This function is used to populate the environment values for reporting purposes.
     *
     * @param screenName The name of the screen.
     * @return A HashMap containing the environment values.
     */
    private fun populateEnvironmentValues(screenName: String): HashMap<String, String> {
        val errorEnvironmentValues = hashMapOf("Screen" to screenName)

        val sessionData = stateHandle.get<SessionData>("sessionData")
        sessionData?.activeUser?.let { errorEnvironmentValues["Active User"] = it.toString() }
        sessionData?.activeList?.let { errorEnvironmentValues["Active List"] = it.toString() }

        val unitId = stateHandle.get<String>("unitId")
        unitId?.let { errorEnvironmentValues["Unit"] = it }

        val unitOpenType = stateHandle.get<OpenType>("openType")
        unitOpenType?.let { errorEnvironmentValues["Unit OpenType"] = it.name }

        return errorEnvironmentValues
    }
}