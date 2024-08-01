package org.danakapp.danak.feature.user_management.presentation

import android.annotation.SuppressLint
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
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.danakapp.danak.R
import org.danakapp.danak.feature.telemetry.presentation.TelemetryViewModel
import org.danakapp.danak.feature.user_management.domain.model.UserWithActiveness
import org.danakapp.danak.feature.user_management.presentation.adapter.UserListAdapter
import org.danakapp.danak.feature.user_management.presentation.adapter.UserListAdapter.DiffCallback
import org.danakapp.danak.util.navigateSafely
import org.danakapp.danak.util.setOnLongClickListener


/**
 * The UserManagementFragment class is a Fragment used for managing user-related functionality.
 */
@AndroidEntryPoint
class UserManagementFragment : Fragment() {
    private val viewModel: UserManagementViewModel by activityViewModels()
    private val telemetryViewModel: TelemetryViewModel by viewModels()

    private lateinit var finishButton: AppCompatImageButton
    private lateinit var addNewUserButton: MaterialButton
    private lateinit var recoverUserButton: MaterialButton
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

    @SuppressLint("HardwareIds")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        finishButton = view.findViewById(R.id.finish_button)
        addNewUserButton = view.findViewById(R.id.add_user)
        recoverUserButton = view.findViewById(R.id.recover_user)
        usersRecyclerView = view.findViewById(R.id.user_list)
        hiddenBox = view.findViewById(R.id.hidden_box)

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
            viewModel.onHiddenBoxClick(
                androidId = Settings.Secure.getString(
                    requireContext().contentResolver,
                    Settings.Secure.ANDROID_ID
                )
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.registerDeviceUiEvents.collectLatest {
                        when (it) {
                            UserManagementViewModel.RegisterDeviceUiEvents.DeviceNotRegistered -> {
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

                            is UserManagementViewModel.RegisterDeviceUiEvents.DeviceAlreadyRegistered -> {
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

                            UserManagementViewModel.RegisterDeviceUiEvents.DeviceRegistered -> {
                                Toast.makeText(
                                    requireContext(),
                                    R.string.device_registered,
                                    Toast.LENGTH_LONG
                                ).show()
                            }

                            is UserManagementViewModel.RegisterDeviceUiEvents.FailedRegisterDevice -> {
                            }
                        }
                    }
                }
                launch {
                    viewModel.users.collectLatest {
                        usersRecyclerView.visibility = if (it.isEmpty()) View.GONE else View.VISIBLE

                        adapter.setOnItemClickListener { index ->
                            val item: UserWithActiveness = it[index]
                            viewModel.onUserItemClick(item.user)
                        }
                        adapter.setOnEditUserClickListener { index ->
                            val item: UserWithActiveness = it[index]
                            findNavController().navigateSafely(
                                UserManagementFragmentDirections
                                    .actionUserManagementFragmentToEditUserFragment(item.user.id)
                            )
                        }
                        usersRecyclerView.adapter = adapter
                        adapter.submitList(it)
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

        addNewUserButton.setOnClickListener {
            findNavController().navigateSafely(
                UserManagementFragmentDirections.actionUserManagementFragmentToAddUserFragment()
            )
        }
        recoverUserButton.setOnClickListener {
            findNavController().navigateSafely(
                UserManagementFragmentDirections.actionUserManagementFragmentToRecoverUserFragment()
            )
        }
    }

    override fun onResume() {
        super.onResume()
        telemetryViewModel.reportScreenResume(javaClass.simpleName)
    }
}