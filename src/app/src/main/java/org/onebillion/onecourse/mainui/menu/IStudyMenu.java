package org.onebillion.onecourse.mainui.menu;

import java.util.List;

public interface IStudyMenu extends IMenu {

    /**
     * Remove the previous StarBar and then create another StarBar with specific star count.
     * Note that this method does not show the newly created StarBar.
     * @param count The amount of stars that will added to the new StarBar.
     */
    void resetStarBar(int count);

    /**
     * Show the StarBar.
     */
    void showStarBar();

    /**
     * Hide the StarBar.
     */
    void hideStarBar();

    /**
     * Colorize the stars in the StarBar in an order.
     * @param colors A list of star colors. Stars will colorize in order of this list.
     */
    void setStarBarColors(List<Integer> colors);

    /**
     * An star from outside of the screen will place on an star in the StarBar with an animation.
     * @param color The color of the animating star.
     * @param index The index of the star in StarBar which the animating star will place on it.
     */
    void animateStarToPosition(int index, int color);

    /**
     * Make Presenter say proper instructions. This can have some animations too.
     * @param presenterName Indicates that which Presenter should interact with user
     *                      within this method.
     */
    void sayYouKnowWhatToDo(String presenterName);

    /**
     * Make Presenter say proper instructions. This can have some animations too.
     * @param presenterName Indicates that which Presenter should interact with user
     *                      within this method.
     * @param iconPath The icon path (including file extension) of the Big Button which will show
     *                 in this method. For default icon use {@code null}.
     */
    void sayNowTouchThisBigButton(String presenterName, String iconPath);

    /**
     * Make Presenter say proper instructions. This can have some animations too.
     * @param presenterName Indicates that which Presenter should interact with user
     *                      within this method.
     */
    void sayLetsSeeWhatsNext(String presenterName);

    /**
     * Make Presenter say proper instructions. This can have some animations too.
     * @param presenterName Indicates that which Presenter should interact with user
     *                      within this method.
     * @param iconPath The icon path (including file extension) of the Big Button which will show
     *                 in this method. For default icon use {@code null}.
     */
    void sayIntroduction(String presenterName, String iconPath);

    /**
     * Make Presenter say proper instructions. This can have some animations too.
     * @param presenterName Indicates that which Presenter should interact with user
     *                      within this method.
     * @param iconPath The icon path (including file extension) of the Big Button which will show
     *                 in this method. For default icon use {@code null}.
     */
    void sayGreetingAndDay(String presenterName, String iconPath);

    /**
     * Make Presenter say proper instructions. This can have some animations too.
     * @param presenterName Indicates that which Presenter should interact with user
     *                      within this method.
     */
    void sayTouchTheBigButton(String presenterName);

    /**
     * Replace the previous big unit icon with a new one with some animations.
     * @param iconPath The icon path (including file extension) of the Big Button which will show
     *                 in this method. For default icon use {@code null}.
     * @param shouldBeReadyForClick If {@code true} user can touch the icon right away.
     */
    void animateBigIcon(String iconPath, boolean shouldBeReadyForClick);

    /**
     * Animate out the big icon.
     */
    void animateBigIconOut();

    /**
     * Show the current big icon.
     */
    void showBigIcon();

    /**
     * Hide the current big icon.
     */
    void hideBigIcon();

    /**
     * Register a callback to be invoked when the "Big Icon" is clicked.
     * @param action The callback that will run
     */
    void setOnBigIconClickListener(OnBigIconClickEvent action);

    /**
     * Set a text in bottom right label.
     * @param text The text that will set to the label.
     */
    void setBottomRightLabel(String text);

    SecretDialog getSecretDialog();

    interface OnBigIconClickEvent {
        void onBigIconClick();
    }
}
