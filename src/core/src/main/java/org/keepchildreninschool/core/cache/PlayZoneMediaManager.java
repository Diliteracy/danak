package org.keepchildreninschool.core.cache;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.keepchildreninschool.core.FileUtils;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

public class PlayZoneMediaManager {
    public static String MEDIA_FOLDER = "pzmedias";
    public static int MEDIA_VIDEO = 1, MEDIA_TEXT = 2, MEDIA_DOODLE = 3;

    private final String SHARED_PREFERENCES_NAME = "playzone_media";
    private final String MEDIAS = "medias";
    private final String MEDIAS_OF_USER = "medias_of_user_";
    private final SharedPreferences prefs;

    protected PlayZoneMediaManager(Context context) {
        this.prefs = context.getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public String getDoodleDataString(String thumbnail, String theme, String doodle) {
        HashMap<String, String> data = new HashMap<>();
        data.put("type", String.valueOf(MEDIA_DOODLE));
        data.put("thumbnail", thumbnail);
        data.put("theme", theme);
        data.put("doodle", doodle);

        return new Gson().toJson(data);
    }

    public String getTypeWriteDataString(String thumbnail, String theme, String font, String text) {
        HashMap<String, String> data = new HashMap<>();
        data.put("type", String.valueOf(MEDIA_TEXT));
        data.put("thumbnail", thumbnail);
        data.put("theme", theme);
        data.put("font", font);
        data.put("text", text);

        return new Gson().toJson(data);
    }

    public String getVideoDataString(String thumbnail, String video, String mirrored) {
        HashMap<String, String> data = new HashMap<>();
        data.put("type", String.valueOf(MEDIA_VIDEO));
        data.put("thumbnail", thumbnail);
        data.put("video", video);
        data.put("mirrored", mirrored);

        return new Gson().toJson(data);
    }

    public List<HashMap<String, String>> getUserPlayZoneMedias(Long userId) {
        if (prefs.getString(MEDIAS, null) != null) {
            deleteOldMedias();
        }

        return new Gson().fromJson(prefs.getString(MEDIAS_OF_USER + userId, "[]"),
                new TypeToken<List<HashMap<String, String>>>() {}.getType());
    }

    public void deletePlayZoneMedia(Long userId, HashMap<String, String> data) {
        List<HashMap<String, String>> allMedia =
                new Gson().fromJson(prefs.getString(MEDIAS_OF_USER + userId, "[]"),
                        new TypeToken<List<HashMap<String, String>>>() {}.getType());
        allMedia.remove(data);
        String json = new Gson().toJson(allMedia);
        prefs.edit().putString(MEDIAS_OF_USER + userId, json).apply();
    }

    public void savePlayZoneMedia(Long userId, HashMap<String, String> data) {
        List<HashMap<String, String>> allMedia =
                new Gson().fromJson(prefs.getString(MEDIAS_OF_USER + userId, "[]"),
                        new TypeToken<List<HashMap<String, String>>>() {}.getType());
        allMedia.add(0, data);

        String json = new Gson().toJson(allMedia);

        prefs.edit().putString(MEDIAS_OF_USER + userId, json).apply();
    }

    private void deleteOldMedias() {
        List<HashMap<String, String>> medias = new Gson().fromJson(
                prefs.getString(MEDIAS, "[]"),
                new TypeToken<List<HashMap<String, String>>>() {}.getType()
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
                File file = new File(FileUtils.getInstance().pathToMedia(thumbnailFileName));
                file.delete();
            }

            if (typeId == MEDIA_VIDEO || typeId == MEDIA_DOODLE) {
                File file = new File(FileUtils.getInstance().pathToMedia(mediaFileName));
                file.delete();
            }
        }
        prefs.edit().remove(MEDIAS).apply();
    }
}
