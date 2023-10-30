package org.danakapp.danak.feature.startup.presentation

import android.Manifest
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.danakapp.danak.R
import org.danakapp.danak.feature.night.presentation.NightViewModel
import org.danakapp.danak.feature.telemetry.presentation.TelemetryViewModel
import org.onebillion.utils.OBLogger

/**
 * This class represents a startup fragment in an Android application.
 *
 * It extends the [Fragment] class and is annotated with @AndroidEntryPoint to enable dependency injection using Hilt.
 *
 * @see Fragment
 * @see AndroidEntryPoint
 */
@AndroidEntryPoint
class StartupFragment : Fragment() {
    private val nightViewModel: NightViewModel by activityViewModels()
    private val telemetryViewModel: TelemetryViewModel by viewModels()
    private val viewModel: StartupViewModel by viewModels()

    private val allPermissions = buildList {
        add(Manifest.permission.ACCESS_WIFI_STATE)
        add(Manifest.permission.CHANGE_WIFI_STATE)
        add(Manifest.permission.RECORD_AUDIO)
        add(Manifest.permission.CAMERA)
        add(Manifest.permission.INTERNET)
        add(Manifest.permission.ACCESS_NETWORK_STATE)
        add(Manifest.permission.ACCESS_WIFI_STATE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
    }.toTypedArray()

    private val isSDKCompatible: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val layout = View(activity)
        layout.background = AppCompatResources.getDrawable(requireContext(), R.drawable.wallpaper)
        return layout
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiEvents.collectLatest { event ->
                    val destination = when (event) {
                        is StartupViewModel.StartupUiEvents.AssetsNotComplete ->
                            StartupFragmentDirections
                                .actionGlobalAssetManagementFragment(event.sessionData)

                        is StartupViewModel.StartupUiEvents.DatabaseNeedsUpdating ->
                            StartupFragmentDirections
                                .actionGlobalInDatabaseSaveListsAndUnitsFragment()

                        is StartupViewModel.StartupUiEvents.ActiveUserNotFound ->
                            StartupFragmentDirections
                                .actionGlobalUserManagementFragment(event.sessionData)

                        is StartupViewModel.StartupUiEvents.ActiveListNotFound ->
                            StartupFragmentDirections
                                .actionGlobalListManagementFragment(event.sessionData)

                        is StartupViewModel.StartupUiEvents.ItIsNightTime ->
                            StartupFragmentDirections
                                .actionGlobalNightFragment(event.sessionData)

                        is StartupViewModel.StartupUiEvents.StudyWorkDayIsComplete ->
                            StartupFragmentDirections
                                .actionStartupFragmentToReviewFragment(event.sessionData)

                        is StartupViewModel.StartupUiEvents.StudyWorkDayIsNotComplete ->
                            StartupFragmentDirections
                                .actionStartupFragmentToHomeFragment(event.sessionData)

                        is StartupViewModel.StartupUiEvents.AboutUsDoesNotAlreadyShown ->
                            StartupFragmentDirections
                                .actionGlobalAboutUsFragment(event.sessionData)

                        is StartupViewModel.StartupUiEvents.NewUpdateIsAvailable ->
                            StartupFragmentDirections
                                .actionGlobalInAppUpdateFragment()
                    }
                    findNavController().navigate(destination)
                }
            }
        }

        lifecycleScope.launch {
            viewModel.shouldDisplayTimeDialog.collectLatest {
                if (it)
                    displayTimeDialog(requireContext())
            }
        }

        val requestPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissionRequestsResult ->
            if (permissionRequestsResult.values.all { isGranted -> isGranted == true }) {
                viewModel.retrieveSessionData(nightViewModel.isNightModeEnable())
                viewModel.startProgressReportWorker()
                viewModel.startInAppUpdateWorker()
            } else {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.permissions_needed),
                    Toast.LENGTH_LONG
                ).show()
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                intent.data = Uri.fromParts(
                    "package",
                    requireContext().packageName,
                    null
                )
                startActivity(intent)
                requireActivity().finish()
            }
        }
        if (isAllPermissionGranted()) {
            viewModel.retrieveSessionData(nightViewModel.isNightModeEnable())
            viewModel.startProgressReportWorker()
            viewModel.startInAppUpdateWorker()
        } else {
            requestPermissionLauncher.launch(allPermissions)
        }
    }

    override fun onResume() {
        super.onResume()
        telemetryViewModel.reportScreenResume(javaClass.simpleName)
    }

    private fun isAllPermissionGranted(): Boolean {
        var allPermissionsOK = true
        for (permission in allPermissions) {
            val permissionGranted =
                selfPermissionGranted(permission) == PackageManager.PERMISSION_GRANTED
            OBLogger.log(
                "MainActivity.Permission "
                        + (if (permissionGranted) "" else "NOT ") + "granted: " + permission
            )
            allPermissionsOK = allPermissionsOK && permissionGranted
        }
        return allPermissionsOK
    }

    private fun selfPermissionGranted(permission: String): Int {
        // For Android < Android M, self permissions are always granted.
        val result = PackageManager.PERMISSION_GRANTED
        return if (isSDKCompatible) {
            ContextCompat.checkSelfPermission(requireContext(), permission)
        } else result
    }

    private fun displayTimeDialog(requireContext: Context) {
        val alert = AlertDialog.Builder(requireContext)
        alert.setTitle(R.string.dialog_time_Title)
        alert.setMessage(R.string.dialog_time_msg)

        alert.setPositiveButton(R.string.dialog_time_positive) { dialog, _ ->
            requireContext.startActivity(Intent(Settings.ACTION_DATE_SETTINGS))
            dialog.dismiss()
        }
        alert.setNegativeButton(R.string.dialog_time_negative) { dialog, _ ->
            dialog.dismiss()
        }

        alert.show()
    }
}
