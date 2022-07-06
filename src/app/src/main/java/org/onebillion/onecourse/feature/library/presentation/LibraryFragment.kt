package org.onebillion.onecourse.feature.asset_management.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import org.keepchildreninschool.core.Constants
import org.onebillion.controller.OBMainViewController
import org.onebillion.onecourse.feature.library.presentation.LibraryViewModel
import org.onebillion.onecourse.mainui.menu.LibraryMenu
import org.onebillion.opengl.OBGLView
import org.onebillion.utils.ConfigManager
import java.util.concurrent.locks.ReentrantLock
import javax.inject.Inject

@AndroidEntryPoint
class LibraryFragment : Fragment() {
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
        lifecycleScope.launchWhenStarted {
            viewModel.uiEvents.collectLatest {
                when (it) {
                    is LibraryViewModel.LibraryUiEvents.LibraryReady -> {
                        menu.createBookIcons(it.levelOneUnitIcons, 1)
                        menu.createBookIcons(it.levelTwoUnitIcons, 2)
                        menu.createBookIcons(it.levelThreeUnitIcons, 3)
                    }
                    is LibraryViewModel.LibraryUiEvents.ReadyForStartUnit -> {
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
                        findNavController().navigate(
                            StudyFragmentDirections.actionGlobalUnitFragment(
                                unitId = it.unitId
                            )
                        )
                    }
                }
            }
        }

        mainViewController.setOnBackButtonClickListener { _, _ ->
            setFragmentResult(
                Constants.LIBRARY_REQUEST_KEY,
                bundleOf("backButtonClicked" to true)
            )
            lifecycleScope.launchWhenStarted {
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