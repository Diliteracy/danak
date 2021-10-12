package org.onebillion.onecourse.mainui.menu;

public interface IDisallowHourMenu extends IMenu {

    /**
     * Make Presenter say proper instructions. This can have some animations too.
     * @param presenterName Indicates that which Presenter should interact with user
     *                      within this method.
     */
    void sayItsGettingLate(String presenterName);

    SecretDialog getSecretDialog();
}
