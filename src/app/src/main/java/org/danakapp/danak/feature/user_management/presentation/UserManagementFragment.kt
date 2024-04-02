package org.danakapp.danak.feature.user_management.presentation

import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.AppCompatImageButton
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textview.MaterialTextView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.danakapp.danak.R
import org.danakapp.danak.feature.telemetry.presentation.TelemetryViewModel
import org.danakapp.danak.feature.user_management.domain.model.UserWithActiveness
import org.danakapp.danak.feature.user_management.presentation.adapter.UserListAdapter
import org.danakapp.danak.feature.user_management.presentation.adapter.UserListAdapter.DiffCallback
import org.danakapp.danak.util.setOnLongClickListener


/**
 * The UserManagementFragment class is a Fragment used for managing user-related functionality.
 */
@AndroidEntryPoint
class UserManagementFragment : Fragment() {
    private val viewModel: UserManagementViewModel by viewModels()
    private val telemetryViewModel: TelemetryViewModel by viewModels()
    private val args: UserManagementFragmentArgs by navArgs()

    private lateinit var finishButton: AppCompatImageButton
    private lateinit var formTitle: MaterialTextView
    private lateinit var formFirstName: TextInputEditText
    private lateinit var formLastName: TextInputEditText
    private lateinit var formSaveButton: MaterialButton
    private lateinit var addNewUserButton: MaterialButton
    private lateinit var usersRecyclerView: RecyclerView
    private lateinit var hiddenBox: AppCompatImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_user_management, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        finishButton = view.findViewById(R.id.finish_button)
        formTitle = view.findViewById(R.id.form_title)
        formFirstName = view.findViewById(R.id.et_first_name)
        formLastName = view.findViewById(R.id.et_last_name)
        formSaveButton = view.findViewById(R.id.form_save)
        addNewUserButton = view.findViewById(R.id.add_user)
        usersRecyclerView = view.findViewById(R.id.user_list)
        hiddenBox = view.findViewById(R.id.hidden_box)

        formFirstName.addTextChangedListener {
            viewModel.setFirstName(it.toString())
        }
        formLastName.addTextChangedListener {
            viewModel.setLastName(it.toString())
        }

        finishButton.setOnClickListener {
            findNavController().popBackStack(
                R.id.startupFragment, false
            )
        }

        usersRecyclerView.layoutManager = LinearLayoutManager(activity)
        usersRecyclerView.addItemDecoration(
            DividerItemDecoration(
                activity,
                DividerItemDecoration.VERTICAL
            )
        )
        val adapter =
            UserListAdapter(
                DiffCallback()
            )

        hiddenBox.setOnLongClickListener(5000L) {
            viewModel.onHiddenBoxClick()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiEvents.collectLatest {
                        when (it) {
                            is UserManagementViewModel.UiEvents.FailedSaveUser -> {
                                Toast.makeText(
                                    requireContext(),
                                    getString(it.messageId),
                                    Toast.LENGTH_LONG
                                ).show()
                            }

                            is UserManagementViewModel.UiEvents.SavedUserSuccessfully -> {
                                Toast.makeText(
                                    requireContext(),
                                    getString(it.messageId),
                                    Toast.LENGTH_LONG
                                ).show()
                            }

                            UserManagementViewModel.UiEvents.DeviceNotRegistered -> {
                                val alert: AlertDialog.Builder =
                                    AlertDialog.Builder(requireContext())
                                val edittext = EditText(requireActivity())
                                alert.setMessage(getString(R.string.settings_password))
                                alert.setView(edittext)
                                alert.setPositiveButton(
                                    getString(R.string.submit)
                                ) { _, _ ->
                                    val password = edittext.text.toString()
                                    val androidId = Settings.Secure.getString(
                                        requireContext().contentResolver,
                                        Settings.Secure.ANDROID_ID
                                    )
                                    viewModel.registerDeviceInServer(password, androidId)
                                }
                                alert.show()
                            }

                            is UserManagementViewModel.UiEvents.DeviceAlreadyRegistered -> {
                                val alert: AlertDialog.Builder =
                                    AlertDialog.Builder(requireContext())
                                val edittext = EditText(requireActivity())
                                edittext.setText(it.deviceId)
                                alert.setMessage(getString(R.string.settings_password))
                                alert.setView(edittext)
                                alert.setPositiveButton(
                                    getString(R.string.submit)
                                ) { _, _ ->
                                    val password = edittext.text.toString()
                                    val androidId = Settings.Secure.getString(
                                        requireContext().contentResolver,
                                        Settings.Secure.ANDROID_ID
                                    )
                                    viewModel.registerDeviceInServer(password, androidId)
                                }
                                alert.show()
                            }

                            UserManagementViewModel.UiEvents.DeviceRegistered -> {
                                Toast.makeText(
                                    requireContext(),
                                    R.string.device_registered,
                                    Toast.LENGTH_LONG
                                ).show()
                            }

                            is UserManagementViewModel.UiEvents.FailedRegisterDevice -> {
                                Toast.makeText(
                                    requireContext(),
                                    R.string.error_registering_device,
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                }
                launch {
                    viewModel.users.collectLatest {
                        adapter.setOnItemClickListener { index: Int ->
                            val item: UserWithActiveness = it[index]
                            viewModel.onUserItemClick(item.user)
                        }
                        usersRecyclerView.adapter = adapter
                        adapter.submitList(it)
                    }
                }
                launch {
                    viewModel.formTitle.collectLatest { title ->
                        formTitle.text = title?.let { getString(it) } ?: ""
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
                    viewModel.formFirstNameEnable.collectLatest {
                        formFirstName.isEnabled = it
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
                    viewModel.formLastNameEnable.collectLatest {
                        formLastName.isEnabled = it
                    }
                }
                launch {
                    viewModel.formSaveButtonEnable.collectLatest {
                        formSaveButton.isEnabled = it
                    }
                }
                launch {
                    viewModel.finishButtonVisible.collectLatest {
                        finishButton.visibility = if (it) View.VISIBLE else View.INVISIBLE
                    }
                }
            }
        }

        viewModel.retrieveUsers()

        formSaveButton.setOnClickListener {
            viewModel.onSaveButtonClick()
        }
        addNewUserButton.setOnClickListener {
            viewModel.onNewUserButtonClick()
        }
    }

    override fun onResume() {
        super.onResume()
        telemetryViewModel.reportScreenResume(javaClass.simpleName)
    }
}