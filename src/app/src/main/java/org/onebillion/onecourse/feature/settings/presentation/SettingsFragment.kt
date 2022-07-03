package org.onebillion.onecourse.feature.asset_management.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.settings.presentation.SettingsViewModel

@AndroidEntryPoint
class SettingsFragment : DialogFragment() {
    private val viewModel: SettingsViewModel by viewModels()
    private val args: SettingsFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        lifecycleScope.launchWhenStarted {
            viewModel.uiEvents.collectLatest {
                when (it) {
                    SettingsViewModel.SettingsUiEvents.ExitNightModePasswordEntered -> {}
                    SettingsViewModel.SettingsUiEvents.ExplorerErrorPageNotFound -> {}
                    is SettingsViewModel.SettingsUiEvents.ExplorerPasswordEntered -> {}
                    SettingsViewModel.SettingsUiEvents.ListManagementPasswordEntered -> {}
                    SettingsViewModel.SettingsUiEvents.ProgressErrorWrongNumber -> {}
                    SettingsViewModel.SettingsUiEvents.ReturnFromReviewPasswordEntered -> {
                        findNavController().navigate(
                            SettingsFragmentDirections.actionSettingsFragmentToSplashScreenFragment(
                                args.sessionData
                            )
                        )
                    }
                    SettingsViewModel.SettingsUiEvents.ReviewPasswordEntered -> {
                        findNavController().navigate(
                            SettingsFragmentDirections.actionSettingsFragmentToReviewFragment(
                                args.sessionData, false
                            )
                        )
                    }
                    SettingsViewModel.SettingsUiEvents.StartUnitErrorUnitNotFound -> {}
                    is SettingsViewModel.SettingsUiEvents.StartUnitPasswordEntered -> {}
                    SettingsViewModel.SettingsUiEvents.UserManagementPasswordEntered -> {}
                }
            }
        }

        val passwordEditText = view.findViewById<TextInputEditText>(R.id.et_settings_password)
        val submitButton = view.findViewById<MaterialButton>(R.id.bt_settings_submit)

        submitButton.setOnClickListener {
            viewModel.submitPassword(passwordEditText.text.toString())
        }
    }
}