package org.danakapp.danak.feature.mediaManager.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
import org.danakapp.danak.feature.mediaManager.presentation.adapter.MediaListAdapter
import java.io.File

@AndroidEntryPoint
class MediaManagerFragment : Fragment() {
    private val args: MediaManagerFragmentArgs by navArgs()
    private val viewModel: MediaManagerViewModel by viewModels()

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


    }

    private fun setUpRecyclerView(list: List<File>, mediaManagerRecyclerView: RecyclerView) {

        val adapter = MediaListAdapter(onDeleteClicked = {
            viewModel.deleteFile(it)
        }, onMoveClicked = {
viewModel.moveFileToDownloadDirectory(it)
        })
        mediaManagerRecyclerView.adapter = adapter
        mediaManagerRecyclerView.layoutManager = GridLayoutManager(requireContext(), 3)
        adapter.submitList(list)

    }
}