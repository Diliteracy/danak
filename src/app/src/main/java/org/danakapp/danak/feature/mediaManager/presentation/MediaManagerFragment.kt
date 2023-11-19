package org.danakapp.danak.feature.mediaManager.presentation

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.danakapp.danak.R
import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.feature.mediaManager.presentation.adapter.MediaListAdapter
import java.io.File

@AndroidEntryPoint
class MediaManagerFragment : Fragment() {
    private val args: MediaManagerFragmentArgs by navArgs()
    private val viewModel: MediaManagerViewModel by viewModels()
    var tempFile: File? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_media_manager, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val mediaManagerRecyclerView = view.findViewById<RecyclerView>(R.id.media_manager_rv)
        lifecycleScope.launch {
            viewModel.mediaList.collectLatest { list ->
                setUpRecyclerView(list, mediaManagerRecyclerView)
            }
        }
        lifecycleScope.launch {
            viewModel.events.collectLatest { state ->

                when (state) {
                    AssetUtils.CopyFileState.Copied -> {
                        Log.e("TAG", "onViewCreated: FILE COPIED")
                        tempFile = null
                    }

                    AssetUtils.CopyFileState.PermissionDenied -> askUserPermission()
                    AssetUtils.CopyFileState.Error -> {
                        Log.e("TAG", "onViewCreated: FILE ERORRRR")
                    }
                }

            }
        }


    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionRequestsResult ->
        if (permissionRequestsResult.values.all { it }) {

            tempFile?.let { viewModel.moveFileToDownloadDirectory(it) }
        } else Toast.makeText(
            requireContext(),
            getString(R.string.permissions_needed),
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun askUserPermission() {
        val permission = arrayOf(
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
        requestPermissionLauncher.launch(permission)
    }

    private fun setUpRecyclerView(list: List<File>, mediaManagerRecyclerView: RecyclerView) {

        val adapter = MediaListAdapter(onDeleteClicked = {
            viewModel.deleteFile(it)
        }, onMoveClicked = {
            tempFile = it
            viewModel.moveFileToDownloadDirectory(it)

        })
        mediaManagerRecyclerView.adapter = adapter
        mediaManagerRecyclerView.layoutManager = GridLayoutManager(requireContext(), 3)
        adapter.submitList(list)

    }
}