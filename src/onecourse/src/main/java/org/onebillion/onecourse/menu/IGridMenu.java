package org.onebillion.onecourse.menu;

import java.util.List;

public interface IGridMenu extends IMenu {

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
     * Show the PlayZone Box.
     */
    void showPlayZoneBox();

    /**
     * Hide the PlayZoneBox.
     */
    void hidePlayZoneBox();

    /**
     * Enable the PlayZone Box.
     */
    void enablePlayZoneBox();

    /**
     * Disable the PlayZone Box.
     */
    void disablePlayZoneBox();

    /**
     * Shake the PlayZone Box.
     */
    void shakePlayZoneBox();

    /**
     * Register a callback to be invoked when the "PlayZone Box" is clicked.
     * @param action The callback that will run
     */
    void setPlayZoneBoxClickListener(OnPlayZoneBoxClickEvent action);

    /**
     * Remove the previous RectBar and then create another RectBar with specific rect count.
     * Note that this method does not show the newly created RectBar.
     * @param count The amount of rects that will added to the new RectBar.
     */
    void resetRectBar(int count);

    /**
     * Show the RectBar.
     */
    void showRectBar();

    /**
     * Hide the RectBar.
     */
    void hideRectBar();

    /**
     * Colorize the rects in the RectBar in an order.
     * @param colors A list of rect colors. Rects will colorize in order of this list.
     */
    void setRectBarColors(List<Integer> colors);

    /**
     * Make Presenter say proper instructions. This can have some animations too.
     * This method needs some external elements which must have been created before.
     * @param newLevelReached Pass true if user reached to a new level.
     * @param isPlayZoneActive Pass true if play zone box should be active.
     * @param totalRectCount The total count of rects ie levels.
     * @param rectBarColors A list of rect colors. Rects will colorize in order of this list.
     */
    void sayWorkDayCompleted(boolean newLevelReached,
                             boolean isPlayZoneActive,
                             int totalRectCount,
                             List<Integer> rectBarColors);

    /**
     * Make Presenter say proper instructions. This can have some animations too.
     */
    void sayReturnedFromPlayZoneMenu();

    /**
     * Make elements in menu (such as buttons) clickable.
     */
    void makeMenuClickable();

    /**
     * Remove the previous Grid and then create another Grid with specific icons.
     * Note that this method does not show the newly created Grid.
     * @param iconPaths The icon paths (including file extension) of the icons which will be used
     *                  in this method. For default icon use {@code null}.
     */
    void resetGrid(List<String> iconPaths);

    /**
     * Show the Grid.
     */
    void showGrid();

    /**
     * Hide the Grid.
     */
    void hideGrid();

    /**
     * Shake an icon for specific amount of time.
     * @param index The index of the icon.
     * @param duration The amount of time which the icon should shake in milliseconds.
     */
    void shakeSmallIcon(int index, long duration);

    /**
     * Adds border to an icon.
     * @param index The index of the icon.
     * @param color The color of the border.
     * @param size The size of the  border.
     */
    void addBorderToSmallIcon(int index, int color, int size);

    /**
     * Removes all borders of small icons.
     */
    void removeSmallIconsBorders();

    /**
     * Place an star from outside of the screen on the star of an icon with an animation.
     * @param smallIconIndex Index of the icon which the animating star will place on.
     * @param color The color of the animation star.
     */
    void animateStarToSmallIcon(int smallIconIndex, int color);

    /**
     * Colorize stars of given icons.
     * @param iconIndexes List of completed units' index.
     * @param starColors List of colors that will use to colorize the stars.
     */
    void setIconsStarColor(List<Integer> iconIndexes, List<Integer> starColors);

    /**
     * Register a callback to be invoked when an icon is clicked.
     * @param action The callback that will run
     */
    void setOnSmallIconClickListener(OnSmallIconClickEvent action);

    /**
     * Show a green button next to PlayZoneBox.
     */
    void showNextGridButton();

    /**
     * Hide a green button which is next to the PlayZoneBox.
     */
    void hideNextGridButton();

    /**
     * Enable a green button which is next to the PlayZoneBox.
     */
    void enableNextGridButton();

    /**
     * Disable a green button which is next to the PlayZoneBox.
     */
    void disableNextGridButton();

    /**
     * Register a callback to be invoked when the "Next Grid Button" is clicked.
     * @param action The callback that will run
     */
    void setOnNextGridButtonClickListener(OnNextGridButtonClickEvent action);

    /**
     * Show a green button next to PlayZone Box.
     */
    void showPreviousGridButton();

    /**
     * Hide a green button which is next to the PlayZoneBox.
     */
    void hidePreviousGridButton();

    /**
     * Enable a green button which is next to the PlayZoneBox.
     */
    void enablePreviousGridButton();

    /**
     * Disable a green button which is next to the PlayZoneBox.
     */
    void disablePreviousGridButton();

    /**
     * Register a callback to be invoked when the "Previous Grid Button" is clicked.
     * @param action The callback that will run
     */
    void setOnPreviousGridButtonClickListener(OnPreviousGridButtonClickEvent action);

    /**
     * Set a text in bottom right label.
     * @param text The text that will set to the label.
     */
    void setBottomRightLabel(String text);

    interface OnPreviousGridButtonClickEvent {
        void onPreviousGridButtonClick();
    }

    interface OnNextGridButtonClickEvent {
        void onNextGridButtonClick();
    }

    interface OnSmallIconClickEvent {
        void onSmallIconClick(int index);
    }

    interface OnPlayZoneBoxClickEvent {
        void onPlayZoneBoxClick();
    }
}
