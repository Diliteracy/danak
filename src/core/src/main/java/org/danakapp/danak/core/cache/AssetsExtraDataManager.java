package org.danakapp.danak.core.cache;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import kotlin.Pair;

public class AssetsExtraDataManager {
    private final String GENERAL_INFO = "assets_general_info";
    private final String AVAILABLE_ASSETS_ON_DEVICE = "available_assets_on_device";
    private final String NEEDED_ASSETS = "needed_assets";
    private final String UNNEEDED_ASSETS = "unneeded_assets";
    private final String LAST_INSTALLED_VERSION_CODE = "last_installed_version_code";
    private final String ASSET_DOWNLOADER_TOKEN = "asset_downloader_token";
    private final String TOTAL_ASSETS_SIZE = "total_assets_size";
    private final String INSTALLED_ASSETS_SIZE = "installed_assets_size";
    private final SharedPreferences generalInfoPrefs;
    private final SharedPreferences availableAssetsOnDevicePrefs;
    private final SharedPreferences neededAssetsPrefs;
    private final SharedPreferences unneededAssetsPrefs;

    protected AssetsExtraDataManager(Context context) {
        this.generalInfoPrefs = context.getSharedPreferences(GENERAL_INFO, Context.MODE_PRIVATE);
        this.availableAssetsOnDevicePrefs = context.getSharedPreferences(AVAILABLE_ASSETS_ON_DEVICE, Context.MODE_PRIVATE);
        this.neededAssetsPrefs = context.getSharedPreferences(NEEDED_ASSETS, Context.MODE_PRIVATE);
        this.unneededAssetsPrefs = context.getSharedPreferences(UNNEEDED_ASSETS, Context.MODE_PRIVATE);
    }

    public void addAssetToAvailableAssetsOnDevice(Pair<String, String> assetToBeAdded) {
        availableAssetsOnDevicePrefs.edit().putString(
                assetToBeAdded.getFirst(),
                assetToBeAdded.getSecond()
        ).apply();
    }

    public void addAssetsToAvailableAssetsOnDevice(List<Pair<String, String>> assetsToBeAdded) {
        SharedPreferences.Editor editor = availableAssetsOnDevicePrefs.edit();

        for (Pair<String, String> asset : assetsToBeAdded) {
            editor.putString(asset.getFirst(), asset.getSecond());
        }

        editor.apply();
    }

    public void removeAssetFromAvailableAssetsOnDevice(Pair<String, String> assetToBeRemoved) {
        availableAssetsOnDevicePrefs.edit().remove(
                assetToBeRemoved.getFirst()
        ).apply();
    }

    public void removeAllAssetsFromAvailableAssetsOnDevice() {
        availableAssetsOnDevicePrefs.edit().clear().apply();
    }

    public List<Pair<String, String>> getAvailableAssetsOnDevice() {
        Map<String, String> prefsData = (Map<String, String>) availableAssetsOnDevicePrefs.getAll();
        List<Pair<String, String>> result = new ArrayList<>();
        for (Map.Entry<String, String> data : prefsData.entrySet()) {
            result.add(new Pair<>(data.getKey(), data.getValue()));
        }
        return result;
    }

    public void addAssetToNeededAssets(Pair<String, String> assetToBeAdded) {
        neededAssetsPrefs.edit().putString(
                assetToBeAdded.getFirst(),
                assetToBeAdded.getSecond()
        ).apply();
    }

    public void addAssetsToNeededAssets(List<Pair<String, String>> assetsToBeAdded) {
        SharedPreferences.Editor editor = neededAssetsPrefs.edit();

        for (Pair<String, String> asset : assetsToBeAdded) {
            editor.putString(asset.getFirst(), asset.getSecond());
        }

        editor.apply();
    }

    public void removeAssetFromNeededAssets(Pair<String, String> assetToBeRemoved) {
        neededAssetsPrefs.edit().remove(
                assetToBeRemoved.getFirst()
        ).apply();
    }

    public void removeAllAssetsFromNeededAssets() {
        neededAssetsPrefs.edit().clear().apply();
    }

    public List<Pair<String, String>> getNeededAssets() {
        Map<String, String> prefsData = (Map<String, String>) neededAssetsPrefs.getAll();
        List<Pair<String, String>> result = new ArrayList<>();
        for (Map.Entry<String, String> data : prefsData.entrySet()) {
            result.add(new Pair<>(data.getKey(), data.getValue()));
        }
        return result;
    }

    public void addAssetToUnneededAssets(Pair<String, String> assetToBeAdded) {
        unneededAssetsPrefs.edit().putString(
                assetToBeAdded.getFirst(),
                assetToBeAdded.getSecond()
        ).apply();
    }

    public void addAssetsToUnneededAssets(List<Pair<String, String>> assetsToBeAdded) {
        SharedPreferences.Editor editor = unneededAssetsPrefs.edit();

        for (Pair<String, String> asset : assetsToBeAdded) {
            editor.putString(asset.getFirst(), asset.getSecond());
        }

        editor.apply();
    }

    public void removeAssetFromUnneededAssets(Pair<String, String> assetToBeRemoved) {
        unneededAssetsPrefs.edit().remove(
                assetToBeRemoved.getFirst()
        ).apply();
    }

    public List<Pair<String, String>> getUnneededAssets() {
        Map<String, String> prefsData = (Map<String, String>) unneededAssetsPrefs.getAll();
        List<Pair<String, String>> result = new ArrayList<>();
        for (Map.Entry<String, String> data : prefsData.entrySet()) {
            result.add(new Pair<>(data.getKey(), data.getValue()));
        }
        return result;
    }

    public void setLastInstalledVersionCode(int versionCode) {
        generalInfoPrefs.edit().putInt(LAST_INSTALLED_VERSION_CODE, versionCode).apply();
    }

    public int getLastInstalledVersionCode() {
        return generalInfoPrefs.getInt(LAST_INSTALLED_VERSION_CODE, -1);
    }

    public void setAssetDownloaderToken(String token) {
        generalInfoPrefs.edit().putString(ASSET_DOWNLOADER_TOKEN, token).apply();
    }

    public @Nullable String getAssetDownloaderToken() {
        return generalInfoPrefs.getString(ASSET_DOWNLOADER_TOKEN, null);
    }

    public void setTotalAssetsSize(long size) {
        generalInfoPrefs.edit().putLong(TOTAL_ASSETS_SIZE, size).apply();
    }

    public long getTotalAssetsSize() {
        return generalInfoPrefs.getLong(TOTAL_ASSETS_SIZE, 0);
    }

    public void setInstalledAssetsSize(long size) {
        generalInfoPrefs.edit().putLong(INSTALLED_ASSETS_SIZE, size).apply();
    }

    public long getInstalledAssetsSize() {
        return generalInfoPrefs.getLong(INSTALLED_ASSETS_SIZE, 0);
    }
}
