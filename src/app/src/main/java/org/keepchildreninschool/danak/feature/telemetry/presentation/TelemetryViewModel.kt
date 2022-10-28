package org.keepchildreninschool.danak.feature.telemetry.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import org.keepchildreninschool.danak.core.SessionData
import org.keepchildreninschool.danak.core.unit.OpenType
import org.keepchildreninschool.danak.feature.telemetry.domain.usecase.ReportBackButtonClickedEvent
import org.keepchildreninschool.danak.feature.telemetry.domain.usecase.ReportScreenOpenedEvent
import org.keepchildreninschool.danak.feature.telemetry.domain.usecase.ReportUnitFinishedEvent
import org.keepchildreninschool.danak.feature.telemetry.domain.usecase.SetErrorEnvironmentValues
import javax.inject.Inject

@HiltViewModel
class TelemetryViewModel @Inject constructor(
    private val stateHandle: SavedStateHandle,
    private val setErrorEnvironmentValues: SetErrorEnvironmentValues,
    private val reportScreenOpenedEvent: ReportScreenOpenedEvent,
    private val reportBackButtonClickedEvent: ReportBackButtonClickedEvent,
    private val reportUnitFinishedEvent: ReportUnitFinishedEvent
) : ViewModel() {


    fun reportScreenResume(screenName: String) {
        setErrorEnvironmentValues(populateEnvironmentValues(screenName))
        reportScreenOpenedEvent(screenName, populateEnvironmentValues(screenName))
    }

    fun reportBackButtonClick(screenName: String) {
        reportBackButtonClickedEvent(screenName, populateEnvironmentValues(screenName))
    }

    fun reportUnitFinished(screenName: String) {
        reportUnitFinishedEvent(populateEnvironmentValues(screenName))
    }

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