package org.onebillion.onecourse.mainui.menu;

import java.util.List;
import java.util.Map;

public interface IPlayZoneMenu extends IMenu {

    /**
     * Make Presenter say proper instructions. This can have some animations too.
     * @param presenterName Indicates that which Presenter should interact with user
     *                      within this method.
     */
    void intro(String presenterName);

    /**
     * Create some circle buttons.
     * @param iconPaths The icon paths (including file extension) of the icons which will be created
     *                  in this method. For default icon use {@code null}.
     */
    void createCircleButtons(List<String> iconPaths);

    /**
     * Register a callback to be invoked when an circle button is clicked.
     * @param action The callback that will run
     */
    void setOnCircleButtonClickEventListener(OnCircleButtonClickEvent action);

    /**
     * Place a thumbnail of a playzone media on the bottom bar with some animations.
     * @param thumbnailFileName The name of the thumbnail of the media.
     * @param borderColor The border color of the thumbnail.
     */
    void animateMediaThumbnailOn(String thumbnailFileName, int borderColor);

    /**
     * Place some thumbnails of some playzone medias on the bottom bar without any animations.
     * @param thumbnails List of the thumbnail.
     * @param borderColors Border colors of each thumbnail in thumbnail list.
     */
    void loadMediaThumbnails(List<String> thumbnails, List<Integer> borderColors);

    /**
     * Play a playzone media. This method can play all types of playzone medias.
     * @param typeId The type of the media.
     * @param parameters The media's parameters. This is different for each type of media.
     * @param thumbnailIndex Index of the thumbnail in the bottom bar.
     */
    void playMedia(int typeId, Map<String, String> parameters, int thumbnailIndex);

    /**
     * Register a callback to be invoked when a playzone media's thumbnail is clicked.
     * @param action The callback that will run
     */
    void setOnMediaThumbnailClickEventListener(OnMediaThumbnailClickEvent action);

    /**
     * Delete a media thumbnail.
     * @param thumbnailIndex Index of the thumbnail in the bottom bar.
     */
    void deleteMediaThumbnail(int thumbnailIndex);

    /**
     * Register a callback to be invoked when a playzone media's delete button is clicked.
     * @param action The callback that will run
     */
    void setOnMediaDeleteButtonClickEventListener(OnMediaDeleteButtonClickEvent action);

    interface OnCircleButtonClickEvent {
        void onCircleButtonClick(int index);
    }

    interface OnMediaThumbnailClickEvent {
        void onMediaThumbnailClick(int index);
    }

    interface OnMediaDeleteButtonClickEvent {
        void onMediaReadyToDelete(int index);
    }
}
