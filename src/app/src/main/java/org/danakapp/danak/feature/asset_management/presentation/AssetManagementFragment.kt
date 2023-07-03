package org.danakapp.danak.feature.asset_management.presentation

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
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
import org.danakapp.danak.R
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.telemetry.presentation.TelemetryViewModel

/**
 * This class represents a fragment for managing assets.
 * It extends the Fragment class and provides methods for managing assets.
 *
 * @author [Your Name]
 * @version 1.0
 */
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
     * Sets the default values.
     */
    private fun setDefaultValues() {
        imageView.visibility = View.INVISIBLE
        setMessage(getString(R.string.checking_necessary_asset_files), Color.BLACK)
    }

    /**
     * Sets the progress.
     *
     * @param progressPercentage The progress percentage to set.
     */
    private fun setProgress(progressPercentage: Float) {
        setIndeterminateProgress(false)
        progressBar.progress = progressPercentage.toInt()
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

    /**
     * Sets the message and color.
     *
     * @param message The message to set.
     * @param color The color to set.
     */
    private fun setMessage(message: String, color: Int) {
        messageView.text = message
        messageView.setTextColor(color)
    }
}