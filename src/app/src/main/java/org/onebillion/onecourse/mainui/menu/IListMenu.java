package org.onebillion.onecourse.mainui.menu;

import org.onebillion.onecourse.IMenu;

public interface IListMenu extends IMenu {
    /**
     * Create a button group.
     * @param id The id that will assign to this group.
     * @param name The name of the group.
     */
    void createGroup(long id, String name);

    /**
     * Create a button in a group.
     * @param groupId The id of the group.
     * @param buttonCommand The command of the newly created button.
     */
    void createButton(long groupId, Command buttonCommand);

    /**
     * Refresh the groups, buttons and groupNames positions.
     */
    void refreshGroups();

    /**
     * Register a callback to be invoked when a button is clicked.
     * @param action The callback that will run
     */
    void setOnButtonClickListener(OnButtonClickEvent action);

    /**
     * Interface definition for a callback to be invoked when a button is clicked.
     */
    interface OnButtonClickEvent {
        void onClick(long groupId, Command buttonCommand);
    }

    enum Command {
        START("آغاز"),
        CONTINUE("ادامه"),
        START_OVER("آغاز دوباره");

        private String value;

        Command(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }
}
