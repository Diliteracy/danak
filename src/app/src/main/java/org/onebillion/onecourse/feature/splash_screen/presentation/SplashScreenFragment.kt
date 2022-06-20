package org.onebillion.onecourse.feature.splash_screen.presentation

import android.content.Context
import android.hardware.camera2.CameraManager
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.renderscript.RenderScript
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
import org.onebillion.controller.OBMainViewController.MainViewControllerStatusListener
import org.onebillion.controller.OBSectionController
import org.onebillion.onecourse.mainui.menu.SplashScreenMenu
import org.onebillion.opengl.OBGLView
import org.onebillion.opengl.OBRenderer
import java.util.concurrent.locks.ReentrantLock


@AndroidEntryPoint
class SplashScreenFragment : Fragment() {
    private val viewModel: SplashScreenViewModel by viewModels()
    private val args: SplashScreenFragmentArgs by navArgs()
    private val menu = SplashScreenMenu()
    private val renderer = OBRenderer()
    private val suspendLock = ReentrantLock()
    private lateinit var glSurfaceView: OBGLView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        glSurfaceView = OBGLView(requireActivity())
        glSurfaceView.preserveEGLContextOnPause = true
        glSurfaceView.setEGLContextClientVersion(2)
        glSurfaceView.setRenderer(renderer)
        glSurfaceView.renderMode = GLSurfaceView.RENDERMODE_WHEN_DIRTY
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

        OBMainViewController.createInstance(
            glSurfaceView,
            renderer,
            null,
            RenderScript.create(requireContext()),
            requireContext().getSystemService(Context.CAMERA_SERVICE) as CameraManager?,
            suspendLock,
            object : MainViewControllerStatusListener {
                override fun onPrepared() {
                    // TODO: use presenterName from sessionData
//                    menu.open(
//                        0, "presenterName=${args.sessionData.activeList!!.presenterName}"
//                    )
                    menu.open(
                        0, "presenterName="
                    )
                }

                override fun onSectionStarted(controller: OBSectionController) {
                    menu.sayTouchTheBigButton()
                }

                override fun onBackButtonClicked(
                    previousSection: OBSectionController,
                    currentSection: OBSectionController
                ) {
                }

                override fun onSectionPopped(
                    currentController: OBSectionController,
                    nextController: OBSectionController
                ) {
                }

                override fun onSectionFin(controller: OBSectionController) {
                }

                override fun onBackToPlayZoneMenu(thumbnail: String) {
                }

                override fun onBatteryStatusReceived() {
                }
            }
        )

        menu.setOnClickListener {
            viewModel.onBigButtonClick()
        }
    }

    override fun onPause() {
        super.onPause()

        OBMainViewController.getInstance().onPause()
        glSurfaceView.onPause()
        suspendLock.lock()
    }

    override fun onResume() {
        super.onResume()

        OBMainViewController.getInstance().onResume()
        glSurfaceView.onResume()
        try {
            suspendLock.unlock()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}