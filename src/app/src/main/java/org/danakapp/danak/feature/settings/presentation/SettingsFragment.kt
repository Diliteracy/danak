package org.danakapp.danak.feature.settings.presentation

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.danakapp.danak.feature.telemetry.presentation.TelemetryViewModel
import org.danakapp.danak.core.unit.OpenType
import org.danakapp.danak.R
import org.danakapp.danak.core.Constants
import org.danakapp.danak.feature.night.presentation.NightViewModel

/**
 * This class represents a settings fragment that extends the Android [DialogFragment] class.
 *
 * It is annotated with [@AndroidEntryPoint] to enable dependency injection.
 */
@AndroidEntryPoint
class SettingsFragment : DialogFragment() {
    private val nightViewModel: NightViewModel by activityViewModels()
    private val telemetryViewModel: TelemetryViewModel by viewModels()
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
        val passwordInputLayout = view.findViewById<TextInputLayout>(R.id.til_settings_password)
        val passwordEditText = view.findViewById<TextInputEditText>(R.id.et_settings_password)
        val submitButton = view.findViewById<MaterialButton>(R.id.bt_settings_submit)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiEvents.collectLatest {
                    when (it) {
                        SettingsViewModel.SettingsUiEvents.ExitNightModePasswordEntered -> {
                            nightViewModel.disableNightMode()
                            Toast.makeText(
                                requireContext(),
                                getString(R.string.time_limit_disabled),
                                Toast.LENGTH_LONG
                            ).show()
                            if (args.restartAfterExitNightMode)
                                findNavController().popBackStack(
                                    R.id.startupFragment, false
                                )
                        }
                        is SettingsViewModel.SettingsUiEvents.ExplorerError -> {
                            passwordInputLayout.error = it.errorMessage.asString(requireContext())
                        }
                        is SettingsViewModel.SettingsUiEvents.ExplorerPasswordEntered -> {
                            findNavController().navigate(
                                SettingsFragmentDirections.actionGlobalExploreFragment(
                                    args.sessionData, it.pageNumber
                                )
                            )
                        }
                        SettingsViewModel.SettingsUiEvents.ListManagementPasswordEntered -> {
                            findNavController().navigate(
                                SettingsFragmentDirections.actionGlobalListManagementFragment(
                                    args.sessionData
                                )
                            )
                        }
                        is SettingsViewModel.SettingsUiEvents.ProgressError -> {
                            passwordInputLayout.error = it.errorMessage.asString(requireContext())
                        }
                        SettingsViewModel.SettingsUiEvents.ProgressUpdated -> {
                            findNavController().popBackStack(
                                R.id.startupFragment, false
                            )
                        }
                        SettingsViewModel.SettingsUiEvents.ReturnFromReviewPasswordEntered -> {
                            findNavController().navigate(
                                SettingsFragmentDirections.actionSettingsFragmentToHomeFragment(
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
                        SettingsViewModel.SettingsUiEvents.StartUnitErrorUnitNotFound -> {
                            passwordInputLayout.error =
                                resources.getString(R.string.error_unit_not_found)
                        }
                        is SettingsViewModel.SettingsUiEvents.StartUnitPasswordEntered -> {
                            clearFragmentResult(Constants.UNIT_REQUEST_KEY)
                            clearFragmentResultListener(Constants.UNIT_REQUEST_KEY)
                            findNavController().navigate(
                                SettingsFragmentDirections.actionGlobalUnitFragment(
                                    it.unitId,
                                    args.sessionData,
                                    OpenType.PASSWORD
                                )
                            )
                        }
                        SettingsViewModel.SettingsUiEvents.UserManagementPasswordEntered -> {
                            findNavController().navigate(
                                SettingsFragmentDirections.actionGlobalUserManagementFragment(
                                    args.sessionData
                                )
                            )
                        }
                        SettingsViewModel.SettingsUiEvents.RefreshDatabaseEntered -> {
                            findNavController().navigate(
                                SettingsFragmentDirections
                                    .actionGlobalInDatabaseSaveListsAndUnitsFragment()
                            )
                        }
                        SettingsViewModel.SettingsUiEvents.ReportPasswordEntered -> {
                            requireContext().startService(
                                Intent(requireContext(), ReportProgressService::class.java)
                            )
                            findNavController().navigateUp()
                        }
                        SettingsViewModel.SettingsUiEvents.ErrorWrongPassword -> {
                            passwordInputLayout.error =
                                resources.getString(R.string.error_wrong_password)
                        }
                    }
                }
            }
        }

        submitButton.setOnClickListener {
            viewModel.submitPassword(passwordEditText.text.toString())
        }
    }

    override fun onResume() {
        super.onResume()
        telemetryViewModel.reportScreenResume(javaClass.simpleName)
    }
}