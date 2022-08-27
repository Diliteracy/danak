package org.onebillion.onecourse.menu;

public interface IDisallowHourMenu extends IMenu {

    /**
     * Make Presenter say proper instructions. This can have some animations too.
     */
    void sayItsGettingLate();

    SecretDialog getSecretDialog();
}
