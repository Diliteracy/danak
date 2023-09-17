package org.danakapp.danak.feature.settings.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.navigation.Navigation
import androidx.navigation.fragment.navArgs
import dagger.hilt.android.AndroidEntryPoint
import org.danakapp.danak.R
import org.danakapp.danak.feature.telemetry.presentation.TelemetryViewModel

/**
 * This class represents a settings fragment that extends the Android [DialogFragment] class.
 *
 * It is annotated with [@AndroidEntryPoint] to enable dependency injection.
 */
@AndroidEntryPoint
class SettingsFragment : DialogFragment() {
    private val telemetryViewModel: TelemetryViewModel by viewModels()
    private val args: SettingsFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val navHost = view.findViewById<View>(R.id.settings_nav_host_fragment)
        Navigation.findNavController(navHost)
            .setGraph(R.navigation.settings_nav_graph, args.toBundle())
    }

    override fun onResume() {
        super.onResume()
        telemetryViewModel.reportScreenResume(javaClass.simpleName)
    }
}