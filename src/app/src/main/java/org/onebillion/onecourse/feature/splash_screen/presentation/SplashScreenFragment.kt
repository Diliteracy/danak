package org.onebillion.onecourse.feature.splash_screen.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import org.onebillion.controller.OBMainViewController
import org.onebillion.onecourse.feature.asset_management.presentation.StudyFragmentDirections
import org.onebillion.onecourse.mainui.menu.SplashScreenMenu
import org.onebillion.opengl.OBGLView
import org.onebillion.utils.ConfigManager
import java.util.concurrent.locks.ReentrantLock
import javax.inject.Inject


@AndroidEntryPoint
class SplashScreenFragment : Fragment() {
    private val viewModel: SplashScreenViewModel by viewModels()
    private val args: SplashScreenFragmentArgs by navArgs()
    private val menu = SplashScreenMenu()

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
            viewModel.uiEvents.collectLatest { event ->
                when (event) {
                    is SplashScreenViewModel.SplashScreenUiEvents.UserReadyForStudy -> {
                        findNavController().navigate(
                            SplashScreenFragmentDirections
                                .actionSplashScreenFragmentToStudyFragment(args.sessionData)
                        )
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
            menu.setOnClickListener {
                viewModel.onBigButtonClick()
            }
            menu.secretDialog.setOnSecretAreaClickListener {
                findNavController().navigate(
                    SplashScreenFragmentDirections.actionGlobalSettingsFragment(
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
            menu.sayTouchTheBigButton()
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