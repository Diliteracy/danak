package org.onebillion.onecourse.mainui.menu;

public interface IListMenu extends IMenu {
    /**
     * Create a button group
     * @param id
     * @param name
     */
    void createGroup(String id, String name);

    /**
     * Create a button in a group
     * @param groupId
     * @param buttonCommand
     */
    void createButton(String groupId, Command buttonCommand);

    /**
     * Refreshes the groups, buttons and groupNames positions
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
        void onClick(String groupId, Command buttonCommand);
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
