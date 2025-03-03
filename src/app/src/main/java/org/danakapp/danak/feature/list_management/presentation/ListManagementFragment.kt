package org.danakapp.danak.feature.list_management.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageButton
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.textview.MaterialTextView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.danakapp.danak.R
import org.danakapp.danak.core.logger.AppMetricaTelemetryManager
import org.danakapp.danak.core.logger.TelemetryManager
import org.danakapp.danak.feature.list_management.presentation.adapter.ListsRecyclerAdapter

/**
 * This class represents a fragment for managing lists.
 *
 * It is annotated with [@AndroidEntryPoint] to enable dependency injection.
 * It extends the [Fragment] class.
 *
 * @see AndroidEntryPoint
 * @see Fragment
 */
@AndroidEntryPoint
class ListManagementFragment : Fragment(), TelemetryManager by AppMetricaTelemetryManager() {
    private val viewModel: ListManagementViewModel by viewModels()
    private val args: ListManagementFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_list_management, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        registerTelemetryManager(
            context = requireActivity(),
            lifecycleOwner = viewLifecycleOwner,
            screenName = javaClass.simpleName,
            sessionData = args.sessionData
        )

        val adapter = ListsRecyclerAdapter()
        val backButton = view.findViewById<AppCompatImageButton>(R.id.back_button)
        val userNameTextView = view.findViewById<MaterialTextView>(R.id.user_name)
        val listsRecyclerView = view.findViewById<RecyclerView>(R.id.lists_recycler)
        val loadingProgressBar =
            view.findViewById<CircularProgressIndicator>(R.id.loading_progressbar)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.lists.collectLatest {
                        if (it != null) {
                            adapter.submitList(it)
                        }
                    }
                }
                launch {
                    viewModel.isLoading.collectLatest {
                        if (it) {
                            listsRecyclerView.visibility = View.INVISIBLE
                            loadingProgressBar.visibility = View.VISIBLE
                        } else {
                            loadingProgressBar.visibility = View.INVISIBLE
                            listsRecyclerView.visibility = View.VISIBLE
                        }
                    }
                }
                launch {
                    viewModel.uiEvents.collectLatest {
                        when (it) {
                            ListManagementViewModel.ListManagementUiEvents.ActiveListChanged -> {
                                findNavController().popBackStack(
                                    R.id.startupFragment, false
                                )
                            }
                        }
                    }
                }
            }
        }

        backButton.visibility =
            if (args.sessionData.activeList != null) View.VISIBLE else View.INVISIBLE
        backButton.setOnClickListener {
            findNavController().navigateUp()
        }
        userNameTextView.text = getString(
            R.string.user_name,
            args.sessionData.activeUser!!.firstName,
            args.sessionData.activeUser!!.lastName
        )
        listsRecyclerView.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, true)
        listsRecyclerView.adapter = adapter
        adapter.setOnStartListClickListener {
            viewModel.onStartClick(it)
        }
        adapter.setOnStartOverListClickListener {
            viewModel.onStartOverClick(it)
        }
        adapter.setOnContinueListClickListener {
            viewModel.onContinueClick(it)
        }

        viewModel.startListManagement()
    }
}