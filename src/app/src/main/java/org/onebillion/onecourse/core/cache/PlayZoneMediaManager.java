package org.onebillion.onecourse.core.cache;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;

import org.onebillion.onecourse.unit.oc_playzone.PlayZoneMediaUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PlayZoneMediaManager {
    private final String SHARED_PREFERENCES_NAME = "playzone_media";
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
        HashMap<String, String> prefsData = (HashMap<String, String>) prefs.getAll();
        List<HashMap<String, String>> allMedia = new ArrayList<>();

        for (Map.Entry<String, String> entry : prefsData.entrySet()) {
            allMedia.add(new Gson().fromJson(entry.getValue(), HashMap.class));
        }

        return allMedia;
    }

    private void savePlayZoneMedia(HashMap<String, String> data) {
        String json = new Gson().toJson(data);

        prefs.edit().putString(UUID.randomUUID().toString(), json).apply();
    }
}
