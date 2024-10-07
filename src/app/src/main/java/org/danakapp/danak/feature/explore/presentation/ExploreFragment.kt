package org.danakapp.danak.feature.explore.presentation

import android.content.Context.INPUT_METHOD_SERVICE
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import android.widget.RadioGroup
import androidx.core.widget.addTextChangedListener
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
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.textview.MaterialTextView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import org.danakapp.danak.R
import org.danakapp.danak.core.Constants
import org.danakapp.danak.core.unit.OpenType
import org.danakapp.danak.feature.battery.presentation.BatteryViewModel
import org.danakapp.danak.feature.night.presentation.NightViewModel
import org.danakapp.danak.feature.telemetry.presentation.TelemetryViewModel
import org.danakapp.danak.util.navigateSafely
import org.onebillion.controller.OBMainViewController
import org.onebillion.onecourse.menu.GridMenu
import org.onebillion.opengl.OBGLView
import org.onebillion.utils.ConfigManager
import org.onebillion.utils.OBUtils
import java.util.concurrent.locks.ReentrantLock
import javax.inject.Inject


/**
 * A fragment that displays explore content.
 *
 * This fragment is responsible for displaying explore content to the user.
 * It is part of the Android navigation component and is used in conjunction with a navigation graph.
 *
 * @see Fragment
 * @see AndroidEntryPoint
 */
@AndroidEntryPoint
class ExploreFragment : Fragment() {
    private val nightViewModel: NightViewModel by activityViewModels()
    private val batteryViewModel: BatteryViewModel by activityViewModels()
    private val telemetryViewModel: TelemetryViewModel by viewModels()
    private val viewModel: ExploreViewModel by viewModels()
    private val args: ExploreFragmentArgs by navArgs()
    private val menu = GridMenu()

    private lateinit var fromTotalPagesLabel: MaterialTextView
    private lateinit var searchInputLayout: TextInputLayout
    private lateinit var pageNumberLabel: MaterialAutoCompleteTextView
    private lateinit var nextResultButton: MaterialButton
    private lateinit var previousResultButton: MaterialButton
    private lateinit var searchOptions: RadioGroup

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

