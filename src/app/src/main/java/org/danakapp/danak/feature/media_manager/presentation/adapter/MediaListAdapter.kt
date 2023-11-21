package org.danakapp.danak.feature.media_manager.presentation.adapter

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.media.ThumbnailUtils
import android.os.Build
import android.os.CancellationSignal
import android.provider.MediaStore
import android.util.Log
import android.util.Size
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import org.danakapp.danak.R
import java.io.File


class MediaListAdapter(
    private val onMoveClicked: (File) -> Unit,
    private val onDeleteClicked: (File) -> Unit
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
        private val onMoveClicked: (File) -> Unit,
        private val onDeleteClicked: (File) -> Unit,
        private val view: View
    ) : RecyclerView.ViewHolder(view) {

        fun bind(item: File) = with(view) {
            Log.e("TAG", "bind: ${item.name}")
            val fileImage = itemView.findViewById<ImageView>(R.id.mediaManager_image)
            val moveIcon = itemView.findViewById<ImageView>(R.id.mediaManager_move)
            val deleteIcon = itemView.findViewById<ImageView>(R.id.mediaManager_delete)
            val filename = itemView.findViewById<TextView>(R.id.filename)
            filename.text = item.name
            fileImage.setImageBitmap(createVideoThumbNail(item, itemView.context))

            moveIcon.setOnClickListener {
                onMoveClicked.invoke(item)
            }

            deleteIcon.setOnClickListener {
                onDeleteClicked.invoke(item)
            }

        }
    }


}

fun createVideoThumbNail(file: File, context: Context): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ThumbnailUtils.createVideoThumbnail(file, Size(100, 100), CancellationSignal())
        } else {
            ThumbnailUtils.createVideoThumbnail(file.path, MediaStore.Video.Thumbnails.MICRO_KIND)
        }
    } catch (e: Exception) {

        drawableToBitmap(ContextCompat.getDrawable(context, R.drawable.ic_placeholder)!!)
    }


}

fun drawableToBitmap(drawable: Drawable): Bitmap? {
    var bitmap: Bitmap? = null
    if (drawable is BitmapDrawable) {
        val bitmapDrawable = drawable
        if (bitmapDrawable.bitmap != null) {
            return bitmapDrawable.bitmap
        }
    }
    bitmap = if (drawable.intrinsicWidth <= 0 || drawable.intrinsicHeight <= 0) {
        Bitmap.createBitmap(
            1,
            1,
            Bitmap.Config.ARGB_8888
        ) // Single color bitmap will be created of 1x1 pixel
    } else {
        Bitmap.createBitmap(
            drawable.intrinsicWidth,
            drawable.intrinsicHeight,
            Bitmap.Config.ARGB_8888
        )
    }
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap
}