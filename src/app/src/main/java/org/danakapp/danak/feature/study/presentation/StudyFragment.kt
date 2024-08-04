package org.danakapp.danak.feature.study.presentation

import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.clearFragmentResult
import androidx.fragment.app.clearFragmentResultListener
import androidx.fragment.app.setFragmentResultListener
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
import org.danakapp.danak.R
import org.danakapp.danak.core.Constants
import org.danakapp.danak.core.unit.OpenType
import org.danakapp.danak.feature.battery.presentation.BatteryViewModel
import org.danakapp.danak.feature.night.presentation.NightViewModel
import org.danakapp.danak.feature.telemetry.presentation.TelemetryViewModel
import org.danakapp.danak.util.navigateSafely
import org.onebillion.controller.OBMainViewController
import org.onebillion.onecourse.menu.StudyMenu
import org.onebillion.onecourse.unit.oc_diagnostics.OC_DiagnosticsQuestion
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

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    nightViewModel.uiEvents.collectLatest {
                        when (it) {
                            NightViewModel.UiEvents.ItIsNightTime -> {
                                findNavController().navigateSafely(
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
                                findNavController().navigateSafely(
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
                            is StudyViewModel.UiEvents.StudyStarted -> {
                                menu.resetStarBar(it.currentSessionUnitsCount)
                                if (it.starColors.isNotEmpty()) {
                                    menu.setStarBarColors(it.starColors)
                                    menu.showStarBar()
                                }
                            }

                            is StudyViewModel.UiEvents.ErrorStartingStudy -> {

                            }

                            is StudyViewModel.UiEvents.StudyCompleted -> {
                                findNavController().navigateSafely(
                                    StudyFragmentDirections.actionStudyFragmentToReviewFragment(
                                        args.sessionData,
                                        true
                                    )
                                )
                            }

                            is StudyViewModel.UiEvents.ReadyForStudyUnit -> {
                                if (nightViewModel.isNightTime()) {
                                    findNavController().navigateSafely(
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

                            is StudyViewModel.UiEvents.ErrorPreparingNextStudyUnit -> {

                            }

                            is StudyViewModel.UiEvents.FirstUnitOfTheDayForUserWithExperience -> {
                                menu.sayGreetingAndDay(it.unitIcon)
                            }

                            is StudyViewModel.UiEvents.FirstUnitOfTheDayForUserWithoutExperience -> {
                                menu.sayIntroduction(it.unitIcon)
                            }

                            is StudyViewModel.UiEvents.SecondUnitOfTheDayForUserWithoutExperience -> {
                                menu.sayNowTouchThisBigButton(it.unitIcon)
                            }

                            is StudyViewModel.UiEvents.ThirdUnitOfTheDayForUserWithoutExperience -> {
                                menu.animateBigIcon(it.unitIcon, false)
                                menu.sayLetsSeeWhatsNext()
                            }

                            is StudyViewModel.UiEvents.FourthUnitOfTheDayForUserWithoutExperience -> {
                                menu.animateBigIcon(it.unitIcon, true)
                                menu.sayYouKnowWhatToDo()
                            }

                            is StudyViewModel.UiEvents.OtherUnitsOfTheDay -> {
                                menu.animateBigIcon(it.unitIcon, true)
                                menu.sayTouchTheBigButton()
                            }

                            is StudyViewModel.UiEvents.ReadyForStartUnit -> {
                                clearFragmentResult(Constants.UNIT_REQUEST_KEY)
                                clearFragmentResultListener(Constants.UNIT_REQUEST_KEY)
                                setFragmentResultListener(Constants.UNIT_REQUEST_KEY) { _, bundle ->
                                    if (!bundle.getBoolean("unitCompleted", false)) {
                                        return@setFragmentResultListener
                                    }
                                    val totalQuestionsCount =
                                        bundle.getInt("totalQuestionsCount", -1)
                                    val wrongAnswersCount =
                                        bundle.getInt("wrongAnswersCount", -1)
                                    val question =
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            bundle.getParcelableArrayList(
                                                "questions",
                                                OC_DiagnosticsQuestion::class.java
                                            )
                                        } else {
                                            bundle.getParcelableArrayList("questions")
                                        }
                                    if (totalQuestionsCount != -1 && wrongAnswersCount != -1 && question != null) {
                                        val remedialUnits =
                                            bundle.getStringArrayList("remedialUnits")
                                        viewModel.submitDiagnosticsActivity(
                                            totalQuestionsCount,
                                            wrongAnswersCount,
                                            question,
                                            remedialUnits
                                        )
                                    } else {
                                        viewModel.submitUserProgress()
                                    }
                                }
                                findNavController().navigateSafely(
                                    StudyFragmentDirections.actionGlobalUnitFragment(
                                        it.unitId,
                                        sessionData = args.sessionData,
                                        OpenType.STUDY,
                                        false,
                                        it.starColor
                                    )
                                )
                            }

                            is StudyViewModel.UiEvents.ErrorSubmittingUserProgress -> {}
                            is StudyViewModel.UiEvents.StudyUnitCompleted -> {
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
            mainViewController.setBottomLeftLabelVisibility(false)
        }
        mainViewController.setOnSectionStartListener {
            menu.setOnBigIconClickListener {
                viewModel.onUnitIconClick()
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