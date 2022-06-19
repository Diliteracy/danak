package org.onebillion.onecourse.feature.startup.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import org.onebillion.onecourse.R

@AndroidEntryPoint
class StartupFragment : Fragment() {
    private val startupViewModel: StartupViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_startup, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        lifecycleScope.launchWhenStarted {
            startupViewModel.uiEvents.collectLatest { event ->
                when (event) {
                    is StartupViewModel.StartupUiEvents.AssetsNotComplete ->
                        StartupFragmentDirections
                            .actionGlobalAssetManagementFragment(event.sessionData)
                    is StartupViewModel.StartupUiEvents.ActiveUserNotFound ->
                        StartupFragmentDirections
                            .actionGlobalUserManagementFragment(event.sessionData)
                    is StartupViewModel.StartupUiEvents.ActiveListNotFound ->
                        StartupFragmentDirections
                            .actionGlobalListManagementFragment(event.sessionData)
                    is StartupViewModel.StartupUiEvents.StudyWorkDayIsComplete ->
                        StartupFragmentDirections
                            .actionStartupFragmentToGridFragment(event.sessionData)
                    is StartupViewModel.StartupUiEvents.StudyWorkDayIsNotComplete ->
                        StartupFragmentDirections
                            .actionStartupFragmentToSplashScreenFragment(event.sessionData)
                }
            }
        }
    }
}