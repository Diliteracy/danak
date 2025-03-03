package org.danakapp.danak.feature.home.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.button.MaterialButton
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.R
import org.danakapp.danak.core.battery.BatteryManager
import org.danakapp.danak.core.battery.LocalBatteryManager
import org.danakapp.danak.core.logger.AppMetricaTelemetryManager
import org.danakapp.danak.core.logger.TelemetryManager
import org.danakapp.danak.core.time.LocalNightTimeManager
import org.danakapp.danak.core.time.NightTimeManager
import org.danakapp.danak.util.navigateSafely
import org.onebillion.controller.OBMainViewController
import org.onebillion.onecourse.menu.SplashScreenMenu
import org.onebillion.opengl.OBGLView
import org.onebillion.utils.ConfigManager
import java.util.concurrent.locks.ReentrantLock
import javax.inject.Inject


/**
 * The HomeFragment class represents a fragment that displays the home screen of the application.
 * It extends the Fragment class and is annotated with @AndroidEntryPoint for dependency injection.
 */
@AndroidEntryPoint
class HomeFragment : Fragment(), NightTimeManager by LocalNightTimeManager(),
    BatteryManager by LocalBatteryManager(), TelemetryManager by AppMetricaTelemetryManager() {
    private val viewModel: HomeViewModel by viewModels()
    private val args: HomeFragmentArgs by navArgs()
    private val menu = SplashScreenMenu()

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

        val view = inflater.inflate(R.layout.fragment_surface, container, false)
        glSurfaceView.parent?.let {
            (it as ViewGroup).removeView(glSurfaceView)
        }
        view.findViewById<FrameLayout>(R.id.frame_surface_view).addView(glSurfaceView)

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        registerNightTimeManager(
            context = requireActivity(),
            lifecycleOwner = viewLifecycleOwner,
            onNight = {
                findNavController().navigateSafely(
                    HomeFragmentDirections.actionGlobalNightFragment(
                        args.sessionData
                    )
                )
            }
        )
        registerBatteryManager(
            context = requireActivity(),
            lifecycleOwner = viewLifecycleOwner,
            onVeryLowLevel = {
                findNavController().navigateSafely(
                    HomeFragmentDirections.actionGlobalBatteryFragment(
                        sessionData = args.sessionData
                    )
                )
            }
        )
        registerTelemetryManager(
            context = requireActivity(),
            lifecycleOwner = viewLifecycleOwner,
            screenName = javaClass.simpleName,
            sessionData = args.sessionData
        )

        val settingsButton = view.findViewById<MaterialButton>(R.id.btn_settings)
        settingsButton.outlineProvider = ViewOutlineProvider.BACKGROUND
        settingsButton.clipToOutline = true
        settingsButton.text = getString(
            R.string.user_name,
            args.sessionData.activeUser!!.firstName,
            args.sessionData.activeUser!!.lastName
        )
        settingsButton.setOnClickListener {
            findNavController().navigateSafely(
                HomeFragmentDirections.actionGlobalSettingsFragment(
                    args.sessionData,
                    buildList {
                        add(ConfigManager.getInstance().reviewPassword)
                        add(ConfigManager.getInstance().exitNightModePassword)
                        add(ConfigManager.getInstance().listManagementPassword)
                        add(ConfigManager.getInstance().userManagementPassword)
                        add("startUnit")
                        add("explorer")
                        add("progress")
                        if (BuildConfig.FLAVOR == "ChildDev") add("refreshDB")
                        add("report")
                        add("assets")
                    }.toTypedArray()
                )
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiEvents.collectLatest { event ->
                        when (event) {
                            is HomeViewModel.HomeUiEvents.UserReadyForStudy -> {
                                findNavController().navigateSafely(
                                    HomeFragmentDirections
                                        .actionHomeFragmentToStudyFragment(args.sessionData)
                                )
                            }
                        }
                    }
                }
            }
        }

        mainViewController.setOnPrepareListener {
            menu.open(
                0, "presenterName=${args.sessionData.activeList!!.presenterName}"
            )
            mainViewController.setBottomLeftLabelVisibility(false)
        }
        mainViewController.setOnSectionStartListener {
            menu.setOnClickListener {
                viewModel.onBigButtonClick()
            }
            menu.sayTouchTheBigButton()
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

    override fun onDestroy() {
        super.onDestroy()

        mainViewController.onDestroy()
    }
}