package org.danakapp.danak.feature.play_zone.presentation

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
import org.onebillion.onecourse.menu.PlayZoneMenu
import org.onebillion.opengl.OBGLView
import org.onebillion.utils.ConfigManager
import java.util.concurrent.locks.ReentrantLock
import javax.inject.Inject

/**
 * This class represents a fragment for the play zone screen.
 *
 * It extends the [Fragment] class and is annotated with [@AndroidEntryPoint] to enable dependency injection.
 *
 * @see Fragment
 * @see AndroidEntryPoint
 */
@AndroidEntryPoint
class PlayZoneFragment : Fragment(), NightTimeManager by LocalNightTimeManager(),
    BatteryManager by LocalBatteryManager(), TelemetryManager by AppMetricaTelemetryManager() {
    private val viewModel: PlayZoneViewModel by viewModels()
    private val args: PlayZoneFragmentArgs by navArgs()
    private val menu = PlayZoneMenu()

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
                    PlayZoneFragmentDirections.actionGlobalNightFragment(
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
                    PlayZoneFragmentDirections.actionGlobalBatteryFragment(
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
                            is PlayZoneViewModel.PlayZoneUiEvents.ReadyToStart -> {
                                menu.createCircleButtons(it.unitIcons)
                                menu.loadMediaThumbnails(it.mediaThumbnails, it.mediaBorderColors)
                                menu.sayIntroduction()
                            }

                            is PlayZoneViewModel.PlayZoneUiEvents.ReadyForOpenLibrary -> {
                                clearFragmentResult(Constants.LIBRARY_REQUEST_KEY)
                                setFragmentResultListener(
                                    Constants.LIBRARY_REQUEST_KEY
                                ) { _, bundle ->
                                    if (bundle.getBoolean("backButtonClicked", false)) {
                                        ConfigManager.getInstance().updateConfigPaths(
                                            "menu",
                                            true,
                                            "fa"
                                        )
                                        mainViewController.onResume()
                                        menu.resetCircleButtonStatus()
                                    }
                                }
                                findNavController().navigateSafely(
                                    PlayZoneFragmentDirections.actionPlayZoneFragmentToLibraryFragment(
                                        args.sessionData
                                    )
                                )
                            }

                            is PlayZoneViewModel.PlayZoneUiEvents.ReadyForStartUnit -> {
                                clearFragmentResult(Constants.UNIT_REQUEST_KEY)
                                clearFragmentResultListener(Constants.UNIT_REQUEST_KEY)
                                setFragmentResultListener(
                                    Constants.UNIT_REQUEST_KEY
                                ) { _, bundle ->
                                    val isBackButtonClicked =
                                        bundle.getBoolean("backButtonClicked", false)
                                    val isUnitCompleted =
                                        bundle.getBoolean("unitCompleted", false)
                                    val mediaData =
                                        bundle.getString("mediaData", null)

                                    if (isBackButtonClicked || isUnitCompleted) {
                                        ConfigManager.getInstance().updateConfigPaths(
                                            "menu",
                                            true,
                                            "fa"
                                        )
                                        mainViewController.onResume()
                                        menu.resetCircleButtonStatus()
                                    }
                                    if (isUnitCompleted && mediaData != null) {
                                        viewModel.saveNewMedia(mediaData)
                                    }
                                }
                                findNavController().navigateSafely(
                                    PlayZoneFragmentDirections.actionGlobalUnitFragment(
                                        unitId = it.unitId,
                                        sessionData = args.sessionData,
                                        openType = OpenType.PLAYZONE,
                                        withStar = false
                                    )
                                )
                            }

                            is PlayZoneViewModel.PlayZoneUiEvents.ReadyForPlayMedia -> {
                                menu.playMedia(it.mediaType, it.mediaDetail, it.mediaIndex)
                            }

                            is PlayZoneViewModel.PlayZoneUiEvents.NewMediaSaved -> {
                                menu.animateMediaThumbnailOn(it.thumbnail, it.borderColor)
                            }

                            is PlayZoneViewModel.PlayZoneUiEvents.MediaDeleted -> {
                                menu.deleteMediaThumbnail(it.mediaIndex)
                            }
                        }
                    }
                }
            }
        }

        mainViewController.setOnPrepareListener {
            menu.open(
                0,
                "menu_playzone/intro=true/first=true" +
                        "/presenterName=${args.sessionData.activeList!!.presenterName}"
            )
            mainViewController.setBottomLeftLabelVisibility(false)
        }
        mainViewController.setOnBackButtonClickListener { _, _ ->
            reportBackButtonClicked()
            setFragmentResult(
                Constants.PLAYZONE_REQUEST_KEY, bundleOf("backButtonClicked" to true)
            )
            viewLifecycleOwner.lifecycleScope.launch {
                findNavController().navigateUp()
            }
        }
        mainViewController.setOnSectionStartListener {
            if (mainViewController.topController() is PlayZoneMenu) {
                menu.setOnCircleButtonClickEventListener {
                    viewModel.onUnitButtonClick(it)
                }
                menu.setOnMediaThumbnailClickEventListener {
                    viewModel.onMediaThumbnailClick(it)
                }
                menu.setOnMediaDeleteButtonClickEventListener {
                    viewModel.deleteMedia(it)
                }

                viewModel.startPlayZone()
            }
        }
        mainViewController.setOnSectionPopListener { _, _ ->
            menu.resetCircleButtonStatus()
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