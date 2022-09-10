package org.keepchildreninschool.danak.feature.about_us.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.feature.telemetry.presentation.TelemetryViewModel

@AndroidEntryPoint
class AboutUsFragment : Fragment() {
    private val viewModel: AboutUsViewModel by viewModels()
    private val telemetryViewModel: TelemetryViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_about_us, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiEvents.collectLatest {
                        when (it) {
                            AboutUsViewModel.UiEvents.TimerFinished -> {
                                findNavController().popBackStack(
                                    R.id.startupFragment, false
                                )
                            }
                        }
                    }
                }
            }
        }

        viewModel.startTimer()
    }

    override fun onResume() {
        super.onResume()
        telemetryViewModel.reportScreenResume(javaClass.simpleName)
    }
}