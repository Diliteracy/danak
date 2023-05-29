package org.danakapp.danak.feature.asset_management.presentation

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
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.textview.MaterialTextView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import org.danakapp.danak.feature.telemetry.presentation.TelemetryViewModel
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.R
import org.danakapp.danak.core.StringResource

@AndroidEntryPoint
class AssetManagementFragment : Fragment() {
    private val viewModel: AssetManagementViewModel by viewModels()
    private val telemetryViewModel: TelemetryViewModel by viewModels()

    private lateinit var messageView: MaterialTextView
    private lateinit var percentageView: MaterialTextView
    private lateinit var progressView: MaterialTextView
    private lateinit var progressBar: ProgressBar
    private lateinit var retryView: AppCompatButton
    private lateinit var stopView: AppCompatButton
    private lateinit var imageView: AppCompatImageView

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
        stopView = view.findViewById(R.id.stop_button)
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
                                    .show()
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
                    viewModel.installationProgress.collectLatest {
                        if (it == -1f) {
                            setIndeterminateProgress(true)
                        } else {
                            setProgress(it)
                        }
                    }
                }
                launch {
                    viewModel.totalAssetsSize.combine(viewModel.installedAssetsSize) { totalAssetsSize, installedAssetsSize ->
                        if (totalAssetsSize == 0L) {
                            null
                        } else {
                            getString(
                                R.string.installation_progress,
                                installedAssetsSize,
                                totalAssetsSize
                            )
                        }
                    }.collectLatest {
                        if (it != null) {
                            progressView.visibility = View.VISIBLE
                            progressView.text = it
                        } else {
                            progressView.visibility = View.INVISIBLE
                        }
                    }
                }
                launch {
                    viewModel.retryButtonVisibility.collectLatest {
                        retryView.visibility = if (it) View.VISIBLE else View.INVISIBLE
                    }
                }
                launch {
                    viewModel.stopButtonVisibility.collectLatest {
                        stopView.visibility = if (it) View.VISIBLE else View.INVISIBLE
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
                    viewModel.isDatabaseBeingUpdated.collectLatest {
                        if (it) {
                            setIndeterminateProgress(true)
                            setMessage(
                                StringResource(R.string.finishing_installation).asString(
                                    requireContext()
                                ), ContextCompat.getColor(requireContext(), R.color.blue)
                            )
                        }
                    }
                }
            }
        }

        retryView.setOnClickListener {
            viewModel.startAssetsInstallation()
        }

        stopView.setOnClickListener {
            viewModel.stopAssetsInstallation()
        }

        viewModel.startAssetsInstallation()
    }

    override fun onResume() {
        super.onResume()
        telemetryViewModel.reportScreenResume(javaClass.simpleName)
    }

    private fun setDefaultValues() {
        imageView.visibility = View.INVISIBLE
        setMessage(getString(R.string.checking_necessary_asset_files), Color.BLACK)
    }

    private fun setProgress(progressPercentage: Float) {
        setIndeterminateProgress(false)
        progressBar.progress = progressPercentage.toInt()
        percentageView.text = getString(
            R.string.percentage,
            progressPercentage
        )
        percentageView.visibility = View.VISIBLE
    }

    private fun setIndeterminateProgress(indeterminate: Boolean) {
        progressBar.isIndeterminate = indeterminate
        percentageView.visibility = View.INVISIBLE
    }

    private fun setMessage(message: String, color: Int) {
        messageView.text = message
        messageView.setTextColor(color)
    }
}