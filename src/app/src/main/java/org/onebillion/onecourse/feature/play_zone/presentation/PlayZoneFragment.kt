package org.onebillion.onecourse.feature.asset_management.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.*
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import org.keepchildreninschool.core.Constants
import org.onebillion.controller.OBMainViewController
import org.onebillion.onecourse.feature.play_zone.presentation.PlayZoneViewModel
import org.onebillion.onecourse.mainui.menu.PlayZoneMenu
import org.onebillion.opengl.OBGLView
import org.onebillion.utils.ConfigManager
import java.util.concurrent.locks.ReentrantLock
import javax.inject.Inject

@AndroidEntryPoint
class PlayZoneFragment : Fragment() {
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
        lifecycleScope.launchWhenStarted {
            viewModel.uiEvents.collectLatest {
                when (it) {
                    is PlayZoneViewModel.PlayZoneUiEvents.ReadyToStart -> {
                        menu.createCircleButtons(it.unitIcons)
                        menu.loadMediaThumbnails(it.mediaThumbnails, it.mediaBorderColors)
                        menu.sayIntroduction()
                    }
                    is PlayZoneViewModel.PlayZoneUiEvents.ReadyForOpenLibrary -> {

                    }
                    is PlayZoneViewModel.PlayZoneUiEvents.ReadyForStartUnit -> {
                        setFragmentResultListener(
                            Constants.UNIT_REQUEST_KEY
                        ) { _, bundle ->
                            if (bundle.getBoolean("backButtonClicked", false) ||
                                bundle.getBoolean("unitCompleted", false)
                            ) {
                                ConfigManager.getInstance().updateConfigPaths(
                                    "menu",
                                    true,
                                    "fa"
                                )
                                menu.resetCircleButtonStatus()
                            }
                        }
                        findNavController().navigate(
                            StudyFragmentDirections.actionGlobalUnitFragment(
                                it.unitId
                            )
                        )
                    }
                    is PlayZoneViewModel.PlayZoneUiEvents.ReadyForPlayMedia -> {
                        menu.playMedia(it.mediaType, it.mediaDetail, it.mediaIndex)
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
            setFragmentResult(Constants.PLAYZONE_REQUEST_KEY, bundleOf("backButtonClicked" to true))
            lifecycleScope.launchWhenStarted {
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