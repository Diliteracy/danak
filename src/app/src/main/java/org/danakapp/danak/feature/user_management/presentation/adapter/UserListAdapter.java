package org.danakapp.danak.feature.user_management.presentation.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import org.danakapp.danak.R;
import org.danakapp.danak.feature.user_management.domain.model.UserWithActiveness;

/**
 * The UserListAdapter class is a custom ListAdapter used to display a list of users with their activeness status.
 */
public class UserListAdapter extends ListAdapter<UserWithActiveness, UserListAdapter.UserListViewHolder> {
    private OnItemClickListener onItemClickListener;
    private OnEditUserClickListener onEditUserClickListener;

    public UserListAdapter(@NonNull DiffCallback diffCallback) {
        super(diffCallback);
    }

    @NonNull
    @Override
    public UserListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user, parent, false);
        return new UserListViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserListViewHolder holder, int position) {
        UserWithActiveness item = getItem(position);
        holder.setName(String.format("%s %s", item.getUser().getFirstName(), item.getUser().getLastName()));
        holder.setStatus(item.isActive());

        holder.itemView.setOnClickListener((view) -> onItemClickListener.onClick(item.getUser().getId()));
        holder.setOnEditButtonClickListener((view) -> onEditUserClickListener.onClick(item.getUser().getId()));
    }

    public void setOnItemClickListener(OnItemClickListener onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
    }

    public void setOnEditUserClickListener(OnEditUserClickListener onEditUserClickListener) {
        this.onEditUserClickListener = onEditUserClickListener;
    }

    public static class UserListViewHolder extends RecyclerView.ViewHolder {
        private final AppCompatTextView nameView;
        private final AppCompatTextView statusView;
        private final MaterialButton editButtonView;

        public UserListViewHolder(@NonNull View itemView) {
            super(itemView);

            nameView = itemView.findViewById(R.id.name);
            statusView = itemView.findViewById(R.id.status);
            editButtonView = itemView.findViewById(R.id.edit_user);

            nameView.setSelected(true);
        }

        public void setName(String name) {
            nameView.setText(name);
        }

        public void setStatus(boolean status) {
            statusView.setVisibility(status ? View.VISIBLE : View.INVISIBLE);
        }

        public void setOnEditButtonClickListener(View.OnClickListener onClickListener) {
            editButtonView.setOnClickListener(onClickListener);
        }
    }

    public static class DiffCallback extends DiffUtil.ItemCallback<UserWithActiveness> {
        @Override
        public boolean areItemsTheSame(@NonNull UserWithActiveness oldItem,
                                       @NonNull UserWithActiveness newItem) {
            return oldItem.getUser().getId() == newItem.getUser().getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull UserWithActiveness oldItem,
                                          @NonNull UserWithActiveness newItem) {
            return oldItem.getUser().getFirstName().equals(
                    newItem.getUser().getFirstName()
            ) && oldItem.getUser().getLastName().equals(
                    newItem.getUser().getLastName()
            ) && oldItem.isActive() == newItem.isActive();
        }
    }

    public interface OnItemClickListener {
        void onClick(long userId);
    }

    public interface OnEditUserClickListener {
        void onClick(long userId);
    }
}
