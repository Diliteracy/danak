package org.danakapp.danak.feature.in_app_update.presentation

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton
import com.google.android.material.textview.MaterialTextView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.R
import org.danakapp.danak.core.logger.AppMetricaTelemetryManager
import org.danakapp.danak.core.logger.TelemetryManager
import java.io.File

/**
 * This class represents a fragment for handling in-app updates.
 *
 * The fragment is responsible for managing the UI and user interactions related to in-app updates.
 * It provides methods to check for updates, start the update process, and handle the update flow.
 *
 * @see Fragment
 * @see AndroidEntryPoint
 */
@AndroidEntryPoint
class InAppUpdateFragment : Fragment(), TelemetryManager by AppMetricaTelemetryManager() {
    private val viewModel: InAppUpdateViewModel by viewModels()

    private val unknownAppSourceDialog = registerForActivityResult(
        StartActivityForResult()
    ) { result: ActivityResult ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.prepareApkFile()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_update_app, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        registerTelemetryManager(
            context = requireActivity(),
            lifecycleOwner = viewLifecycleOwner,
            screenName = javaClass.simpleName
        )

        val titleTextView = view.findViewById<MaterialTextView>(R.id.title)
        val progressBar = view.findViewById<ProgressBar>(R.id.download_apk_progress)
        val updateNowButton = view.findViewById<MaterialButton>(R.id.update_now)
        val remindTomorrowButton = view.findViewById<MaterialButton>(R.id.remind_tomorrow)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.downloadingApkFileProgress.collectLatest {
                        if (it == -1) {
                            titleTextView.setText(R.string.new_version_available_do_you_want_to_update)
                            updateNowButton.visibility = View.VISIBLE
                            remindTomorrowButton.visibility = View.VISIBLE
                            progressBar.visibility = View.GONE
                        } else {
                            titleTextView.setText(R.string.downloading_apk_file)
                            updateNowButton.visibility = View.GONE
                            remindTomorrowButton.visibility = View.GONE
                            progressBar.visibility = View.VISIBLE
                            progressBar.progress = it
                        }
                    }
                }
                launch {
                    viewModel.uiEvents.collectLatest {
                        when (it) {
                            is InAppUpdateViewModel.UiEvents.ApkFileReadyToInstall -> {
                                installApk(it.apkFile)
                                findNavController().popBackStack(
                                    R.id.startupFragment, false
                                )
                            }

                            InAppUpdateViewModel.UiEvents.UpdateFailed -> {
                                Toast.makeText(
                                    requireContext(),
                                    getString(R.string.error_updating_app),
                                    Toast.LENGTH_SHORT
                                ).show()
                                findNavController().popBackStack(
                                    R.id.startupFragment, false
                                )
                            }
                        }
                    }
                }
            }
        }

        updateNowButton.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                && !requireContext().packageManager.canRequestPackageInstalls()
            ) {
                val unknownAppSourceIntent: Intent = Intent()
                    .setAction(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)
                    .setData(
                        Uri.parse(
                            String.format(
                                "package:%s",
                                requireContext().packageName
                            )
                        )
                    )
                unknownAppSourceDialog.launch(unknownAppSourceIntent)
            } else {
                viewModel.prepareApkFile()
            }
        }

        remindTomorrowButton.setOnClickListener {
            viewModel.remindUpdateTomorrow()
            findNavController().popBackStack(
                R.id.startupFragment, false
            )
        }
    }

    private fun installApk(apkFile: File) {
        val apkInstallationIntent = Intent(Intent.ACTION_VIEW)
        apkInstallationIntent.setDataAndType(
            FileProvider.getUriForFile(
                requireActivity(),
                BuildConfig.APPLICATION_ID + ".provider",
                apkFile
            ),
            "application/vnd.android.package-archive"
        )
        apkInstallationIntent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION

        startActivity(apkInstallationIntent)
    }
}