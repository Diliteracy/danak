package org.danakapp.danak.feature.unit.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.danakapp.danak.R
import org.danakapp.danak.core.Constants
import org.danakapp.danak.core.logger.AppMetricaTelemetryManager
import org.danakapp.danak.core.logger.TelemetryManager
import org.onebillion.controller.OBMainViewController
import org.onebillion.onecourse.unit.oc_diagnostics.OC_DiagnosticsManager
import org.onebillion.opengl.OBGLView
import org.onebillion.utils.ConfigManager
import org.onebillion.utils.OBUtils
import java.util.concurrent.locks.ReentrantLock
import javax.inject.Inject

/**
 * The  UnitFragment  class is a fragment used to display information about a unit.
 *
 */
@AndroidEntryPoint
class UnitFragment : Fragment(), TelemetryManager by AppMetricaTelemetryManager() {
    private val viewModel: UnitViewModel by viewModels()
    private val args: UnitFragmentArgs by navArgs()

    @Inject
    lateinit var suspendLock: ReentrantLock

    @Inject
    lateinit var glSurfaceView: OBGLView

    @Inject
    lateinit var mainViewController: OBMainViewController

    @Inject
    lateinit var diagnosticsManager: OC_DiagnosticsManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        OBMainViewController.setInstance(mainViewController)
        glSurfaceView.keepScreenOn = true
        return glSurfaceView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        registerTelemetryManager(
            context = requireActivity(),
            lifecycleOwner = viewLifecycleOwner,
            screenName = javaClass.simpleName,
            sessionData = args.sessionData,
            openedUnitId = args.unitId,
            unitOpenType = args.openType
        )

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiEvents.collectLatest {
                    when (it) {
                        is UnitViewModel.UiEvents.ReadyToStartUnit -> {
                            ConfigManager.getInstance().updateConfigPaths(
                                it.unit.config, false, "fa"
                            )
                            mainViewController.pushViewControllerWithNameConfig(
                                it.unit.target, it.unit.config,
                                true, false, it.unit.params
                            )
                        }

                        is UnitViewModel.UiEvents.ReadyToStartDiagnosticsUnit -> {
                            OC_DiagnosticsManager.setInstance(diagnosticsManager)
                            diagnosticsManager.setPassedUnits(it.unitsData)
                            ConfigManager.getInstance().updateConfigPaths(
                                it.unit.config, false, "fa"
                            )
                            mainViewController.pushViewControllerWithNameConfig(
                                it.unit.target, it.unit.config,
                                true, false, it.unit.params
                            )
                        }
                    }
                }
            }
        }

        mainViewController.setOnBackButtonClickListener { _, _ ->
            reportBackButtonClicked()
            setFragmentResult(
                Constants.UNIT_REQUEST_KEY,
                bundleOf("backButtonClicked" to true)
            )
            viewLifecycleOwner.lifecycleScope.launch {
                findNavController().navigateUp()
            }
        }

        mainViewController.setOnSectionFinListener {
            reportUnitFinished()

            if (args.withStar) {
                try {
                    val starColor =
                        if (args.starColor == -1)
                            OBUtils
                                .colorFromRGBString(ConfigManager.getInstance().defaultStarColor)
                        else
                            args.starColor
                    it.displayAward2(starColor)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            setFragmentResult(Constants.UNIT_REQUEST_KEY, bundleOf("unitCompleted" to true))
            viewLifecycleOwner.lifecycleScope.launch {
                findNavController().navigateUp()
            }
        }

        mainViewController.setOnSectionFinWithAdditionalDataListener { controller, additionalData ->
            reportUnitFinished()

            if (args.withStar) {
                try {
                    val starColor =
                        if (args.starColor == -1)
                            OBUtils
                                .colorFromRGBString(ConfigManager.getInstance().defaultStarColor)
                        else
                            args.starColor
                    controller.displayAward2(starColor)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            additionalData.putBoolean("unitCompleted", true)
            setFragmentResult(Constants.UNIT_REQUEST_KEY, additionalData)
            viewLifecycleOwner.lifecycleScope.launch {
                findNavController().navigateUp()
            }
        }

        mainViewController.setOnPrepareListener {
            mainViewController.showHideButtons(0)
            if (!args.isBackButtonVisible) {
                mainViewController.buttonFlags = OBMainViewController.SHOW_TOP_RIGHT_BUTTON
            }
            mainViewController.setTopLabel(getString(R.string.unit_information, args.unitId))

            viewModel.prepareUnit(args.unitId, args.unitStepInList.takeUnless { it == -1 })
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
        diagnosticsManager.onDestroy()
    }
}