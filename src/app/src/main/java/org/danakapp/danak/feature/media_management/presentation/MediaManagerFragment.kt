package org.danakapp.danak.feature.media_management.presentation

import android.Manifest
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.AppCompatImageButton
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.danakapp.danak.R
import org.danakapp.danak.feature.media_management.domin.usecase.FileState
import org.danakapp.danak.feature.media_management.presentation.adapter.MediaListAdapter
import org.onebillion.onecourse.menu.PlayZoneMenu
import java.io.File

/**
MediaManagerFragment is a Fragment that displays a list of media files and allows the user to delete and copy them.
 **/
@AndroidEntryPoint
class MediaManagerFragment : Fragment() {
    private val args: MediaManagerFragmentArgs by navArgs()
    private val viewModel: MediaManagerViewModel by viewModels()
    private var adapter: MediaListAdapter? = null
    var tempFile: File? = null
    private val menu = PlayZoneMenu()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_media_manager, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val mediaManagerRecyclerView = view.findViewById<RecyclerView>(R.id.media_manager_rv)
        val emptyListTxt = view.findViewById<TextView>(R.id.empty_list_txt)
        val backButton = view.findViewById<AppCompatImageButton>(R.id.back_button)
        val videoView = view.findViewById<VideoView>(R.id.VideoView)

        backButton.setOnClickListener {
            if (videoView.visibility == View.VISIBLE) {
                videoView.stopPlayback()
                videoView.visibility = View.GONE

            } else
                findNavController().popBackStack()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.mediaList.collectLatest { list ->
                        if (list.isEmpty())
                            displayEmptyList(emptyListTxt)
                        else
                            setUpRecyclerView(list, mediaManagerRecyclerView, videoView)
                    }
                }
                launch {
                    viewModel.error.collectLatest { txt ->
                        Toast.makeText(requireContext(), txt, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.events.collectLatest { state ->

                        when (state) {
                            FileState.Copied -> {
                                Toast.makeText(
                                    requireContext(),
                                    R.string.dialog_success_copy_Title,
                                    Toast.LENGTH_SHORT
                                ).show()
                                tempFile = null
                            }

                            FileState.PermissionDenied -> {
                                askUserPermission()
                            }

                            else -> {
                                failureCopyDialog(tempFile)
                            }
                        }

                    }
                }
            }
        }


    }

    private fun displayEmptyList(emptyListTxt: TextView) {
        adapter?.submitList(emptyList())
        emptyListTxt.visibility = View.VISIBLE
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionRequestsResult ->
        if (permissionRequestsResult.values.all { it }) {

            tempFile?.let { viewModel.copyFileToDownloadDirectory(it) }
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

    private fun setUpRecyclerView(
        list: List<File>,
        mediaManagerRecyclerView: RecyclerView,
        videoView: VideoView
    ) {

        adapter = MediaListAdapter(
            onDeleteClicked = {
                viewModel.deleteFile(it)
            },
            onMoveClicked = {
                tempFile = it
                viewModel.copyFileToDownloadDirectory(it)
            },
            onMediaClicked = {
                setupPlayer(it, videoView)
            })
        mediaManagerRecyclerView.adapter = adapter
        mediaManagerRecyclerView.layoutManager = GridLayoutManager(requireContext(), 3)
        adapter?.submitList(list)

    }

    private fun setupPlayer(file: File, videoView: VideoView) {
        videoView.visibility = View.VISIBLE
        videoView.setVideoURI(Uri.fromFile(file))
        videoView.start()
    }

    private fun failureCopyDialog(tempFile: File?) {
        val alert = AlertDialog.Builder(requireContext())
        alert.setTitle(R.string.dialog_failed_copy_Title)
        alert.setMessage(R.string.dialog_copy_try_again)

        alert.setPositiveButton(R.string.yes) { dialog, _ ->

            tempFile?.let { viewModel.copyFileToDownloadDirectory(it) }
            dialog.dismiss()
        }
        alert.setNegativeButton(R.string.dialog_time_negative) { dialog, _ ->
            dialog.dismiss()
        }

        alert.show()
    }


}