        val view = inflater.inflate(R.layout.fragment_explore, container, false)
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
                ExploreFragmentDirections.actionGlobalSettingsFragment(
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

        fromTotalPagesLabel = view.findViewById(R.id.from_total_page_number_label)
        searchInputLayout = view.findViewById(R.id.til_search)
        pageNumberLabel = view.findViewById(R.id.et_page_number)
        nextResultButton = view.findViewById(R.id.btn_next_result)
        previousResultButton = view.findViewById(R.id.btn_previous_result)
        searchOptions = view.findViewById(R.id.search_options)

        searchInputLayout.editText?.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                viewModel.searchForUnits()
            }
            false
        }

        searchInputLayout.setStartIconOnClickListener {
            try {
                val imm =
                    requireActivity().getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager?
                imm!!.hideSoftInputFromWindow(requireActivity().currentFocus?.windowToken, 0)
            } catch (_: Exception) {
            }
            viewModel.searchForUnits()
        }

        searchInputLayout.editText?.addTextChangedListener {
            viewModel.setSearchQuery(it.toString())
        }

        nextResultButton.setOnClickListener {
            viewModel.goToNextResult()
        }

        previousResultButton.setOnClickListener {
            viewModel.goToPreviousResult()
        }

        searchOptions.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rb_unit_id -> {
                    viewModel.setSearchOption(ExploreViewModel.SearchOption.SEARCH_BY_UNIT_ID)
                }

                R.id.rb_unit_target -> {
                    viewModel.setSearchOption(ExploreViewModel.SearchOption.SEARCH_BY_UNIT_TARGET)
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    nightViewModel.uiEvents.collectLatest {
                        when (it) {
                            NightViewModel.UiEvents.ItIsNightTime -> {
                                findNavController().navigateSafely(
                                    ExploreFragmentDirections.actionGlobalNightFragment(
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
                                    ExploreFragmentDirections.actionGlobalBatteryFragment(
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
                            is ExploreViewModel.UiEvents.ReadyForStartUnit -> {
                                clearFragmentResult(Constants.UNIT_REQUEST_KEY)
                                clearFragmentResultListener(Constants.UNIT_REQUEST_KEY)
                                setFragmentResultListener(Constants.UNIT_REQUEST_KEY) { _, bundle ->
                                    if (bundle.getBoolean("unitCompleted", false)) {
                                        menu.animateStarToSmallIcon(
                                            viewModel.units.value.indexOfFirst { unit ->
                                                unit.id == it.unitId &&
                                                        unit.stepInList == it.unitStepInList
                                            },
                                            OBUtils.colorFromRGBString(
                                                ConfigManager.getInstance().defaultStarColor
                                            )
                                        )
                                    }
                                    ConfigManager.getInstance().updateConfigPaths(
                                        "menu",
                                        true,
                                        "fa"
                                    )
                                    menu.makeMenuClickable()
                                    pageNumberLabel.setOnItemClickListener { _, _, position, _ ->
                                        viewModel.newPageNumberSelected(position + 1)
                                    }
                                }
                                findNavController().navigateSafely(
                                    ExploreFragmentDirections.actionGlobalUnitFragment(
                                        unitId = it.unitId,
                                        sessionData = args.sessionData,
                                        openType = OpenType.EXPLORE,
                                        unitStepInList = it.unitStepInList
                                    )
                                )
                            }

                            ExploreViewModel.UiEvents.ReadyForOpenPlayZone -> {
                                clearFragmentResult(Constants.PLAYZONE_REQUEST_KEY)
                                setFragmentResultListener(Constants.PLAYZONE_REQUEST_KEY) { _, bundle ->
                                    if (bundle.getBoolean("backButtonClicked", false)) {
                                        ConfigManager.getInstance().updateConfigPaths(
                                            "menu",
                                            true,
                                            "fa"
                                        )
                                        menu.sayReturnedFromPlayZoneMenu()
                                        pageNumberLabel.setOnItemClickListener { _, _, position, _ ->
                                            viewModel.newPageNumberSelected(position + 1)
                                        }
                                    }
                                }
                                findNavController().navigateSafely(
                                    ExploreFragmentDirections.actionExploreFragmentToPlayZoneFragment(
                                        args.sessionData
                                    )
                                )
                            }
                        }
                    }
                }
                launch {
                    viewModel.units
                        .combine(viewModel.currentFoundUnitIndexInPage) { units, foundUnitIndex ->
                            units to foundUnitIndex
                        }.collectLatest { (units, foundUnitIndex) ->
                            if (!mainViewController.inited)
                                return@collectLatest

                            with(menu) {
                                resetGrid(units.map { it.icon })
                                showGrid()
                                showPlayZoneBox()

                                removeSmallIconsBorders()
                                if (foundUnitIndex != -1) {
                                    addBorderToSmallIcon(foundUnitIndex, Color.RED, 4)
                                }
                            }
                        }
                }
                launch {
                    viewModel.nextPageButtonVisibility.collectLatest {
                        if (it) {
                            menu.showNextGridButton()
                        } else {
                            menu.hideNextGridButton()
                        }
                    }
                }
                launch {
                    viewModel.previousPageButtonVisibility.collectLatest {
                        if (it) {
                            menu.showPreviousGridButton()
                        } else {
                            menu.hidePreviousGridButton()
                        }
                    }
                }
                launch {
                    viewModel.pageNumber.collectLatest {
                        pageNumberLabel.setText(it.toString(), false)
                    }
                }
                launch {
                    viewModel.pagesCount.collectLatest { pagesCount ->
                        if (pagesCount == null) {
                            return@collectLatest
                        }
                        val pageNumbers = Array(pagesCount) { "${it + 1}" }
                        pageNumberLabel.setSimpleItems(pageNumbers)

                        fromTotalPagesLabel.text = getString(R.string.from_total_pages, pagesCount)
                    }
                }
                launch {
                    viewModel.nextSearchResultButtonEnabledness.collectLatest {
                        nextResultButton.isEnabled = it
                    }
                }
                launch {
                    viewModel.previousSearchResultButtonEnabledness.collectLatest {
                        previousResultButton.isEnabled = it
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
            menu.setOnNextGridButtonClickListener {
                menu.hideGrid()
                viewModel.exploreNextPage()
                menu.makeMenuClickable()
            }
            menu.setOnPreviousGridButtonClickListener {
                menu.hideGrid()
                viewModel.explorePreviousPage()
                menu.makeMenuClickable()
            }
            pageNumberLabel.setOnItemClickListener { _, _, position, _ ->
                viewModel.newPageNumberSelected(position + 1)
            }
            viewModel.explorePage(args.initialPageNumber)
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