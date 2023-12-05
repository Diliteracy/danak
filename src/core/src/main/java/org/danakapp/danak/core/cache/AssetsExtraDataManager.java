package org.danakapp.danak.core.cache;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The AssetsExtraDataManager class is responsible for managing extra data related to assets.
 */
public class AssetsExtraDataManager {
    private final String GENERAL_INFO = "assets_general_info";
    private final String AVAILABLE_ASSETS_ON_DEVICE = "available_assets_on_device";
    private final String REQUIRED_ASSETS = "required_assets";
    private final String NEEDED_ASSETS = "needed_assets";
    private final String UNNEEDED_ASSETS = "unneeded_assets";
    private final String LAST_INSTALLED_VERSION_CODE = "last_installed_version_code";
    private final String LAST_RETRIEVED_ASSETS_INFO_VERSION_CODE = "last_retrieved_assets_info_version_code";
    private final String TOTAL_ASSETS_SIZE = "total_assets_size";
    private final String INSTALLED_ASSETS_SIZE = "installed_assets_size";
    private final SharedPreferences generalInfoPrefs;
    private final SharedPreferences availableAssetsOnDevicePrefs;
    private final SharedPreferences requiredAssetsPrefs;
    private final SharedPreferences neededAssetsPrefs;
    private final SharedPreferences unneededAssetsPrefs;

    /**
     * The AssetsExtraDataManager class is responsible for managing extra data related to assets.
     */
    protected AssetsExtraDataManager(Context context) {
        this.generalInfoPrefs = context.getSharedPreferences(GENERAL_INFO, Context.MODE_PRIVATE);
        this.availableAssetsOnDevicePrefs = context.getSharedPreferences(AVAILABLE_ASSETS_ON_DEVICE, Context.MODE_PRIVATE);
        this.requiredAssetsPrefs = context.getSharedPreferences(REQUIRED_ASSETS, Context.MODE_PRIVATE);
        this.neededAssetsPrefs = context.getSharedPreferences(NEEDED_ASSETS, Context.MODE_PRIVATE);
        this.unneededAssetsPrefs = context.getSharedPreferences(UNNEEDED_ASSETS, Context.MODE_PRIVATE);
    }

    /**
     * Adds an asset to the available assets on the device.
     *
     * @param assetToBeAdded The asset to be added, represented by an AssetFile object.
     */
    public void addAssetToAvailableAssetsOnDevice(AssetFile assetToBeAdded) {
        availableAssetsOnDevicePrefs.edit().putString(
                assetToBeAdded.getPath(),
                assetToBeAdded.getChecksum()
        ).apply();
    }

    /**
     * Adds multiple assets to the available assets on the device.
     *
     * @param assetsToBeAdded The list of assets to be added, represented by AssetFile objects.
     */
    public void addAssetsToAvailableAssetsOnDevice(List<AssetFile> assetsToBeAdded) {
        SharedPreferences.Editor editor = availableAssetsOnDevicePrefs.edit();

        for (AssetFile asset : assetsToBeAdded) {
            editor.putString(asset.getPath(), asset.getChecksum());
        }

        editor.apply();
    }

