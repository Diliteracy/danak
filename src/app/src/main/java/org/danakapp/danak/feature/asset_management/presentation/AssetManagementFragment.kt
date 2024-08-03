package org.danakapp.danak.feature.asset_management.presentation

import android.os.Bundle
import android.text.method.LinkMovementMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.AppCompatButton
import androidx.core.text.HtmlCompat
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
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.R
import org.danakapp.danak.feature.telemetry.presentation.TelemetryViewModel
import kotlin.math.roundToInt


/**
 * This class represents a fragment for managing assets.
 * It extends the Fragment class and provides methods for managing assets.
 *
 */
@AndroidEntryPoint
class AssetManagementFragment : Fragment() {
    private val viewModel: AssetManagementViewModel by viewModels()
    private val telemetryViewModel: TelemetryViewModel by viewModels()

    private lateinit var messageView: MaterialTextView
    private lateinit var errorView: MaterialTextView
    private lateinit var percentageView: MaterialTextView
    private lateinit var progressView: MaterialTextView
    private lateinit var progressBar: ProgressBar
    private lateinit var retryView: AppCompatButton
    private lateinit var stopView: AppCompatButton
    private lateinit var offlineInstallationView: AppCompatButton
    private lateinit var factsView: MaterialTextView

    private val zipFilePickerLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let {
                viewModel.startOfflineInstallation(it)
            }
        }

    /**
     * Inflates the layout for this fragment.
     *
     * @param inflater The LayoutInflater object that can be used to inflate any views in the fragment.
     * @param container If non-null, this is the parent view that the fragment's UI should be attached to.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state as given here.
     * @return The View for the fragment's UI, or null.
     */
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_asset_management, container, false)
    }

    /**
     * This method overrides the [onViewCreated] method of the [Fragment] class and initializes the views
     * and sets default values. It also listens to various LiveData objects from the ViewModel and updates
     * the UI accordingly.
     *
     * @param view The [View] object returned by the [Fragment.onCreateView] method.
     * @param savedInstanceState The [Bundle] object containing the saved state of the Fragment.
     * @return void
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        messageView = view.findViewById(R.id.message_textview)
        errorView = view.findViewById(R.id.error_textview)
        percentageView = view.findViewById(R.id.percentage_textview)
        progressView = view.findViewById(R.id.progress_textview)
        progressBar = view.findViewById(R.id.download_progressbar)
        retryView = view.findViewById(R.id.retry_button)
        stopView = view.findViewById(R.id.stop_button)
        offlineInstallationView = view.findViewById(R.id.offline_installation_button)
        factsView = view.findViewById(R.id.facts_textview)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiEvents.collectLatest {
                        when (it) {
                            AssetManagementViewModel.UiEvents.AssetsInstallationFinishedSuccessfully -> {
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
                    viewModel.isRetryOnlineInstallationButtonEnabled.collectLatest {
                        retryView.isEnabled = it
                    }
                }
                launch {
                    viewModel.isStopButtonEnabled.collectLatest {
                        stopView.isEnabled = it
                    }
                }
                launch {
                    viewModel.isOfflineInstallationButtonEnabled.collectLatest {
                        offlineInstallationView.isEnabled = it
                    }
                }
                launch {
                    viewModel.message.collectLatest {
                        messageView.text = getString(it)
                    }
                }
                launch {
                    viewModel.error.collectLatest {
                        if (it == null) {
                            errorView.visibility = View.GONE
                            messageView.visibility = View.VISIBLE
                        } else {
                            val errorMessage = when (it) {
                                AssetManagementViewModel.Error.Stopped -> {
                                    getString(R.string.assets_installation_stopped)
                                }

                                AssetManagementViewModel.Error.OfflineZipFileMismatched -> {
                                    getString(
                                        R.string.error_offline_zip_file_mismatch,
                                        BuildConfig.VERSION_NAME
                                    )
                                }

                                is AssetManagementViewModel.Error.Failed -> {
                                    it.errorMessage ?: getString(R.string.error_install_assets)
                                }
                            }
                            errorView.text = errorMessage
                            messageView.visibility = View.INVISIBLE
                            errorView.visibility = View.VISIBLE
                        }
                    }
                }
                launch {
                    viewModel.fact.collectLatest {
                        if (it == null) {
                            factsView.visibility = View.INVISIBLE
                        } else {
                            factsView.visibility = View.VISIBLE
                            factsView.text =
                                HtmlCompat.fromHtml(it, HtmlCompat.FROM_HTML_MODE_LEGACY)
                            factsView.movementMethod = LinkMovementMethod.getInstance()
                        }
                    }
                }
            }
        }

        retryView.setOnClickListener {
            viewModel.startOnlineInstallation()
        }

        stopView.setOnClickListener {
            viewModel.stopAssetsInstallation()
        }

        offlineInstallationView.setOnClickListener {
            zipFilePickerLauncher.launch(arrayOf("application/zip"))
        }

        viewModel.populateFacts(resources.getStringArray(R.array.facts).asList())
        viewModel.startAssetsInstallation()
    }

    /**
     * This method is called when the activity is resumed. It reports the screen resume event to the telemetry view model.
     *
     * @see android.app.Activity#onResume()
     */
    override fun onResume() {
        super.onResume()
        telemetryViewModel.reportScreenResume(javaClass.simpleName)
    }

    /**
     * Sets the progress.
     *
     * @param progressPercentage The progress percentage to set.
     */
    private fun setProgress(progressPercentage: Float) {
        setIndeterminateProgress(false)
        progressBar.progress = progressPercentage.takeUnless { it.isNaN() }?.roundToInt() ?: 0
        percentageView.text = getString(
            R.string.percentage,
            progressPercentage
        )
        percentageView.visibility = View.VISIBLE
    }


    /**
     * Sets the indeterminate progress.
     *
     * @param indeterminate True if the progress is indeterminate, false otherwise.
     */
    private fun setIndeterminateProgress(indeterminate: Boolean) {
        progressBar.isIndeterminate = indeterminate
        percentageView.visibility = View.INVISIBLE
    }
}