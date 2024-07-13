package org.danakapp.danak.feature.user_management.presentation

import android.annotation.SuppressLint
import android.os.Bundle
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
import androidx.navigation.fragment.navArgs
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textview.MaterialTextView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.danakapp.danak.R
import org.danakapp.danak.feature.telemetry.presentation.TelemetryViewModel


/**
 * The EditUserFragment class is a Fragment used for editing users functionality.
 */
@AndroidEntryPoint
class EditUserFragment : DialogFragment() {
    private val viewModel: UserManagementViewModel by activityViewModels()
    private val telemetryViewModel: TelemetryViewModel by viewModels()
    private val args: EditUserFragmentArgs by navArgs()

    private lateinit var formTitle: MaterialTextView
    private lateinit var formError: MaterialTextView
    private lateinit var formFirstName: TextInputEditText
    private lateinit var formLastName: TextInputEditText
    private lateinit var formSaveButton: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_edit_user, container, false)
    }

    @SuppressLint("HardwareIds")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        formTitle = view.findViewById(R.id.form_title)
        formError = view.findViewById(R.id.form_error)
        formFirstName = view.findViewById(R.id.et_first_name)
        formLastName = view.findViewById(R.id.et_last_name)
        formSaveButton = view.findViewById(R.id.form_save)

        formFirstName.addTextChangedListener {
            viewModel.setFirstName(it.toString())
        }
        formLastName.addTextChangedListener {
            viewModel.setLastName(it.toString())
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.addEditUserUiEvents.collectLatest {
                        when (it) {
                            is UserManagementViewModel.AddEditUserUiEvents.FailedSaveUser -> {
                                formError.text = getString(it.messageId)
                                formError.visibility = View.VISIBLE
                            }

                            is UserManagementViewModel.AddEditUserUiEvents.SavedUserSuccessfully -> {
                                formError.visibility = View.INVISIBLE
                                Toast.makeText(
                                    requireContext(),
                                    getString(it.messageId),
                                    Toast.LENGTH_LONG
                                ).show()
                                findNavController().navigateUp()
                            }
                        }
                    }
                }
                launch {
                    viewModel.formFirstName.collectLatest {
                        val cursorPosition =
                            if (formFirstName.text.toString().length > it.length) it.length
                            else formFirstName.selectionEnd
                        formFirstName.setText(it)
                        formFirstName.setSelection(cursorPosition)
                    }
                }
                launch {
                    viewModel.formLastName.collectLatest {
                        val cursorPosition =
                            if (formLastName.text.toString().length > it.length) it.length
                            else formLastName.selectionEnd
                        formLastName.setText(it)
                        formLastName.setSelection(cursorPosition)
                    }
                }
                launch {
                    viewModel.formSaveButtonEnable.collectLatest {
                        formSaveButton.isEnabled = it
                    }
                }
            }
        }

        val user = viewModel.retrieveUserInfo(args.userId)
        if (user == null) {
            Toast.makeText(
                requireContext(),
                getString(R.string.error_retrieve_user_info),
                Toast.LENGTH_LONG
            ).show()
            viewModel.resetForm()
            findNavController().navigateUp()
        } else {
            viewModel.setFirstName(user.firstName)
            viewModel.setLastName(user.lastName)
        }

        formSaveButton.setOnClickListener {
            viewModel.onSaveButtonClick(user?.id)
        }
    }

    override fun onResume() {
        super.onResume()
        telemetryViewModel.reportScreenResume(javaClass.simpleName)
    }
}