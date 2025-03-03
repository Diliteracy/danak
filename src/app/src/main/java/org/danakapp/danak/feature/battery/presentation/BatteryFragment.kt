package org.danakapp.danak.feature.battery.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.danakapp.danak.R
import org.danakapp.danak.core.battery.BatteryManager
import org.danakapp.danak.core.battery.LocalBatteryManager
import org.danakapp.danak.core.logger.AppMetricaTelemetryManager
import org.danakapp.danak.core.logger.TelemetryManager
import org.onebillion.controller.OBMainViewController
import org.onebillion.onecourse.menu.LowBatteryMenu
import org.onebillion.opengl.OBGLView
import java.util.concurrent.locks.ReentrantLock
import javax.inject.Inject

/**
 * This class represents the Battery Fragment of the application.
 * It is responsible for displaying the battery status of the device.
 *
 */
@AndroidEntryPoint
class BatteryFragment : Fragment(), BatteryManager by LocalBatteryManager(),
    TelemetryManager by AppMetricaTelemetryManager() {
    private val args: BatteryFragmentArgs by navArgs()
    private val menu = LowBatteryMenu()

    @Inject
    lateinit var suspendLock: ReentrantLock

    @Inject
    lateinit var glSurfaceView: OBGLView

    @Inject
    lateinit var mainViewController: OBMainViewController

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        OBMainViewController.setInstance(mainViewController)
        return glSurfaceView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        registerBatteryManager(
            context = requireActivity(),
            lifecycleOwner = viewLifecycleOwner,
            onChargedEnough = {
                findNavController().popBackStack(
                    R.id.startupFragment, false
                )
            }
        )
        registerTelemetryManager(
            context = requireActivity(),
            lifecycleOwner = viewLifecycleOwner,
            screenName = javaClass.simpleName,
            sessionData = args.sessionData
        )

        mainViewController.setOnPrepareListener {
            menu.open(
                0,
                "presenterName=${args.sessionData.activeList!!.presenterName}"
            )
            mainViewController.setBottomLeftLabelVisibility(false)
        }
        mainViewController.setOnSectionStartListener {
            viewLifecycleOwner.lifecycleScope.launch {
                viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    getChargingStatus().collectLatest {
                        if (it)
                            menu.showChargingAnimation()
                        else
                            menu.presenterAskForCharging()
                    }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()

        mainViewController.onPause()
        glSurfaceView.onPause()
        suspendLock.lock()
    }

    override fun onResume() {
        super.onResume()

        mainViewController.onResume()
        glSurfaceView.onResume()
        try {
            suspendLock.unlock()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}