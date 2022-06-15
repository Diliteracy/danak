package org.onebillion.onecourse.mainui.menu;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import org.onebillion.onecourse.R;
import org.keepchildreninschool.core.database.entity.UserWithActivenessEntity;

public class UserListAdapter extends ListAdapter<UserWithActivenessEntity, UserListAdapter.UserListViewHolder> {
    private IUserMenu.OnItemClickListener onItemClickListener;

    protected UserListAdapter(@NonNull DiffCallback diffCallback) {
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
        UserWithActivenessEntity item = getItem(position);
        holder.setName(item.getUserEntity().toString());
        holder.setStatus(item.isActive());

        holder.itemView.setOnClickListener((view) -> onItemClickListener.onClick(position));
    }

    public void setOnItemClickListener(IUserMenu.OnItemClickListener onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
    }

    static class UserListViewHolder extends RecyclerView.ViewHolder {
        private final AppCompatTextView nameView;
        private final AppCompatTextView statusView;

        public UserListViewHolder(@NonNull View itemView) {
            super(itemView);

            nameView = itemView.findViewById(R.id.name);
            statusView = itemView.findViewById(R.id.status);
        }

        public void setName(String name) {
            nameView.setText(name);
        }

        public void setStatus(boolean status) {
            statusView.setVisibility(status ? View.VISIBLE : View.INVISIBLE);
        }
    }

    static class DiffCallback extends DiffUtil.ItemCallback<UserWithActivenessEntity> {
        @Override
        public boolean areItemsTheSame(@NonNull UserWithActivenessEntity oldItem,
                                       @NonNull UserWithActivenessEntity newItem) {
            return oldItem.getUserEntity().getId() == newItem.getUserEntity().getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull UserWithActivenessEntity oldItem,
                                          @NonNull UserWithActivenessEntity newItem) {
            return oldItem.getUserEntity().getFirstName().equals(
                    newItem.getUserEntity().getFirstName()
            ) && oldItem.getUserEntity().getLastName().equals(
                    newItem.getUserEntity().getLastName()
            ) && oldItem.isActive() == newItem.isActive();
        }
    }
}
