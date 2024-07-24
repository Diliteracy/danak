package org.danakapp.danak.feature.user_management.presentation

import android.annotation.SuppressLint
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textview.MaterialTextView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.danakapp.danak.R
import org.danakapp.danak.feature.telemetry.presentation.TelemetryViewModel


/**
 * The RecoverUserFragment class is a Fragment used for recovering users functionality.
 */
@AndroidEntryPoint
class RecoverUserFragment : DialogFragment() {
    private val viewModel: UserManagementViewModel by activityViewModels()
    private val telemetryViewModel: TelemetryViewModel by viewModels()

    private lateinit var formError: MaterialTextView
    private lateinit var formRecoveryPhrase: TextInputEditText
    private lateinit var formRecoverButton: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_recover_user, container, false)
    }

    @SuppressLint("HardwareIds")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        formError = view.findViewById(R.id.form_error)
        formRecoveryPhrase = view.findViewById(R.id.et_recovery_phrase)
        formRecoverButton = view.findViewById(R.id.form_recover)

        formRecoveryPhrase.addTextChangedListener {
            viewModel.setRecoveryPhrase(it.toString())
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.isRecoveryLoading.collectLatest { isLoading ->
                        if (isLoading) {
                            formError.visibility = View.INVISIBLE
                            formRecoveryPhrase.isEnabled = false
                            formRecoverButton.setText(R.string.recovering)
                        } else {
                            formRecoveryPhrase.isEnabled = true
                            formRecoverButton.setText(R.string.recover)
                        }
                    }
                }
                launch {
                    viewModel.recoveryUserUiEvents.collectLatest {
                        when (it) {
                            is UserManagementViewModel.RecoveryUserUiEvents.FailedRecoverUser -> {
                                formError.text = getString(it.messageId)
                                formError.visibility = View.VISIBLE
                            }

                            is UserManagementViewModel.RecoveryUserUiEvents.RecoveredUserSuccessfully -> {
                                formError.visibility = View.INVISIBLE
                                Toast.makeText(
                                    requireContext(),
                                    getString(it.messageId, it.userFirstName, it.userLastName),
                                    Toast.LENGTH_LONG
                                ).show()
                                findNavController().navigateUp()
                            }
                        }
                    }
                }
                launch {
                    viewModel.formRecoveryPhrase.collectLatest {
                        val cursorPosition =
                            if (formRecoveryPhrase.text.toString().length > it.length) it.length
                            else formRecoveryPhrase.selectionEnd
                        formRecoveryPhrase.setText(it)
                        formRecoveryPhrase.setSelection(cursorPosition)
                    }
                }
                launch {
                    viewModel.formRecoverButtonEnable.collectLatest {
                        formRecoverButton.isEnabled = it
                    }
                }
            }
        }

        formRecoverButton.setOnClickListener {
            viewModel.onRecoverButtonClick(
                Settings.Secure.getString(
                    requireContext().contentResolver,
                    Settings.Secure.ANDROID_ID
                )
            )
        }

        viewModel.resetForm()
    }

    override fun onResume() {
        super.onResume()
        telemetryViewModel.reportScreenResume(javaClass.simpleName)
    }
}