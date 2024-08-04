package org.danakapp.danak.feature.settings.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageButton
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.button.MaterialButton
import dagger.hilt.android.AndroidEntryPoint
import org.danakapp.danak.R
import org.danakapp.danak.util.findNavControllerById
import org.danakapp.danak.util.navigateSafely

@AndroidEntryPoint
class AdvancedSettingsFragment : Fragment() {
    private val args: AdvancedSettingsFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_advanced_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val backButton = view.findViewById<AppCompatImageButton>(R.id.back_button)
        val manageUserButton = view.findViewById<MaterialButton>(R.id.btn_user_management_settings)
        val manageListButton = view.findViewById<MaterialButton>(R.id.btn_list_management_settings)
        val exploreUnitsButton = view.findViewById<MaterialButton>(R.id.btn_explorer)
        val mediaManagerButton = view.findViewById<MaterialButton>(R.id.btn_media_manager)

        backButton.setOnClickListener {
            findNavController().popBackStack()
        }
        manageUserButton.setOnClickListener {
            findNavControllerById(R.id.nav_host_fragment).navigateSafely(
                SettingsFragmentDirections.actionGlobalUserManagementFragment(args.sessionData)
            )
        }
        manageListButton.setOnClickListener {
            findNavControllerById(R.id.nav_host_fragment).navigateSafely(
                SettingsFragmentDirections.actionGlobalListManagementFragment(args.sessionData)
            )
        }
        exploreUnitsButton.setOnClickListener {
            findNavControllerById(R.id.nav_host_fragment).navigateSafely(
                SettingsFragmentDirections.actionGlobalExploreFragment(args.sessionData)
            )
        }
        mediaManagerButton.setOnClickListener {
            findNavControllerById(R.id.nav_host_fragment).navigateSafely(
                SettingsFragmentDirections.actionGlobalMediaManager(args.sessionData)
            )
        }
    }
}