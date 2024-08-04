package org.danakapp.danak.feature.library.presentation

import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.clearFragmentResult
import androidx.fragment.app.clearFragmentResultListener
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.danakapp.danak.core.Constants
import org.danakapp.danak.core.unit.OpenType
import org.danakapp.danak.feature.battery.presentation.BatteryViewModel
import org.danakapp.danak.feature.night.presentation.NightViewModel
import org.danakapp.danak.feature.telemetry.presentation.TelemetryViewModel
import org.danakapp.danak.util.navigateSafely
import org.onebillion.controller.OBMainViewController
import org.onebillion.onecourse.menu.LibraryMenu
import org.onebillion.opengl.OBGLView
import org.onebillion.utils.ConfigManager
import java.util.concurrent.locks.ReentrantLock
import javax.inject.Inject


/**
 * This class represents a library fragment in an Android application.
 *
 * It extends the [Fragment] class and is annotated with [@AndroidEntryPoint] to enable dependency injection.
 *
 * The library fragment is responsible for displaying library data to the user.
 *
 * @see Fragment
 * @see AndroidEntryPoint
 */
@AndroidEntryPoint
class LibraryFragment : Fragment() {
    private val nightViewModel: NightViewModel by activityViewModels()
    private val batteryViewModel: BatteryViewModel by activityViewModels()
    private val telemetryViewModel: TelemetryViewModel by viewModels()
    private val viewModel: LibraryViewModel by viewModels()
    private val args: LibraryFragmentArgs by navArgs()
    private val menu = LibraryMenu()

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
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    nightViewModel.uiEvents.collectLatest {
                        when (it) {
                            NightViewModel.UiEvents.ItIsNightTime -> {
                                findNavController().navigateSafely(
                                    LibraryFragmentDirections.actionGlobalNightFragment(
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
                                findNavController().navigateSafely(
                                    LibraryFragmentDirections.actionGlobalBatteryFragment(
                                        args.sessionData
                                    )
                                )
                            }
                            else -> {}
                        }
                    }
                }
                launch {
                    viewModel.uiEvents.collectLatest {
                        when (it) {
                            is LibraryViewModel.LibraryUiEvents.LibraryReady -> {
                                menu.createBookIcons(it.levelOneUnitIcons, 1)
                                menu.createBookIcons(it.levelTwoUnitIcons, 2)
                                menu.createBookIcons(it.levelThreeUnitIcons, 3)
                            }
                            is LibraryViewModel.LibraryUiEvents.ReadyForStartUnit -> {
                                clearFragmentResult(Constants.UNIT_REQUEST_KEY)
                                clearFragmentResultListener(Constants.UNIT_REQUEST_KEY)
                                setFragmentResultListener(
                                    Constants.UNIT_REQUEST_KEY
                                ) { _, bundle ->
                                    val isBackButtonClicked =
                                        bundle.getBoolean("backButtonClicked", false)
                                    val isUnitCompleted =
                                        bundle.getBoolean("unitCompleted", false)

                                    if (isBackButtonClicked || isUnitCompleted) {
                                        ConfigManager.getInstance().updateConfigPaths(
                                            "menu",
                                            true,
                                            "fa"
                                        )
                                    }
                                }
                                findNavController().navigateSafely(
                                    LibraryFragmentDirections.actionGlobalUnitFragment(
                                        it.unitId,
                                        args.sessionData,
                                        OpenType.LIBRARY
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        mainViewController.setOnBackButtonClickListener { _, _ ->
            telemetryViewModel.reportBackButtonClick(javaClass.simpleName)
            setFragmentResult(
                Constants.LIBRARY_REQUEST_KEY,
                bundleOf("backButtonClicked" to true)
            )
            viewLifecycleOwner.lifecycleScope.launch {
                findNavController().navigateUp()
            }
        }

        mainViewController.setOnPrepareListener {
            menu.open(OBMainViewController.SHOW_TOP_LEFT_BUTTON, "library")
            mainViewController.setBottomLeftLabelVisibility(false)
        }
        mainViewController.setOnSectionStartListener {
            menu.setOnBookIconClickEventListener { level, iconIndex ->
                viewModel.onUnitClick(level, iconIndex)
            }

            viewModel.startLibrary()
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
}