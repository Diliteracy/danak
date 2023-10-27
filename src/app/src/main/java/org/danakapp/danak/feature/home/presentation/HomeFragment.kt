package org.danakapp.danak.feature.home.presentation

import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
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
import org.danakapp.danak.feature.battery.presentation.BatteryViewModel
import org.danakapp.danak.feature.night.presentation.NightViewModel
import org.danakapp.danak.feature.telemetry.presentation.TelemetryViewModel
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
class HomeFragment : Fragment() {
    private val nightViewModel: NightViewModel by activityViewModels()
    private val batteryViewModel: BatteryViewModel by activityViewModels()
    private val telemetryViewModel: TelemetryViewModel by viewModels()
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
        val settingsButton = view.findViewById<MaterialButton>(R.id.btn_settings)
        settingsButton.outlineProvider = ViewOutlineProvider.BACKGROUND
        settingsButton.clipToOutline = true
        settingsButton.text = getString(
            R.string.user_name,
            args.sessionData.activeUser!!.firstName,
            args.sessionData.activeUser!!.lastName
        )
        settingsButton.setOnClickListener {
            findNavController().navigate(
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
                    }.toTypedArray()
                )
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    nightViewModel.uiEvents.collectLatest {
                        when (it) {
                            NightViewModel.UiEvents.ItIsNightTime -> {
                                findNavController().navigate(
                                    HomeFragmentDirections.actionGlobalNightFragment(
                                        args.sessionData
                                    )
                                )
                            }

                            else -> {}
                        }
                    }
                }
                launch {
                    batteryViewModel.uiEvents.collectLatest {
                        when (it) {
                            BatteryViewModel.UiEvents.BatteryLevelIsVeryLow -> {
                                findNavController().navigate(
                                    HomeFragmentDirections.actionGlobalBatteryFragment(
                                        sessionData = args.sessionData,
                                        isCharging = it == BatteryViewModel.UiEvents.BatteryCharging
                                    )
                                )
                            }

                            BatteryViewModel.UiEvents.BatteryCharging -> {
                                findNavController().navigate(
                                    HomeFragmentDirections.actionGlobalBatteryFragment(
                                        sessionData = args.sessionData,
                                        isCharging = it == BatteryViewModel.UiEvents.BatteryCharging
                                    )
                                )
                            }

                            else -> {}
                        }
                    }
                }
                launch {
                    viewModel.uiEvents.collectLatest { event ->
                        when (event) {
                            is HomeViewModel.HomeUiEvents.UserReadyForStudy -> {
                                findNavController().navigate(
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
        requireActivity().unregisterReceiver(nightViewModel.timeReceiver)
        requireActivity().unregisterReceiver(batteryViewModel.batteryReceiver)
    }

    override fun onResume() {
        super.onResume()

        telemetryViewModel.reportScreenResume(javaClass.simpleName)

        mainViewController.onResume()
        glSurfaceView.onResume()
        try {
            suspendLock.unlock()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        requireActivity().registerReceiver(
            nightViewModel.timeReceiver,
            IntentFilter(Intent.ACTION_TIME_TICK)
        )
        requireActivity().registerReceiver(
            batteryViewModel.batteryReceiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
    }

    override fun onDestroy() {
        super.onDestroy()

        mainViewController.onDestroy()
    }
}