package org.danakapp.danak.feature.settings.presentation

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.textview.MaterialTextView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.danakapp.danak.R
import org.danakapp.danak.core.unit.OpenType
import org.danakapp.danak.feature.night.presentation.NightViewModel
import org.danakapp.danak.feature.telemetry.presentation.TelemetryViewModel

@AndroidEntryPoint
class SimpleSettingsFragment : Fragment() {
    private val nightViewModel: NightViewModel by activityViewModels()
    private val telemetryViewModel: TelemetryViewModel by viewModels()
    private val viewModel: SettingsViewModel by viewModels()
    private val args: SimpleSettingsFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_simple_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val activeUserNameTextView = view.findViewById<MaterialTextView>(R.id.tw_active_user_name)
        val activeListNameTextView = view.findViewById<MaterialTextView>(R.id.tw_active_list_name)
        val activeListProgressBar = view.findViewById<LinearProgressIndicator>(R.id.lpi_list_progress)
        val activeListProgressTextView = view.findViewById<MaterialTextView>(R.id.tw_list_progress)
        val advancedSettingsAnswerInputLayout =
            view.findViewById<TextInputLayout>(R.id.til_advanced_settings_answer)
        val advancedSettingsAnswerEditText =
            view.findViewById<TextInputEditText>(R.id.et_advanced_settings_answer)
        val submitButton = view.findViewById<MaterialButton>(R.id.bt_settings_submit)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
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
                                advancedSettingsAnswerInputLayout.error = it.errorMessage.asString(requireContext())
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
                                advancedSettingsAnswerInputLayout.error = it.errorMessage.asString(requireContext())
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
                                advancedSettingsAnswerInputLayout.error =
                                    resources.getString(R.string.error_unit_not_found)
                            }
                            is SettingsViewModel.SettingsUiEvents.StartUnitPasswordEntered -> {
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
                            SettingsViewModel.SettingsUiEvents.DatabaseRefreshed -> {
                                findNavController().popBackStack(
                                    R.id.startupFragment, false
                                )
                            }
                            is SettingsViewModel.SettingsUiEvents.RefreshDatabaseError -> {
                                advancedSettingsAnswerInputLayout.error = it.errorMessage.asString(requireContext())
                            }
                            SettingsViewModel.SettingsUiEvents.ReportPasswordEntered -> {
                                requireContext().startService(
                                    Intent(requireContext(), ReportProgressService::class.java)
                                )
                                findNavController().navigateUp()
                            }
                            SettingsViewModel.SettingsUiEvents.ErrorWrongAnswer -> {
                                advancedSettingsAnswerInputLayout.error =
                                    resources.getString(R.string.error_wrong_answer)
                            }
                            is SettingsViewModel.SettingsUiEvents.UserProgressInActiveListRetrieved -> {
                                activeListProgressBar.max = it.listProgress.totalUnitsCount
                                activeListProgressBar.progress = it.listProgress.completedUnitsCount
                                activeListProgressTextView.text = getString(
                                    R.string.completion,
                                    it.listProgress.completedUnitsCount,
                                    it.listProgress.totalUnitsCount
                                )
                            }
                            SettingsViewModel.SettingsUiEvents.RightAdvancedSettingsAnswerEntered -> {
                                findNavController().navigate(
                                    SimpleSettingsFragmentDirections
                                        .actionSimpleSettingsFragmentToAdvancedSettingsFragment()
                                )
                            }
                        }
                    }
                }
                launch {
                    viewModel.advancedSettingsQuestion.collectLatest {
                        if (it != null) {
                            advancedSettingsAnswerInputLayout.hint = it.question
                        } else {
                            viewModel.determineAdvancedSettingsQuestion(
                                resources.getStringArray(R.array.settings_questions)
                            )
                        }
                    }
                }
            }
        }

        viewModel.retrieveUserProgress()

        activeUserNameTextView.text = getString(
            R.string.user_name,
            args.sessionData.activeUser!!.firstName,
            args.sessionData.activeUser!!.lastName
        )
        activeListNameTextView.text = args.sessionData.activeList!!.persianName

        submitButton.setOnClickListener {
            viewModel.submitUserInput(advancedSettingsAnswerEditText.text.toString())
        }
    }

    override fun onResume() {
        super.onResume()
        telemetryViewModel.reportScreenResume(javaClass.simpleName)
    }
}