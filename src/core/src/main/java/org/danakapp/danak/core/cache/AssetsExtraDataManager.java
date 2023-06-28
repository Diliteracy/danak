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

    public void addAssetToAvailableAssetsOnDevice(AssetFile assetToBeAdded) {
        availableAssetsOnDevicePrefs.edit().putString(
                assetToBeAdded.getPath(),
                assetToBeAdded.getChecksum()
        ).apply();
    }

    public void addAssetsToAvailableAssetsOnDevice(List<AssetFile> assetsToBeAdded) {
        SharedPreferences.Editor editor = availableAssetsOnDevicePrefs.edit();

        for (AssetFile asset : assetsToBeAdded) {
            editor.putString(asset.getPath(), asset.getChecksum());
        }

        editor.apply();
    }

    public void removeAssetFromAvailableAssetsOnDevice(AssetFile assetToBeRemoved) {
        availableAssetsOnDevicePrefs.edit().remove(
                assetToBeRemoved.getPath()
        ).apply();
    }

    public void removeAllAssetsFromAvailableAssetsOnDevice() {
        availableAssetsOnDevicePrefs.edit().clear().apply();
    }

    public List<AssetFile> getAvailableAssetsOnDevice() {
        Map<String, String> prefsData = (Map<String, String>) availableAssetsOnDevicePrefs.getAll();
        List<AssetFile> result = new ArrayList<>();
        for (Map.Entry<String, String> data : prefsData.entrySet()) {
            result.add(new AssetFile(data.getKey(), data.getValue()));
        }
        return result;
    }

    public void addAssetToNeededAssets(AssetFile assetToBeAdded) {
        neededAssetsPrefs.edit().putString(
                assetToBeAdded.getPath(),
                assetToBeAdded.getChecksum()
        ).apply();
    }

    public void addAssetsToNeededAssets(List<AssetFile> assetsToBeAdded) {
        SharedPreferences.Editor editor = neededAssetsPrefs.edit();

        for (AssetFile asset : assetsToBeAdded) {
            editor.putString(asset.getPath(), asset.getChecksum());
        }

        editor.apply();
    }

    public void removeAssetFromNeededAssets(AssetFile assetToBeRemoved) {
        neededAssetsPrefs.edit().remove(
                assetToBeRemoved.getPath()
        ).apply();
    }

    public void removeAllAssetsFromNeededAssets() {
        neededAssetsPrefs.edit().clear().apply();
    }

    public List<AssetFile> getNeededAssets() {
        Map<String, String> prefsData = (Map<String, String>) neededAssetsPrefs.getAll();
        List<AssetFile> result = new ArrayList<>();
        for (Map.Entry<String, String> data : prefsData.entrySet()) {
            result.add(new AssetFile(data.getKey(), data.getValue()));
        }
        return result;
    }

    public void addAssetToUnneededAssets(AssetFile assetToBeAdded) {
        unneededAssetsPrefs.edit().putString(
                assetToBeAdded.getPath(),
                assetToBeAdded.getChecksum()
        ).apply();
    }

    public void addAssetsToUnneededAssets(List<AssetFile> assetsToBeAdded) {
        SharedPreferences.Editor editor = unneededAssetsPrefs.edit();

        for (AssetFile asset : assetsToBeAdded) {
            editor.putString(asset.getPath(), asset.getChecksum());
        }

        editor.apply();
    }

    public void removeAssetFromUnneededAssets(AssetFile assetToBeRemoved) {
        unneededAssetsPrefs.edit().remove(
                assetToBeRemoved.getPath()
        ).apply();
    }

    public void removeAllAssetsFromUnNeededAssets() {
        unneededAssetsPrefs.edit().clear().apply();
    }

    public List<AssetFile> getUnneededAssets() {
        Map<String, String> prefsData = (Map<String, String>) unneededAssetsPrefs.getAll();
        List<AssetFile> result = new ArrayList<>();
        for (Map.Entry<String, String> data : prefsData.entrySet()) {
            result.add(new AssetFile(data.getKey(), data.getValue()));
        }
        return result;
    }

    public void setLastInstalledVersionCode(int versionCode) {
        generalInfoPrefs.edit().putInt(LAST_INSTALLED_VERSION_CODE, versionCode).apply();
    }

    public int getLastInstalledVersionCode() {
        return generalInfoPrefs.getInt(LAST_INSTALLED_VERSION_CODE, -1);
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
