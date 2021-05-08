package org.onebillion.onecourse.core.cache;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.onebillion.onecourse.unit.oc_playzone.PlayZoneMediaUtils;

import java.util.HashMap;
import java.util.List;

public class PlayZoneMediaManager {
    private final String SHARED_PREFERENCES_NAME = "playzone_media";
    private final String MEDIAS = "medias";
    private final SharedPreferences prefs;

    protected PlayZoneMediaManager(Activity activity) {
        this.prefs = activity.getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public void saveDoodle(String thumbnail, String theme, String doodle) {
        HashMap<String, String> data = new HashMap<>();
        data.put("type", String.valueOf(PlayZoneMediaUtils.MEDIA_DOODLE));
        data.put("thumbnail", thumbnail);
        data.put("theme", theme);
        data.put("doodle", doodle);

        savePlayZoneMedia(data);
    }

    public void saveTypeWrite(String thumbnail, String theme, String font, String text) {
        HashMap<String, String> data = new HashMap<>();
        data.put("type", String.valueOf(PlayZoneMediaUtils.MEDIA_TEXT));
        data.put("thumbnail", thumbnail);
        data.put("theme", theme);
        data.put("font", font);
        data.put("text", text);

        savePlayZoneMedia(data);
    }

    public void saveVideo(String thumbnail, String video, String mirrored) {
        HashMap<String, String> data = new HashMap<>();
        data.put("type", String.valueOf(PlayZoneMediaUtils.MEDIA_VIDEO));
        data.put("thumbnail", thumbnail);
        data.put("video", video);
        data.put("mirrored", mirrored);

        savePlayZoneMedia(data);
    }

    public List<HashMap<String, String>> getAllPlayZoneMedias() {
        return new Gson().fromJson(prefs.getString(MEDIAS, "[]"),
                new TypeToken<List<HashMap<String, String>>>() {}.getType());
    }

    public void deletePlayZoneMedia(HashMap<String, String> data) {
        List<HashMap<String, String>> allMedia =
                new Gson().fromJson(prefs.getString(MEDIAS, "[]"),
                        new TypeToken<List<HashMap<String, String>>>() {}.getType());
        allMedia.remove(data);
        String json = new Gson().toJson(allMedia);
        prefs.edit().putString(MEDIAS, json).apply();
    }

    private void savePlayZoneMedia(HashMap<String, String> data) {
        List<HashMap<String, String>> allMedia =
                new Gson().fromJson(prefs.getString(MEDIAS, "[]"),
                        new TypeToken<List<HashMap<String, String>>>() {}.getType());
        allMedia.add(0, data);

        String json = new Gson().toJson(allMedia);

        prefs.edit().putString(MEDIAS, json).apply();
    }
}
