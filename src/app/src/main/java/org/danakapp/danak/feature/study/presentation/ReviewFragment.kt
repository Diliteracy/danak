package org.danakapp.danak.feature.study.presentation

import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import androidx.fragment.app.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.button.MaterialButton
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.danakapp.danak.R
import org.danakapp.danak.feature.telemetry.presentation.TelemetryViewModel
import org.danakapp.danak.core.unit.OpenType
import org.danakapp.danak.core.Constants
import org.danakapp.danak.feature.battery.presentation.BatteryViewModel
import org.danakapp.danak.feature.night.presentation.NightViewModel
import org.danakapp.danak.util.navigateSafely
import org.onebillion.controller.OBMainViewController
import org.onebillion.onecourse.menu.GridMenu
import org.onebillion.opengl.OBGLView
import org.onebillion.utils.ConfigManager
import java.util.concurrent.locks.ReentrantLock
import javax.inject.Inject

/**
 * This class represents a Review Fragment in an Android application.
 * It is annotated with the [@AndroidEntryPoint] annotation to enable dependency injection.
 *
 */
@AndroidEntryPoint
class ReviewFragment : Fragment() {
    private val nightViewModel: NightViewModel by activityViewModels()
    private val batteryViewModel: BatteryViewModel by activityViewModels()
    private val telemetryViewModel: TelemetryViewModel by viewModels()
    private val viewModel: ReviewViewModel by viewModels()
    private val args: ReviewFragmentArgs by navArgs()
    private val menu = GridMenu()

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
            findNavController().navigateSafely(
                ReviewFragmentDirections.actionGlobalSettingsFragment(
                    args.sessionData,
                    arrayOf(
                        ConfigManager.getInstance().returnFromReviewPassword,
                        ConfigManager.getInstance().exitNightModePassword,
                        ConfigManager.getInstance().listManagementPassword,
                        ConfigManager.getInstance().userManagementPassword,
                        "startUnit",
                        "explorer",
                        "progress"
                    )
                )
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    nightViewModel.uiEvents.collectLatest {
                        when (it) {
                            NightViewModel.UiEvents.ItIsNightTime -> {
                                findNavController().navigateSafely(
                                    ReviewFragmentDirections.actionGlobalNightFragment(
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
                                    ReviewFragmentDirections.actionGlobalBatteryFragment(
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
                            is ReviewViewModel.UiEvents.ErrorStartingReview -> {}
                            is ReviewViewModel.UiEvents.ReadyForStartReviewWithPresenter -> {
                                menu.resetStarBar(it.starColors.size)
                                menu.setStarBarColors(it.starColors)
                                menu.showStarBar()

                                menu.resetGrid(it.unitIcons)

                                menu.resetRectBar(it.totalLevelCount)

                                menu.sayWorkDayCompleted(
                                    it.isNewLevelReached,
                                    true,
                                    it.totalLevelCount,
                                    it.levelColors
                                )
                            }
                            is ReviewViewModel.UiEvents.ReadyForStartReviewWithoutPresenter -> {
                                menu.resetGrid(it.unitIcons)
                                menu.showGrid()

                                menu.showPlayZoneBox()

                                menu.setIconsStarColor(it.reviewedUnitIndexes, it.starColors)
                            }
                            is ReviewViewModel.UiEvents.ReadyForStartUnit -> {
                                clearFragmentResult(Constants.UNIT_REQUEST_KEY)
                                clearFragmentResultListener(Constants.UNIT_REQUEST_KEY)
                                setFragmentResultListener(Constants.UNIT_REQUEST_KEY) { _, bundle ->
                                    if (bundle.getBoolean("unitCompleted", false)) {
                                        viewModel.completeReviewUnit(it.unitId, it.unitStepInList)
                                    }
                                    ConfigManager.getInstance().updateConfigPaths(
                                        "menu",
                                        true,
                                        "fa"
                                    )
                                    menu.makeMenuClickable()
                                }
                                findNavController().navigateSafely(
                                    ReviewFragmentDirections.actionGlobalUnitFragment(
                                        unitId = it.unitId,
                                        sessionData = args.sessionData,
                                        openType = OpenType.REVIEW,
                                        starColor = it.starColor,
                                        unitStepInList = it.unitStepInList
                                    )
                                )
                            }
                            is ReviewViewModel.UiEvents.ReviewUnitCompleted -> {
                                menu.animateStarToSmallIcon(it.unitIndex, it.starColor)
                            }
                            ReviewViewModel.UiEvents.ReadyForOpenPlayZone -> {
                                clearFragmentResult(Constants.PLAYZONE_REQUEST_KEY)
                                setFragmentResultListener(Constants.PLAYZONE_REQUEST_KEY) { _, bundle ->
                                    if (bundle.getBoolean("backButtonClicked", false)) {
                                        ConfigManager.getInstance().updateConfigPaths(
                                            "menu",
                                            true,
                                            "fa"
                                        )
                                        menu.sayReturnedFromPlayZoneMenu()
                                    }
                                }
                                findNavController().navigateSafely(
                                    ReviewFragmentDirections.actionReviewFragmentToPlayZoneFragment(
                                        args.sessionData
                                    )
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
            mainViewController.setBottomLeftLabel(
                "${args.sessionData.activeUser!!.firstName} ${args.sessionData.activeUser!!.lastName}"
            )
            mainViewController.setBottomLeftLabelVisibility(false)
        }
        mainViewController.setOnSectionStartListener {
            menu.setOnSmallIconClickListener { unitIndex ->
                viewModel.onUnitIconClick(unitIndex)
            }
            menu.setPlayZoneBoxClickListener {
                viewModel.onPlayZoneBoxClick()
            }
            viewModel.startReview()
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