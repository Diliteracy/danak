package org.onebillion.onecourse.mainui.menu;

import org.onebillion.onecourse.IMenu;
import org.onebillion.onecourse.core.database.entity.UserWithActivenessEntity;

import java.util.List;

public interface IUserMenu extends IMenu {
    /**
     * Set users which will shown in recycler view.
     * @param users The users which will shown in recycler view.
     */
    void setUsers(List<UserWithActivenessEntity> users);

    /**
     * Set the visibility state of this view.
     * @param visible true means {@link android.view.View#VISIBLE}
     *                and false means {@link android.view.View#INVISIBLE}
     */
    void setBackButtonVisibility(boolean visible);

    /**
     * Register a callback to be invoked when an item from list is clicked.
     * @param action The callback that will run
     */
    void setOnUserSelectListener(OnUserSelectListener action);

    /**
     * Register a callback to be invoked when save button clicked.
     * @param action The callback that will run
     */
    void setOnSaveButtonClickListener(OnSaveButtonClickListener action);

    interface OnUserSelectListener {
        void onSelect(long userId);
    }

    interface OnItemClickListener {
        void onClick(int index);
    }

    interface OnSaveButtonClickListener {
        void onClick(long userId, String firstName, String lastName);
    }
}
