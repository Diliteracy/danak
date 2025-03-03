package org.danakapp.danak.feature.library.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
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
import org.danakapp.danak.core.battery.BatteryManager
import org.danakapp.danak.core.battery.LocalBatteryManager
import org.danakapp.danak.core.logger.AppMetricaTelemetryManager
import org.danakapp.danak.core.logger.TelemetryManager
import org.danakapp.danak.core.time.LocalNightTimeManager
import org.danakapp.danak.core.time.NightTimeManager
import org.danakapp.danak.core.unit.OpenType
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
class LibraryFragment : Fragment(), NightTimeManager by LocalNightTimeManager(),
    BatteryManager by LocalBatteryManager(), TelemetryManager by AppMetricaTelemetryManager() {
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
        registerNightTimeManager(
            context = requireActivity(),
            lifecycleOwner = viewLifecycleOwner,
            onNight = {
                findNavController().navigateSafely(
                    LibraryFragmentDirections.actionGlobalNightFragment(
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
                    LibraryFragmentDirections.actionGlobalBatteryFragment(
                        args.sessionData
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

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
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
            reportBackButtonClicked()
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