    /**
     * Removes an asset from available assets on device.
     * 
     * @param assetToBeRemoved The asset to be removed, represented by an AssetFile object.
     */
    public void removeAssetFromAvailableAssetsOnDevice(AssetFile assetToBeRemoved) {
        availableAssetsOnDevicePrefs.edit().remove(
                assetToBeRemoved.getPath()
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
     * @return The list of available assets, represented by AssetFile objects.
     */
    public List<AssetFile> getAvailableAssetsOnDevice() {
        Map<String, String> prefsData = (Map<String, String>) availableAssetsOnDevicePrefs.getAll();
        List<AssetFile> result = new ArrayList<>();
        for (Map.Entry<String, String> data : prefsData.entrySet()) {
            result.add(new AssetFile(data.getKey(), data.getValue()));
        }
        return result;
    }

    /**
     * Adds an asset to the required assets.
     *
     * @param assetToBeAdded The asset to be added, represented by an AssetFile object.
     */
    public void addAssetToRequiredAssets(AssetFile assetToBeAdded) {
        requiredAssetsPrefs.edit().putString(
                assetToBeAdded.getPath(),
                assetToBeAdded.getChecksum()
        ).apply();
    }

    /**
     * Adds the specified assets to the requiredAssetsPrefs.
     *
     * @param assetsToBeAdded a list of AssetFile representing the assets to be added
     */
    public void addAssetsToRequiredAssets(List<AssetFile> assetsToBeAdded) {
        SharedPreferences.Editor editor = requiredAssetsPrefs.edit();

        for (AssetFile asset : assetsToBeAdded) {
            editor.putString(asset.getPath(), asset.getChecksum());
        }

        editor.apply();
    }

    /**
     * Removes the specified asset from the requiredAssetsPrefs.
     *
     * @param assetToBeRemoved the asset to be removed
     */
    public void removeAssetFromRequiredAssets(AssetFile assetToBeRemoved) {
        requiredAssetsPrefs.edit().remove(
                assetToBeRemoved.getPath()
        ).apply();
    }

    /**
     * Removes all assets from the requiredAssetsPrefs.
     */
    public void removeAllAssetsFromRequiredAssets() {
        requiredAssetsPrefs.edit().clear().apply();
    }

    /**
     * Retrieves all the assets from the requiredAssetsPrefs.
     *
     * @return a list of AssetFile representing the retrieved assets
     */
    public List<AssetFile> getRequiredAssets() {
        Map<String, String> prefsData = (Map<String, String>) requiredAssetsPrefs.getAll();
        List<AssetFile> result = new ArrayList<>();
        for (Map.Entry<String, String> data : prefsData.entrySet()) {
            result.add(new AssetFile(data.getKey(), data.getValue()));
        }
        return result;
    }

    /**
     * Adds an asset to the needed assets.
     *
     * @param assetToBeAdded The asset to be added, represented by an AssetFile object.
     */
    public void addAssetToNeededAssets(AssetFile assetToBeAdded) {
        neededAssetsPrefs.edit().putString(
                assetToBeAdded.getPath(),
                assetToBeAdded.getChecksum()
        ).apply();
    }

    /**
     * Adds the specified assets to the neededAssetsPrefs.
     *
     * @param assetsToBeAdded a list of AssetFile representing the assets to be added
     */
    public void addAssetsToNeededAssets(List<AssetFile> assetsToBeAdded) {
        SharedPreferences.Editor editor = neededAssetsPrefs.edit();

        for (AssetFile asset : assetsToBeAdded) {
            editor.putString(asset.getPath(), asset.getChecksum());
        }

        editor.apply();
    }

    /**
     * Removes the specified asset from the neededAssetsPrefs.
     *
     * @param assetToBeRemoved the asset to be removed
     */
    public void removeAssetFromNeededAssets(AssetFile assetToBeRemoved) {
        neededAssetsPrefs.edit().remove(
                assetToBeRemoved.getPath()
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
     * @return a list of AssetFile representing the retrieved assets
     */
    public List<AssetFile> getNeededAssets() {
        Map<String, String> prefsData = (Map<String, String>) neededAssetsPrefs.getAll();
        List<AssetFile> result = new ArrayList<>();
        for (Map.Entry<String, String> data : prefsData.entrySet()) {
            result.add(new AssetFile(data.getKey(), data.getValue()));
        }
        return result;
    }

    /**
     * Adds the specified asset to the unneededAssetsPrefs.
     *
     * @param assetToBeAdded the asset to be added
     */
    public void addAssetToUnneededAssets(AssetFile assetToBeAdded) {
        unneededAssetsPrefs.edit().putString(
                assetToBeAdded.getPath(),
                assetToBeAdded.getChecksum()
        ).apply();
    }

    /**
     * Adds the specified assets to the unneededAssetsPrefs.
     *
     * @param assetsToBeAdded a list of AssetFile representing the assets to be added
     */
    public void addAssetsToUnneededAssets(List<AssetFile> assetsToBeAdded) {
        SharedPreferences.Editor editor = unneededAssetsPrefs.edit();

        for (AssetFile asset : assetsToBeAdded) {
            editor.putString(asset.getPath(), asset.getChecksum());
        }

        editor.apply();
    }

    /**
     * Removes the specified asset from the unneededAssetsPrefs.
     *
     * @param assetToBeRemoved the asset to be removed
     */
    public void removeAssetFromUnneededAssets(AssetFile assetToBeRemoved) {
        unneededAssetsPrefs.edit().remove(
                assetToBeRemoved.getPath()
        ).apply();
    }

    /**
     * Removes all assets from unneeded assets.
     */
    public void removeAllAssetsFromUnNeededAssets() {
        unneededAssetsPrefs.edit().clear().apply();
    }

    /**
     * Retrieves the list of unneeded assets from the preferences.
     *
     * @return a list of AssetFile representing the unneeded assets
     */
    public List<AssetFile> getUnneededAssets() {
        Map<String, String> prefsData = (Map<String, String>) unneededAssetsPrefs.getAll();
        List<AssetFile> result = new ArrayList<>();
        for (Map.Entry<String, String> data : prefsData.entrySet()) {
            result.add(new AssetFile(data.getKey(), data.getValue()));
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
     * Sets the last retrieved assets info version code in the preferences.
     *
     * @param versionCode the last retrieved assets info version code
     */
    public void setLastRetrievedAssetsInfoVersionCode(int versionCode) {
        generalInfoPrefs.edit().putInt(LAST_RETRIEVED_ASSETS_INFO_VERSION_CODE, versionCode).apply();
    }

    /**
     * Retrieves the last retrieved assets info version code from the preferences.
     *
     * @return the last retrieved assets info version code, or -1 if not found
     */
    public int getLastRetrievedAssetsInfoVersionCode() {
        return generalInfoPrefs.getInt(LAST_RETRIEVED_ASSETS_INFO_VERSION_CODE, -1);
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
