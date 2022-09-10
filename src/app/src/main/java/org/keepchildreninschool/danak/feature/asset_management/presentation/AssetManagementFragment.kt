package org.keepchildreninschool.danak.feature.asset_management.presentation

import android.app.ProgressDialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.textview.MaterialTextView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.keepchildreninschool.danak.BuildConfig
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.feature.telemetry.presentation.TelemetryViewModel

@AndroidEntryPoint
class AssetManagementFragment : Fragment() {
    private val viewModel: AssetManagementViewModel by viewModels()
    private val telemetryViewModel: TelemetryViewModel by activityViewModels()

    private lateinit var messageView: MaterialTextView
    private lateinit var percentageView: MaterialTextView
    private lateinit var progressView: MaterialTextView
    private lateinit var progressBar: ProgressBar
    private lateinit var retryView: AppCompatButton
    private lateinit var imageView: AppCompatImageView

    private var progressDialog: ProgressDialog? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_asset_management, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        messageView = view.findViewById(R.id.message_textview)
        percentageView = view.findViewById(R.id.percentage_textview)
        progressView = view.findViewById(R.id.progress_textview)
        progressBar = view.findViewById(R.id.download_progressbar)
        retryView = view.findViewById(R.id.retry_button)
        imageView = view.findViewById(R.id.image_view)

        setDefaultValues()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiEvents.collectLatest {
                        when (it) {
                            AssetManagementViewModel.UiEvents.OfflineInstallationAvailable -> {
                                AlertDialog.Builder(requireContext())
                                    .setCancelable(false)
                                    .setMessage(
                                        getString(
                                            R.string.batch_folder_found_on_device,
                                            BuildConfig.VERSION_CODE
                                        )
                                    )
                                    .setNeutralButton(getString(R.string.install_online)) { _, _ ->
                                        viewModel.startOnlineInstallation()
                                    }
                                    .setPositiveButton(getString(R.string.install_offline)) { _, _ ->
                                        viewModel.startOfflineInstallation()
                                    }
                            }
                            AssetManagementViewModel.UiEvents.OfflineInstallationNotAvailable -> {
                                viewModel.startOnlineInstallation()
                            }
                            AssetManagementViewModel.UiEvents.AssetsInstallationFinishedSuccessfully -> {
                                viewModel.updateDatabase()
                            }
                            AssetManagementViewModel.UiEvents.InstallationFinished -> {
                                findNavController().popBackStack(
                                    R.id.startupFragment, false
                                )
                            }
                        }
                    }
                }
                launch {
                    viewModel.downloadProgress.collectLatest {
                        if (it == -1) {
                            setIndeterminateProgress(true)
                        } else {
                            setProgress(it)
                        }
                    }
                }
                launch {
                    viewModel.totalFilesCount.collectLatest {
                        setProgressText(totalItems = it)
                    }
                }
                launch {
                    viewModel.downloadedFilesCount.collectLatest {
                        setProgressText(doneItems = it)
                    }
                }
                launch {
                    viewModel.retryButtonVisibility.collectLatest {
                        retryView.visibility = if (it) View.VISIBLE else View.INVISIBLE
                    }
                }
                launch {
                    viewModel.error.collectLatest {
                        if (it == null) {
                            setMessage(
                                StringResource(R.string.installing_assets).asString(
                                    requireContext()
                                ), Color.BLACK
                            )
                        } else {
                            setMessage(
                                it.asString(requireContext()),
                                ContextCompat.getColor(requireContext(), R.color.red)
                            )
                        }
                    }
                }
                launch {
                    viewModel.image.collectLatest {
                        if (it == null) {
                            imageView.visibility = View.INVISIBLE
                        } else {
                            imageView.visibility = View.VISIBLE
                            imageView.setImageResource(it)
                        }
                    }
                }
                launch {
                    viewModel.updatingDatabase.collectLatest {
                        if (it) {
                            progressDialog = ProgressDialog.show(
                                requireContext(),
                                getString(R.string.please_wait),
                                getString(R.string.finishing_installation),
                                true,
                                false
                            )
                        } else {
                            progressDialog?.dismiss()
                        }
                    }
                }
            }
        }

        retryView.setOnClickListener {
            viewModel.startAssetManager()
        }

        viewModel.startAssetManager()
    }

    override fun onResume() {
        super.onResume()
        telemetryViewModel.reportScreenResume(javaClass.simpleName)
    }

    private fun setDefaultValues() {
        imageView.visibility = View.INVISIBLE
        setMessage(getString(R.string.checking_necessary_asset_files), Color.BLACK)
        setProgressText()
    }

    private fun setProgress(progressPercentage: Int) {
        setIndeterminateProgress(false)
        progressBar.progress = progressPercentage
        percentageView.text = "$progressPercentage%"
    }

    private fun setProgressText(totalItems: Int? = null, doneItems: Int? = null) {
        if (totalItems == null && doneItems == null)
            progressView.text = "-/-"
        else {
            var totalItemsString = progressView.text.split("/")[1]
            var doneItemsString = progressView.text.split("/")[0]
            totalItemsString = totalItems?.toString() ?: totalItemsString
            doneItemsString = doneItems?.toString() ?: doneItemsString
            progressView.text = "$doneItemsString/$totalItemsString"
        }
    }

    private fun setIndeterminateProgress(indeterminate: Boolean) {
        progressBar.isIndeterminate = indeterminate
    }

    private fun setMessage(message: String, color: Int) {
        messageView.text = message
        messageView.setTextColor(color)
    }
}