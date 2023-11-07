package org.danakapp.danak.feature.mediaManager.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import dagger.hilt.android.AndroidEntryPoint
import org.danakapp.danak.R

@AndroidEntryPoint
class MediaManagerFragment : Fragment() {
    private val args: MediaManagerFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_media_manager, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

    }
}