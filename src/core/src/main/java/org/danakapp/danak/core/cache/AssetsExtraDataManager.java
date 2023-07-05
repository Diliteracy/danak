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

/**
 * The AssetsExtraDataManager class is responsible for managing extra data related to assets.
 */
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

    /**
     * The AssetsExtraDataManager class is responsible for managing extra data related to assets.
     */
    protected AssetsExtraDataManager(Context context) {
        this.generalInfoPrefs = context.getSharedPreferences(GENERAL_INFO, Context.MODE_PRIVATE);
        this.availableAssetsOnDevicePrefs = context.getSharedPreferences(AVAILABLE_ASSETS_ON_DEVICE, Context.MODE_PRIVATE);
        this.neededAssetsPrefs = context.getSharedPreferences(NEEDED_ASSETS, Context.MODE_PRIVATE);
        this.unneededAssetsPrefs = context.getSharedPreferences(UNNEEDED_ASSETS, Context.MODE_PRIVATE);
    }

    /**
     * Adds an asset to the available assets on the device.
     *
     * @param assetToBeAdded The asset to be added, represented as a pair of asset ID and asset name.
     */
    public void addAssetToAvailableAssetsOnDevice(Pair<String, String> assetToBeAdded) {
        availableAssetsOnDevicePrefs.edit().putString(
                assetToBeAdded.getFirst(),
                assetToBeAdded.getSecond()
        ).apply();
    }

    /**
     * Adds multiple assets to the available assets on the device.
     *
     * @param assetsToBeAdded The list of assets to be added, represented as pairs of asset ID and asset name.
     */
    public void addAssetsToAvailableAssetsOnDevice(List<Pair<String, String>> assetsToBeAdded) {
        SharedPreferences.Editor editor = availableAssetsOnDevicePrefs.edit();

        for (Pair<String, String> asset : assetsToBeAdded) {
            editor.putString(asset.getFirst(), asset.getSecond());
        }

        editor.apply();
    }

    /**
     * The AssetsExtraDataManager class is responsible for managing extra data related to assets.
     */
    public void removeAssetFromAvailableAssetsOnDevice(Pair<String, String> assetToBeRemoved) {
        availableAssetsOnDevicePrefs.edit().remove(
                assetToBeRemoved.getFirst()
        ).apply();
    }

    /**
     * Removes all assets from the available assets on the device.
     */
    public void removeAllAssetsFromAvailableAssetsOnDevice() {
        availableAssetsOnDevicePrefs.edit().clear().apply();
    }

    /**
     * Retrieves the list of available assets on the device.
     *
     * @return The list of available assets, represented as pairs of asset ID and asset name.
     */
    public List<Pair<String, String>> getAvailableAssetsOnDevice() {
        Map<String, String> prefsData = (Map<String, String>) availableAssetsOnDevicePrefs.getAll();
        List<Pair<String, String>> result = new ArrayList<>();
        for (Map.Entry<String, String> data : prefsData.entrySet()) {
            result.add(new Pair<>(data.getKey(), data.getValue()));
        }
        return result;
    }


    /**
     * Adds an asset to the needed assets.
     *
     * @param assetToBeAdded The asset to be added, represented as a pair of asset ID and asset name.
     */
    public void addAssetToNeededAssets(Pair<String, String> assetToBeAdded) {
        neededAssetsPrefs.edit().putString(
                assetToBeAdded.getFirst(),
                assetToBeAdded.getSecond()
        ).apply();
    }


    /**
     * Adds the specified assets to the neededAssetsPrefs.
     *
     * @param assetsToBeAdded a list of pairs representing the assets to be added
     */
    public void addAssetsToNeededAssets(List<Pair<String, String>> assetsToBeAdded) {
        SharedPreferences.Editor editor = neededAssetsPrefs.edit();

        for (Pair<String, String> asset : assetsToBeAdded) {
            editor.putString(asset.getFirst(), asset.getSecond());
        }

        editor.apply();
    }

    /**
     * Removes the specified asset from the neededAssetsPrefs.
     *
     * @param assetToBeRemoved the asset to be removed
     */
    public void removeAssetFromNeededAssets(Pair<String, String> assetToBeRemoved) {
        neededAssetsPrefs.edit().remove(
                assetToBeRemoved.getFirst()
        ).apply();
    }

    /**
     * Removes all assets from the neededAssetsPrefs.
     */
    public void removeAllAssetsFromNeededAssets() {
        neededAssetsPrefs.edit().clear().apply();
    }


    /**
     * Retrieves all the assets from the neededAssetsPrefs.
     *
     * @return a list of pairs representing the retrieved assets
     */
    public List<Pair<String, String>> getNeededAssets() {
        Map<String, String> prefsData = (Map<String, String>) neededAssetsPrefs.getAll();
        List<Pair<String, String>> result = new ArrayList<>();
        for (Map.Entry<String, String> data : prefsData.entrySet()) {
            result.add(new Pair<>(data.getKey(), data.getValue()));
        }
        return result;
    }

    /**
     * Adds the specified asset to the unneededAssetsPrefs.
     *
     * @param assetToBeAdded the asset to be added
     */
    public void addAssetToUnneededAssets(Pair<String, String> assetToBeAdded) {
        unneededAssetsPrefs.edit().putString(
                assetToBeAdded.getFirst(),
                assetToBeAdded.getSecond()
        ).apply();
    }

    /**
     * Adds the specified assets to the unneededAssetsPrefs.
     *
     * @param assetsToBeAdded a list of pairs representing the assets to be added
     */
    public void addAssetsToUnneededAssets(List<Pair<String, String>> assetsToBeAdded) {
        SharedPreferences.Editor editor = unneededAssetsPrefs.edit();

        for (Pair<String, String> asset : assetsToBeAdded) {
            editor.putString(asset.getFirst(), asset.getSecond());
        }

        editor.apply();
    }

    /**
     * Removes the specified asset from the unneededAssetsPrefs.
     *
     * @param assetToBeRemoved the asset to be removed
     */
    public void removeAssetFromUnneededAssets(Pair<String, String> assetToBeRemoved) {
        unneededAssetsPrefs.edit().remove(
                assetToBeRemoved.getFirst()
        ).apply();
    }

    /**
     * Retrieves the list of unneeded assets from the preferences.
     *
     * @return a list of pairs representing the unneeded assets
     */
    public List<Pair<String, String>> getUnneededAssets() {
        Map<String, String> prefsData = (Map<String, String>) unneededAssetsPrefs.getAll();
        List<Pair<String, String>> result = new ArrayList<>();
        for (Map.Entry<String, String> data : prefsData.entrySet()) {
            result.add(new Pair<>(data.getKey(), data.getValue()));
        }
        return result;
    }

    /**
     * Sets the last installed version code in the preferences.
     *
     * @param versionCode the last installed version code
     */
    public void setLastInstalledVersionCode(int versionCode) {
        generalInfoPrefs.edit().putInt(LAST_INSTALLED_VERSION_CODE, versionCode).apply();
    }

    /**
     * Retrieves the last installed version code from the preferences.
     *
     * @return the last installed version code, or -1 if not found
     */
    public int getLastInstalledVersionCode() {
        return generalInfoPrefs.getInt(LAST_INSTALLED_VERSION_CODE, -1);
    }

    /**
     * Sets the total assets size in the preferences.
     *
     * @param size the total assets size
     */
    public void setTotalAssetsSize(long size) {
        generalInfoPrefs.edit().putLong(TOTAL_ASSETS_SIZE, size).apply();
    }

    /**
     * Retrieves the total assets size from the preferences.
     *
     * @return the total assets size, or 0 if not found
     */
    public long getTotalAssetsSize() {
        return generalInfoPrefs.getLong(TOTAL_ASSETS_SIZE, 0);
    }

    /**
     * Sets the installed assets size in the preferences.
     *
     * @param size the installed assets size
     */
    public void setInstalledAssetsSize(long size) {
        generalInfoPrefs.edit().putLong(INSTALLED_ASSETS_SIZE, size).apply();
    }

    /**
     * Retrieves the installed assets size from the preferences.
     *
     * @return the installed assets size, or 0 if not found
     */
    public long getInstalledAssetsSize() {
        return generalInfoPrefs.getLong(INSTALLED_ASSETS_SIZE, 0);
    }
}
