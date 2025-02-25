package org.danakapp.danak.feature.telemetry.presentation

import android.annotation.SuppressLint
import android.provider.Settings
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import org.danakapp.danak.core.SessionData
import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.core.unit.OpenType
import org.danakapp.danak.feature.telemetry.domain.usecase.GetDeviceIdentifier
import org.danakapp.danak.feature.telemetry.domain.usecase.ReportBackButtonClickedEvent
import org.danakapp.danak.feature.telemetry.domain.usecase.ReportScreenOpenedEvent
import org.danakapp.danak.feature.telemetry.domain.usecase.ReportUnitFinishedEvent
import org.danakapp.danak.feature.telemetry.domain.usecase.SetEnvironmentValues
import javax.inject.Inject

/**
 * The TelemetryViewModel class is a ViewModel used for handling telemetry data.
 */
@HiltViewModel
class TelemetryViewModel @Inject constructor(
    private val stateHandle: SavedStateHandle,
    private val setEnvironmentValues: SetEnvironmentValues,
    private val reportScreenOpenedEvent: ReportScreenOpenedEvent,
    private val reportBackButtonClickedEvent: ReportBackButtonClickedEvent,
    private val reportUnitFinishedEvent: ReportUnitFinishedEvent,
    private val getDeviceIdentifier: GetDeviceIdentifier
) : ViewModel() {
    @SuppressLint("HardwareIds")
    private val androidId =
        Settings.Secure.getString(AssetUtils.contentResolver, Settings.Secure.ANDROID_ID)
            ?: "Undefined"

    /**
     * This function is used to report the resumption of a screen.
     *
     * @param screenName The name of the screen.
     *
     */
    fun reportScreenResume(screenName: String) {
        setEnvironmentValues(populateEnvironmentValues(screenName))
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
        val environmentValues = hashMapOf("Screen" to screenName)

        val sessionData = stateHandle.get<SessionData>("sessionData")
        sessionData?.activeUser?.let { environmentValues["Active User"] = it.toString() }
        sessionData?.activeList?.let { environmentValues["Active List"] = it.toString() }

        val unitId = stateHandle.get<String>("unitId")
        unitId?.let { environmentValues["Unit"] = it }

        val unitOpenType = stateHandle.get<OpenType>("openType")
        unitOpenType?.let { environmentValues["Unit OpenType"] = it.name }

        environmentValues["Android ID"] = androidId
        when (val result = getDeviceIdentifier()) {
            is GetDeviceIdentifier.State.Succeed -> {
                result.deviceIdentifier?.let {
                    environmentValues["Device Identifier"] = it
                }
            }

            is GetDeviceIdentifier.State.Failed -> {}
        }

        return environmentValues
    }
}