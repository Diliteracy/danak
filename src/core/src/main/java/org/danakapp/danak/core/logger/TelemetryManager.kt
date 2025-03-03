package org.danakapp.danak.core.logger

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import org.danakapp.danak.core.SessionData
import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.core.cache.DeviceExtraDataManager
import org.danakapp.danak.core.cache.PreferencesManager
import org.danakapp.danak.core.unit.OpenType

interface TelemetryManager {
    fun registerTelemetryManager(
        context: Context,
        lifecycleOwner: LifecycleOwner,
        screenName: String,
        sessionData: SessionData? = null,
        openedUnitId: String? = null,
        unitOpenType: OpenType? = null
    )

    fun reportBackButtonClicked()

    fun reportUnitFinished()
}

class AppMetricaTelemetryManager : TelemetryManager, LifecycleEventObserver {
    private val logger = AppMetricaLogger()
    private lateinit var context: Context
    private lateinit var screenName: String
    private lateinit var deviceExtraDataManager: DeviceExtraDataManager
    private var sessionData: SessionData? = null
    private var openedUnitId: String? = null
    private var unitOpenType: OpenType? = null

    override fun registerTelemetryManager(
        context: Context,
        lifecycleOwner: LifecycleOwner,
        screenName: String,
        sessionData: SessionData?,
        openedUnitId: String?,
        unitOpenType: OpenType?
    ) {
        this.context = context
        lifecycleOwner.lifecycle.addObserver(this)
        this.screenName = screenName
        this.sessionData = sessionData
        this.openedUnitId = openedUnitId
        this.unitOpenType = unitOpenType
        PreferencesManager.createInstance(context)
        val preferencesManager = PreferencesManager.getInstance()
        this.deviceExtraDataManager = preferencesManager.deviceExtraDataManager
    }

    override fun reportBackButtonClicked() {
        val environmentValues = populateEnvironmentValues()
        logger.reportEvent("$screenName's back button clicked", environmentValues)
    }

    override fun reportUnitFinished() {
        val environmentValues = populateEnvironmentValues()
        logger.reportEvent("Unit finished", environmentValues)
    }

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        when (event) {
            Lifecycle.Event.ON_RESUME -> {
                val environmentValues = populateEnvironmentValues()
                environmentValues.map {
                    logger.putEnvironmentValue(it.key, it.value)
                }
                logger.reportEvent("$screenName opened", environmentValues)
            }

            else -> Unit
        }
    }

    @SuppressLint("HardwareIds")
    private fun populateEnvironmentValues(): HashMap<String, String> {
        val environmentValues = hashMapOf("Screen" to screenName)

        sessionData?.activeUser?.let { environmentValues["Active User"] = it.toString() }
        sessionData?.activeList?.let { environmentValues["Active List"] = it.toString() }

        openedUnitId?.let { environmentValues["Unit"] = it }
        unitOpenType?.let { environmentValues["Unit OpenType"] = it.name }

        environmentValues["Android ID"] =
            Settings.Secure.getString(AssetUtils.contentResolver, Settings.Secure.ANDROID_ID)
                ?: "Undefined"
        deviceExtraDataManager.deviceIdentifier?.let {
            environmentValues["Device Identifier"] = it
        }

        return environmentValues
    }
}