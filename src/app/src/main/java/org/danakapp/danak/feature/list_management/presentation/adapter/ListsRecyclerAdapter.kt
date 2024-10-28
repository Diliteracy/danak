package org.danakapp.danak.feature.list_management.presentation.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.textview.MaterialTextView
import org.danakapp.danak.R
import org.danakapp.danak.feature.list_management.domain.model.ListWithUserProgress

/**
 * This class represents a RecyclerView adapter for displaying lists.
 *
 * It extends the [ListAdapter] class and uses the [ListWithUserProgress] model class for its items.
 *
 * @see ListAdapter
 * @see ListWithUserProgress
 */
class ListsRecyclerAdapter :
    ListAdapter<ListWithUserProgress, ListsRecyclerAdapter.ListViewHolder>(DIFF_CALLBACK) {
    private var onStartListClickListener: ((listId: Long) -> Unit)? = null
    fun setOnStartListClickListener(listener: (listId: Long) -> Unit) {
        onStartListClickListener = listener
    }

    private var onStartOverListClickListener: ((listId: Long) -> Unit)? = null
    fun setOnStartOverListClickListener(listener: (listId: Long) -> Unit) {
        onStartOverListClickListener = listener
    }

    private var onContinueListClickListener: ((listId: Long) -> Unit)? = null
    fun setOnContinueListClickListener(listener: (listId: Long) -> Unit) {
        onContinueListClickListener = listener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListViewHolder {
        return ListViewHolder.from(parent)
    }

    override fun onBindViewHolder(holder: ListViewHolder, position: Int) {
        holder.bind(
            getItem(position),
            onStartListClickListener,
            onStartOverListClickListener,
            onContinueListClickListener
        )
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ListWithUserProgress>() {
            override fun areItemsTheSame(
                oldItem: ListWithUserProgress,
                newItem: ListWithUserProgress
            ): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(
                oldItem: ListWithUserProgress,
                newItem: ListWithUserProgress
            ): Boolean {
                return oldItem == newItem
            }
        }
    }

    class ListViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(
            listWithUserProgress: ListWithUserProgress,
            onStartClick: ((Long) -> Unit)?,
            onStartOverClick: ((Long) -> Unit)?,
            onContinueClick: ((Long) -> Unit)?,
        ) {
            if (listWithUserProgress.isActive) {
                (itemView as MaterialCardView).strokeColor =
                    ContextCompat.getColor(itemView.context, R.color.green)
            }

            val title = itemView.findViewById<MaterialTextView>(R.id.list_title)
            val progressBar =
                itemView.findViewById<CircularProgressIndicator>(R.id.list_percentage_progressbar)
            val percentage = itemView.findViewById<MaterialTextView>(R.id.list_percentage_text)
            val completionText =
                itemView.findViewById<MaterialTextView>(R.id.list_completed_units_count)
            val startButton = itemView.findViewById<MaterialButton>(R.id.list_start_button)
            val startOverButton = itemView.findViewById<MaterialButton>(R.id.list_start_over_button)
            val continueButton = itemView.findViewById<MaterialButton>(R.id.list_continue_button)

            title.text = listWithUserProgress.persianName
            progressBar.progress = listWithUserProgress.listCompletionPercentage.toInt()
            percentage.text = itemView.context.getString(
                R.string.percentage,
                listWithUserProgress.listCompletionPercentage
            )
            completionText.text = itemView.context.getString(
                R.string.completion,
                listWithUserProgress.completedUnitsCount,
                listWithUserProgress.totalUnits
            )
            startButton.visibility =
                if (listWithUserProgress.completedUnitsCount == 0) View.VISIBLE else View.INVISIBLE
            startButton.setOnClickListener {
                onStartClick?.invoke(listWithUserProgress.id)
            }

            // TODO: decide to enable this feature or remove it completely
            //  when we could track list start overs from server
//            startOverButton.visibility =
//                if (listWithUserProgress.isListCompleted) View.VISIBLE else View.GONE
//            startOverButton.setOnClickListener {
//                onStartOverClick?.invoke(listWithUserProgress.id)
//            }
            startOverButton.visibility = View.GONE

            continueButton.visibility =
                if (!listWithUserProgress.isListCompleted && listWithUserProgress.completedUnitsCount != 0)
                    View.VISIBLE else View.GONE
            continueButton.setOnClickListener {
                onContinueClick?.invoke(listWithUserProgress.id)
            }
        }

        companion object {
            fun from(parent: ViewGroup): ListViewHolder {
                return ListViewHolder(
                    LayoutInflater.from(parent.context).inflate(
                        R.layout.item_list,
                        parent,
                        false
                    )
                )
            }
        }
    }
}