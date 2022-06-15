package org.onebillion.onecourse.feature.splash_screen.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.collectLatest
import org.onebillion.onecourse.feature.list_management.presentation.ListManagementViewModel
import org.onebillion.onecourse.mainui.menu.SplashScreenMenu
import org.onebillion.opengl.OBGLView
import org.onebillion.opengl.OBRenderer

class SplashScreenFragment : Fragment() {
    val splashScreenViewModel: SplashScreenViewModel by viewModels()
    val viewModel: ListManagementViewModel by activityViewModels()
    val menu = SplashScreenMenu()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val glSurfaceView = OBGLView(activity)
        glSurfaceView.preserveEGLContextOnPause = true
        glSurfaceView.setEGLContextClientVersion(2)
        glSurfaceView.setRenderer(OBRenderer())
        return glSurfaceView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        lifecycleScope.launchWhenStarted {
            splashScreenViewModel.presenterName.collectLatest {
                menu.open(0, "presenterName=$it")
            }
        }

        menu.setOnClickListener {
            viewModel.a()
        }
    }
}