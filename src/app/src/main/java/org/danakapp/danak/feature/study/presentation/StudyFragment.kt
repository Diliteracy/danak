package org.danakapp.danak.feature.study.presentation

import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.danakapp.danak.feature.telemetry.presentation.TelemetryViewModel
import org.danakapp.danak.core.unit.OpenType
import org.danakapp.danak.core.Constants
import org.danakapp.danak.feature.battery.presentation.BatteryViewModel
import org.danakapp.danak.feature.night.presentation.NightViewModel
import org.onebillion.controller.OBMainViewController
import org.onebillion.onecourse.menu.StudyMenu
import org.onebillion.opengl.OBGLView
import org.onebillion.utils.ConfigManager
import java.util.concurrent.locks.ReentrantLock
import javax.inject.Inject


/**
 * The StudyFragment class represents a fragment used for studying.
 *
 * This class extends the Fragment class and is annotated with @AndroidEntryPoint to enable dependency injection.
 *
 */
@AndroidEntryPoint
class StudyFragment : Fragment() {
    private val nightViewModel: NightViewModel by activityViewModels()
    private val batteryViewModel: BatteryViewModel by activityViewModels()
    private val telemetryViewModel: TelemetryViewModel by viewModels()
    private val viewModel: StudyViewModel by viewModels()
    private val args: StudyFragmentArgs by navArgs()
    private val menu = StudyMenu()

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
                                findNavController().navigate(
                                    StudyFragmentDirections.actionGlobalNightFragment(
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
                                    StudyFragmentDirections.actionGlobalBatteryFragment(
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
                            is StudyViewModel.StudyUiEvents.StudyStarted -> {
                                menu.resetStarBar(it.currentSessionUnitsCount)
                                if (it.starColors.isNotEmpty()) {
                                    menu.setStarBarColors(it.starColors)
                                    menu.showStarBar()
                                }
                            }
                            is StudyViewModel.StudyUiEvents.ErrorStartingStudy -> {

                            }
                            is StudyViewModel.StudyUiEvents.StudyCompleted -> {
                                findNavController().navigate(
                                    StudyFragmentDirections.actionStudyFragmentToReviewFragment(
                                        args.sessionData,
                                        true
                                    )
                                )
                            }
                            is StudyViewModel.StudyUiEvents.ReadyForStudyUnit -> {
                                if (nightViewModel.isNightTime()) {
                                    findNavController().navigate(
                                        StudyFragmentDirections.actionGlobalNightFragment(
                                            args.sessionData
                                        )
                                    )
                                } else {
                                    menu.setBottomRightLabel(
                                        "${it.currentStudyUnitIndex} از ${it.sessionUnitsCount}"
                                    )
                                    viewModel.prepareStudyUnit()
                                }
                            }
                            is StudyViewModel.StudyUiEvents.ErrorPreparingNextStudyUnit -> {

                            }
                            is StudyViewModel.StudyUiEvents.FirstUnitOfTheDayForUserWithExperience -> {
                                menu.sayGreetingAndDay(it.unitIcon)
                            }
                            is StudyViewModel.StudyUiEvents.FirstUnitOfTheDayForUserWithoutExperience -> {
                                menu.sayIntroduction(it.unitIcon)
                            }
                            is StudyViewModel.StudyUiEvents.SecondUnitOfTheDayForUserWithoutExperience -> {
                                menu.sayNowTouchThisBigButton(it.unitIcon)
                            }
                            is StudyViewModel.StudyUiEvents.ThirdUnitOfTheDayForUserWithoutExperience -> {
                                menu.animateBigIcon(it.unitIcon, true)
                                menu.sayLetsSeeWhatsNext()
                            }
                            is StudyViewModel.StudyUiEvents.FourthUnitOfTheDayForUserWithoutExperience -> {
                                menu.animateBigIcon(it.unitIcon, true)
                                menu.sayYouKnowWhatToDo()
                            }
                            is StudyViewModel.StudyUiEvents.OtherUnitsOfTheDay -> {
                                menu.animateBigIcon(it.unitIcon, true)
                                menu.sayTouchTheBigButton()
                            }
                            is StudyViewModel.StudyUiEvents.ReadyForStartUnit -> {
                                clearFragmentResult(Constants.UNIT_REQUEST_KEY)
                                clearFragmentResultListener(Constants.UNIT_REQUEST_KEY)
                                setFragmentResultListener(Constants.UNIT_REQUEST_KEY) { _, bundle ->
                                    if (bundle.getBoolean("unitCompleted", false)) {
                                        viewModel.submitUserProgress()
                                    }
                                }
                                findNavController().navigate(
                                    StudyFragmentDirections.actionGlobalUnitFragment(
                                        it.unitId,
                                        sessionData = args.sessionData,
                                        OpenType.STUDY,
                                        false,
                                        it.starColor
                                    )
                                )
                            }
                            is StudyViewModel.StudyUiEvents.ErrorSubmittingUserProgress -> {}
                            is StudyViewModel.StudyUiEvents.StudyUnitCompleted -> {
                                ConfigManager.getInstance().updateConfigPaths(
                                    "menu",
                                    true,
                                    "fa"
                                )
                                menu.animateStarToPosition(it.starIndex, it.starColor)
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
            mainViewController.setBottomLeftLabelVisibility(true)
        }
        mainViewController.setOnSectionStartListener {
            menu.setOnBigIconClickListener {
                viewModel.onUnitIconClick()
            }
            menu.secretDialog.setOnSecretAreaClickListener {
                findNavController().navigate(
                    StudyFragmentDirections.actionGlobalSettingsFragment(
                        args.sessionData,
                        arrayOf(
                            ConfigManager.getInstance().reviewPassword,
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
            viewModel.startStudy()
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