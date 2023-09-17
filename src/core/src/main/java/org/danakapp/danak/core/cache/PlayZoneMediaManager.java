package org.danakapp.danak.core.cache;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.danakapp.danak.core.asset.AssetUtils;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

/**
 * This class manages the media in the PlayZone.
 */
public class PlayZoneMediaManager {
    public static String MEDIA_FOLDER = "pzmedias";
    public static int MEDIA_VIDEO = 1, MEDIA_TEXT = 2, MEDIA_DOODLE = 3;

    private final String SHARED_PREFERENCES_NAME = "playzone_media";
    private final String MEDIAS = "medias";
    private final String MEDIAS_OF_USER = "medias_of_user_";
    private final SharedPreferences prefs;


    /**
     * The constructor for the PlayZoneMediaManager.
     *
     * @param context The context in which the PlayZoneMediaManager is being created.
     */
    protected PlayZoneMediaManager(Context context) {
        this.prefs = context.getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Converts the provided doodle data into a JSON string.
     *
     * @param thumbnail The thumbnail for the doodle.
     * @param theme     The theme of the doodle.
     * @param doodle    The doodle itself.
     * @return The JSON string representing the doodle data.
     */
    public String getDoodleDataString(String thumbnail, String theme, String doodle) {
        HashMap<String, String> data = new HashMap<>();
        data.put("type", String.valueOf(MEDIA_DOODLE));
        data.put("thumbnail", thumbnail);
        data.put("theme", theme);
        data.put("doodle", doodle);

        return new Gson().toJson(data);
    }

    /**
     * Converts the provided typewrite data into a JSON string.
     *
     * @param thumbnail The thumbnail for the typewrite.
     * @param theme     The theme of the typewrite.
     * @param font      The font used in the typewrite.
     * @param text      The text of the typewrite.
     * @return The JSON string representing the typewrite data.
     */
    public String getTypeWriteDataString(String thumbnail, String theme, String font, String text) {
        HashMap<String, String> data = new HashMap<>();
        data.put("type", String.valueOf(MEDIA_TEXT));
        data.put("thumbnail", thumbnail);
        data.put("theme", theme);
        data.put("font", font);
        data.put("text", text);

        return new Gson().toJson(data);
    }

    /**
     * Converts the provided video data into a JSON string.
     *
     * @param thumbnail The thumbnail for the video.
     * @param video     The video itself.
     * @param mirrored  Whether the video is mirrored or not.
     * @return The JSON string representing the video data.
     */
    public String getVideoDataString(String thumbnail, String video, String mirrored) {
        HashMap<String, String> data = new HashMap<>();
        data.put("type", String.valueOf(MEDIA_VIDEO));
        data.put("thumbnail", thumbnail);
        data.put("video", video);
        data.put("mirrored", mirrored);

        return new Gson().toJson(data);
    }

    /**
     * Retrieves the media for the specified user from the preferences.
     *
     * @param userId The ID of the user whose media is to be retrieved.
     * @return A list of hashmaps representing the user's media.
     */
    public List<HashMap<String, String>> getUserPlayZoneMedias(Long userId) {
        if (prefs.getString(MEDIAS, null) != null) {
            deleteOldMedias();
        }

        return new Gson().fromJson(prefs.getString(MEDIAS_OF_USER + userId, "[]"),
                new TypeToken<List<HashMap<String, String>>>() {
                }.getType());
    }

    /**
     * Deletes the specified media for the specified user from the preferences.
     *
     * @param userId The ID of the user whose media is to be deleted.
     * @param data   The media to be deleted.
     */

    public void deletePlayZoneMedia(Long userId, HashMap<String, String> data) {
        List<HashMap<String, String>> allMedia =
                new Gson().fromJson(prefs.getString(MEDIAS_OF_USER + userId, "[]"),
                        new TypeToken<List<HashMap<String, String>>>() {
                        }.getType());
        allMedia.remove(data);
        String json = new Gson().toJson(allMedia);
        prefs.edit().putString(MEDIAS_OF_USER + userId, json).apply();
    }

    /**
     * Saves the specified media for the specified user in the preferences.
     *
     * @param userId The ID of the user whose media is to be saved.
     * @param data   The media to be saved.
     */
    public void savePlayZoneMedia(Long userId, HashMap<String, String> data) {
        List<HashMap<String, String>> allMedia =
                new Gson().fromJson(prefs.getString(MEDIAS_OF_USER + userId, "[]"),
                        new TypeToken<List<HashMap<String, String>>>() {
                        }.getType());
        allMedia.add(0, data);

        String json = new Gson().toJson(allMedia);

        prefs.edit().putString(MEDIAS_OF_USER + userId, json).apply();
    }

    /**
     * Deletes old media from the preferences.
     */
    private void deleteOldMedias() {
        List<HashMap<String, String>> medias = new Gson().fromJson(
                prefs.getString(MEDIAS, "[]"),
                new TypeToken<List<HashMap<String, String>>>() {
                }.getType()
        );
        for (HashMap<String, String> mediaData : medias) {
            String thumbnailFileName = mediaData.get("thumbnail");
            int typeId = Integer.parseInt(Objects.requireNonNull(mediaData.get("type")));
            String mediaFileName;
            if (typeId == MEDIA_VIDEO) {
                mediaFileName = mediaData.get("video");
            } else if (typeId == MEDIA_DOODLE) {
                mediaFileName = mediaData.get("doodle");
            } else {
                mediaFileName = null;
            }
            if (thumbnailFileName != null) {
                File file = new File(AssetUtils.INSTANCE.getPathToMedia(thumbnailFileName));
                file.delete();
            }

            if (typeId == MEDIA_VIDEO || typeId == MEDIA_DOODLE) {
                File file = new File(AssetUtils.INSTANCE.getPathToMedia(mediaFileName));
                file.delete();
            }
        }
        prefs.edit().remove(MEDIAS).apply();
    }
}
