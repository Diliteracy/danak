package org.danakapp.danak.feature.media_management.presentation.adapter

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import org.danakapp.danak.R
import org.danakapp.danak.core.asset.AssetUtils
import java.io.File

/**
MediaListAdapter is a class that displays a list of media files in a RecyclerView.

@param context the context to use for creating the RecyclerView
@param mediaList the list of media files to display
@param listener the listener to use for handling item clicks
@constructor creates a new MediaListAdapter instance with the specified context, media list, and listener
@throws IllegalArgumentException if the context or mediaList parameter is null
 **/
class MediaListAdapter(
    private val onMoveClicked: (File) -> Unit,
    private val onDeleteClicked: (File) -> Unit,
    private val onShareClicked: (File) -> Unit,
    private val onMediaClicked: (File) -> Unit
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    val DIFF_CALLBACK = object : DiffUtil.ItemCallback<File>() {

        override fun areItemsTheSame(oldItem: File, newItem: File): Boolean {
            return oldItem == newItem
        }

        override fun areContentsTheSame(oldItem: File, newItem: File): Boolean {
            return oldItem.name == newItem.name
        }

    }
    private val differ = AsyncListDiffer(this, DIFF_CALLBACK)


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        return MediaAdapterHolder(
            onMediaClicked,
            onMoveClicked,
            onDeleteClicked,
            onShareClicked,
            LayoutInflater.from(parent.context).inflate(
                R.layout.item_media_list,
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is MediaAdapterHolder -> {
                holder.bind(differ.currentList[position])
            }
        }
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }


    fun submitList(list: List<File>) {
        differ.submitList(list)
    }


    class MediaAdapterHolder(
        private val onMediaClicked: (File) -> Unit,
        private val onMoveClicked: (File) -> Unit,
        private val onDeleteClicked: (File) -> Unit,
        private val onShareClicked: (File) -> Unit,
        private val view: View
    ) : RecyclerView.ViewHolder(view) {

        fun bind(item: File) = with(view) {
            val fileImage = itemView.findViewById<ImageView>(R.id.mediaManager_image)
            val moveIcon = itemView.findViewById<ImageView>(R.id.mediaManager_move)
            val shareIcon = itemView.findViewById<ImageView>(R.id.mediaManager_share)
            val deleteIcon = itemView.findViewById<ImageView>(R.id.mediaManager_delete)
            val filename = itemView.findViewById<TextView>(R.id.filename)
            filename.text = item.name
            val thumb = AssetUtils.getThumbOfFile(item)
            fileImage.setImageBitmap(BitmapFactory.decodeFile(thumb?.path ?: ""))

            fileImage.setOnClickListener {
                onMediaClicked.invoke(item)
            }


            moveIcon.setOnClickListener {
                onMoveClicked.invoke(item)
            }

            deleteIcon.setOnClickListener {
                onDeleteClicked.invoke(item)
            }
            shareIcon.setOnClickListener {
                onShareClicked.invoke(item)
            }

        }
    }


}
