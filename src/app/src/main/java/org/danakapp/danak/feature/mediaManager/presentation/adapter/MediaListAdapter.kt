package org.danakapp.danak.feature.mediaManager.presentation.adapter

import android.util.Log
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import org.danakapp.danak.R
import java.io.File


class MediaListAdapter(
    private val onMoveClicked: () -> Unit,
    private val onDeleteClicked: () -> Unit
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

        return ProfileShowMoreHolder(
            onMoveClicked,
            onDeleteClicked,
            LayoutInflater.from(parent.context).inflate(
                R.layout.item_media_list,
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is ProfileShowMoreHolder -> {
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


    class ProfileShowMoreHolder(
        private val onMoveClicked: () -> Unit,
        private val onDeleteClicked: () -> Unit,
        private val view: View
    ) : RecyclerView.ViewHolder(view) {

        fun bind(item: File) = with(view) {
            Log.e("TAG", "bind: ${item.name}" )
            val fileImage = itemView.findViewById<ImageView>(R.id.mediaManager_image)
            val moveIcon = itemView.findViewById<ImageView>(R.id.mediaManager_move)
            val deleteIcon = itemView.findViewById<ImageView>(R.id.mediaManager_delete)

            moveIcon.setOnClickListener {
                onMoveClicked.invoke()
            }

            deleteIcon.setOnClickListener {
                onDeleteClicked.invoke()
            }

        }
    }


}