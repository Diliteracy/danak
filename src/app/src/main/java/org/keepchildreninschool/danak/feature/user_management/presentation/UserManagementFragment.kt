package org.keepchildreninschool.danak.feature.user_management.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.widget.AppCompatImageButton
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
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.user_management.domain.model.UserWithActiveness
import org.keepchildreninschool.danak.feature.user_management.presentation.adapter.UserListAdapter
import org.keepchildreninschool.danak.feature.user_management.presentation.adapter.UserListAdapter.DiffCallback
import javax.inject.Inject

@AndroidEntryPoint
class UserManagementFragment : Fragment() {
    private val viewModel: UserManagementViewModel by viewModels()
    private val args: UserManagementFragmentArgs by navArgs()

    @Inject
    lateinit var logger: Logger

    private lateinit var finishButton: AppCompatImageButton
    private lateinit var formTitle: MaterialTextView
    private lateinit var formFirstName: TextInputEditText
    private lateinit var formLastName: TextInputEditText
    private lateinit var formSaveButton: MaterialButton
    private lateinit var addNewUserButton: MaterialButton
    private lateinit var usersRecyclerView: RecyclerView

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

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiEvents.collectLatest {
                        when (it) {
                            is UserManagementViewModel.UiEvents.FailedSaveUser -> {
                                Toast.makeText(
                                    requireContext(),
                                    it.message.asString(requireContext()),
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                            is UserManagementViewModel.UiEvents.SavedUserSuccessfully -> {
                                Toast.makeText(
                                    requireContext(),
                                    it.message.asString(requireContext()),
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
                    viewModel.formTitle.collectLatest {
                        formTitle.text = it?.asString(requireContext()) ?: ""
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
        logger.putErrorEnvironmentValue("Screen", javaClass.simpleName)
        logger.putErrorEnvironmentValue("Active User", args.sessionData.activeUser.toString())
        logger.putErrorEnvironmentValue("Active List", args.sessionData.activeList.toString())
    }
}