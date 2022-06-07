package org.onebillion.onecourse.mainui.menu;

import org.onebillion.onecourse.IMenu;

import java.util.List;

public interface ILibraryMenu extends IMenu {
    /**
     * Create book icons in a specific level.
     * @param iconPaths Icon paths that will appear in the level.
     * @param level The level that icons will appear in it.
     */
    void createBookIcons(List<String> iconPaths, int level);

    /**
     * Register a callback to be invoked when a book icon is clicked.
     * @param action The callback that will run
     */
    void setOnBookIconClickEventListener(OnBookIconClickEvent action);

    interface OnBookIconClickEvent {
        void onBookIconClick(int level, int iconIndex);
    }
}
