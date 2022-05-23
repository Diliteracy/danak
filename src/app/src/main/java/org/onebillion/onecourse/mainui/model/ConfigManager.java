package org.onebillion.onecourse.mainui.model;

import android.annotation.SuppressLint;

import org.onebillion.onecourse.core.utils.OBSystemsManager;
import org.onebillion.onecourse.mainui.activity.MainActivity;
import org.onebillion.onecourse.core.media.OBAudioManager;
import org.onebillion.onecourse.core.media.OBImageManager;
import org.onebillion.onecourse.core.utils.OBUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.StringTokenizer;

/**
 * Mohammad Hanifi
 */
public class ConfigManager {
    private static ConfigManager instance;

    // Extensions
    private final ArrayList<String> imageExtensions = new ArrayList<>(
            Arrays.asList("png", "jpg"));
    private final ArrayList<String> audioExtensions = new ArrayList<>(
            Collections.singletonList("ogg"));
    private final ArrayList<String> videoExtensions = new ArrayList<>(
            Collections.singletonList("mp4"));
    private final ArrayList<String> vectorExtensions = new ArrayList<>(
            Collections.singletonList("svg"));

    // Skin Colours
    private final ArrayList<String> skinColours = new ArrayList<>(Arrays.asList(
            "251,234,209",
            "240,208,180",
            "236,193,156",
            "246,143,115",
            "207,158,118",
            "185,135,103",
            "173,118,77",
            "158,100,60",
            "150,100,75",
            "140,89,68"
    ));

    // Sound Effects
    private final String sfxStar = "trumpet";

    // Localisations
    private final int localisationSkinColourIndex = 3;
    private final String localisationClothColour = "177,33,254";
    private final String localisationLanguageId = "fa";
    private final String localisationFallbackLanguageId = "en_GB";

    // Battery
    private final int lowBatteryLevel = 10;
    private final int enoughBatteryLevel = 30;

    // Night Mode
    private final int nightModeStartHour = 22;
    private final int nightModeEndHour = 6;

    // Passwords
    private final String overviewPassword = "moroor";
    private final String returnFromOverviewPassword = "bazgasht";
    private final String listManagementPassword = "danak";
    private final String userManagementPassword = "karbar";
    private final String exitNightModePassword = "zaman";
    private final String backupDatabasePassword = "backup";
    private final String restoreDatabasePassword = "restore";

    // App
    private final String appGenFolder = "oc-gen";
    private final String appMainFolder = "menu";
    private final String appMasterlist = "community_fa";

    // RectBar
    private final ArrayList<String> rectColors = new ArrayList<>(Arrays.asList(
            "62,185,64",
            "254,205,47",
            "252,13,27",
            "25,149,251"
    ));

    // StarBar
    private final ArrayList<String> starColors = new ArrayList<>(Arrays.asList(
            "129,220,68",
            "185,84,255",
            "241,255,16",
            "237,30,88",
            "35,215,231",
            "255,105,197",
            "255,150,0",
            "0,248,233",
            "255,205,3",
            "0,87,168",
            "255,92,80",
            "114,255,0",
            "138,107,203",
            "226,114,55",
            "29,117,255",
            "0,212,25",
            "195,0,87",
            "255,239,66",
            "225,93,201",
            "255,1,1"
    ));
    private final String starBorderColor = "220,220,220";
    private final String defaultStarColor = "255,255,0";

    // Graphic Scale
    private float internalGraphicScale;

    // Current
    private String currentLanguage;
    private String currentActivityFolder;

    // Search Paths
    private List<String> internalAudioSearchPaths;
    private List<String> internalImageSearchPaths;
    private List<String> internalConfigSearchPaths;
    private List<String> internalVideoSearchPaths;
    private List<String> internalVectorSearchPaths;

    public static ConfigManager getInstance() {
        if (instance == null)
            instance = new ConfigManager();
        return instance;
    }

    public int getSkinColour(int offset) {
        int index = (localisationSkinColourIndex + offset) % skinColours.size();
        return OBUtils.colorFromRGBString(skinColours.get(index));
    }

    public HashMap<String, Float> getSfxVolumes() {
        HashMap<String, Float> sfxVolumes = new HashMap<>();
        sfxVolumes.put("trumpet", 0.3f);
        sfxVolumes.put("wrong", 0.7f);
        sfxVolumes.put("cf_bigsplash", 0.3f);
        sfxVolumes.put("cf_short_slide_2", 1.25f);
        sfxVolumes.put("ripple_click_1", 0.4f);
        return sfxVolumes;
    }

    @SuppressLint("DefaultLocale")
    public void updateGraphicScale(float newWidth, float newHeight) {
        MainActivity.log(String.format("updateGraphicScale called: %f %f", newWidth, newHeight));
        if (newHeight > newWidth) {
            float temp = newWidth;
            newWidth = newHeight;
            newHeight = temp;
        }
        internalGraphicScale = newHeight / 768;
    }

    public float applyGraphicScale(float val) {
        return val * internalGraphicScale;
    }

    public void updateConfigPaths(String newActivityFolder, Boolean force) {
        updateConfigPaths(newActivityFolder, force, null);
    }

    public void updateConfigPaths(String newActivityFolder, Boolean force, String newLanguage) {
        if (currentActivityFolder != null && currentActivityFolder.equals(newActivityFolder) &&
                currentLanguage != null && currentLanguage.equals(newLanguage) && !force) {
            MainActivity.log("OBConfigManager.updateConfigPath no need to update as new values are the current ones");
            return;
        }
        //
        currentActivityFolder = newActivityFolder;
        currentLanguage = newLanguage;
        //
        internalAudioSearchPaths = getAudioSearchPaths(currentActivityFolder, appGenFolder, currentLanguage);
        internalImageSearchPaths = getImageSearchPaths(currentActivityFolder, appGenFolder);
        internalConfigSearchPaths = getConfigSearchPaths(currentActivityFolder, appGenFolder);
        internalVectorSearchPaths = getVectorSearchPaths(currentActivityFolder, appGenFolder);
        internalVideoSearchPaths = getVideoSearchPaths(currentActivityFolder, appGenFolder, currentLanguage);
        //
        OBImageManager.sharedImageManager().clearCaches();
        //
        if (OBAudioManager.audioManager != null) {
            OBAudioManager.audioManager.clearCaches();
        }
    }

    private List<String> generateSearchPathsForFolders(String appDir, String genDir) {
        List<String> result = new ArrayList<>();
        //
        StringTokenizer mainFolderTokens = new StringTokenizer(appDir, ",");
        while (mainFolderTokens.hasMoreTokens()) {
            String token = mainFolderTokens.nextToken();
            //
            if (OBUtils.lastPathComponent(OBUtils.stringByDeletingLastPathComponent(token)).equals("books")) {
                String extraFolder = OBUtils.stringByDeletingLastPathComponent(OBUtils.stringByDeletingLastPathComponent(token));
                //
                result.add(extraFolder);
            }
            //
            result.add(token);
        }
        //
        result.add(genDir);
        //
        return result;
    }

    private List<String> getAudioSearchPaths(String appDir, String genDir, String language) {
        List<String> result = new ArrayList<>();
        List<String> searchPaths = generateSearchPathsForFolders(appDir, genDir);
        //
        List<String> languages = new ArrayList<>();
        if (language != null) languages.add(language);
        if (!languages.contains(localisationLanguageId)) languages.add(localisationLanguageId);
        if (!languages.contains(localisationFallbackLanguageId))
            languages.add(localisationFallbackLanguageId);
        //
        for (String availableLanguage : languages) {
            for (String dir : searchPaths) {
                if (dir == null) continue;
                //
                String newPath = OBUtils.stringByAppendingPathComponent(OBUtils.stringByAppendingPathComponent(dir, "local"), availableLanguage);
                result.add(newPath);
            }
        }
        //
        for (String dir : searchPaths) {
            if (dir == null) continue;
            //
            String newPath = OBUtils.stringByAppendingPathComponent(dir, "sfx");
            result.add(newPath);
        }
        //
        return result;
    }

    private List<String> getImageSearchPaths(String appDir, String genDir) {
        List<String> result = new ArrayList<>();
        List<String> searchPaths = generateSearchPathsForFolders(appDir, genDir);
        //
        for (String resolution : Arrays.asList("img/shared_4", "img/shared_3")) {
            for (String dir : searchPaths) {
                if (dir == null) continue;
                //
                String newPath = OBUtils.stringByAppendingPathComponent(dir, resolution);
                result.add(newPath);
            }
        }
        return result;
    }

    private List<String> getConfigSearchPaths(String appDir, String genDir) {
        List<String> result = new ArrayList<>();
        List<String> searchPaths = generateSearchPathsForFolders(appDir, genDir);
        //
        for (String dir : searchPaths) {
            if (dir == null) continue;
            //
            String newPath = OBUtils.stringByAppendingPathComponent(dir, "config");
            result.add(newPath);
        }
        //
        return result;
    }

    private List<String> getVectorSearchPaths(String appDir, String genDir) {
        List<String> result = new ArrayList<>();
        List<String> searchPaths = generateSearchPathsForFolders(appDir, genDir);
        //
        for (String dir : searchPaths) {
            if (dir == null) continue;
            //
            String newPath = OBUtils.stringByAppendingPathComponent(dir, "img/vector");
            result.add(newPath);
        }
        //
        return result;
    }

    private List<String> getVideoSearchPaths(String appDir, String genDir, String languageCode) {
        List<String> result = new ArrayList<>();
        List<String> searchPaths = generateSearchPathsForFolders(appDir, genDir);
        //
        for (String dir : searchPaths) {
            if (dir == null) continue;
            //
            String newPath = OBUtils.stringByAppendingPathComponent(dir, "/img/movies");
            result.add(newPath);
            //
            newPath = OBUtils.stringByAppendingPathComponent(dir, String.format("/local/%s", languageCode));
            result.add(newPath);
        }
        //
        return result;
    }

    public ArrayList<String> getImageExtensions() {
        return imageExtensions;
    }

    public ArrayList<String> getAudioExtensions() {
        return audioExtensions;
    }

    public ArrayList<String> getVideoExtensions() {
        return videoExtensions;
    }

    public ArrayList<String> getVectorExtensions() {
        return vectorExtensions;
    }

    public ArrayList<String> getSkinColours() {
        return skinColours;
    }

    public String getSfxStar() {
        return sfxStar;
    }

    public int getLocalisationSkinColourIndex() {
        return localisationSkinColourIndex;
    }

    public String getLocalisationClothColour() {
        return localisationClothColour;
    }

    public String getLocalisationLanguageId() {
        return localisationLanguageId;
    }

    public String getLocalisationFallbackLanguageId() {
        return localisationFallbackLanguageId;
    }

    public int getLowBatteryLevel() {
        return lowBatteryLevel;
    }

    public int getEnoughBatteryLevel() {
        return enoughBatteryLevel;
    }

    public int getNightModeStartHour() {
        return nightModeStartHour;
    }

    public int getNightModeEndHour() {
        return nightModeEndHour;
    }

    public String getOverviewPassword() {
        return overviewPassword;
    }

    public String getReturnFromOverviewPassword() {
        return returnFromOverviewPassword;
    }

    public String getListManagementPassword() {
        return listManagementPassword;
    }

    public String getUserManagementPassword() {
        return userManagementPassword;
    }

    public String getExitNightModePassword() {
        return exitNightModePassword;
    }

    public String getBackupDatabasePassword() {
        return backupDatabasePassword;
    }

    public String getRestoreDatabasePassword() {
        return restoreDatabasePassword;
    }

    public String getAppGenFolder() {
        return appGenFolder;
    }

    public String getAppMainFolder() {
        return appMainFolder;
    }

    public String getAppMasterlist() {
        return appMasterlist;
    }

    public ArrayList<String> getRectColors() {
        return rectColors;
    }

    public ArrayList<String> getStarColors() {
        return starColors;
    }

    public String getStarBorderColor() {
        return starBorderColor;
    }

    public String getDefaultStarColor() {
        return defaultStarColor;
    }

    public float getInternalGraphicScale() {
        return internalGraphicScale;
    }

    public String getCurrentLanguage() {
        return currentLanguage;
    }

    public String getCurrentActivityFolder() {
        return currentActivityFolder;
    }

    public List<String> getInternalAudioSearchPaths() {
        return internalAudioSearchPaths;
    }

    public List<String> getInternalImageSearchPaths() {
        return internalImageSearchPaths;
    }

    public List<String> getInternalConfigSearchPaths() {
        return internalConfigSearchPaths;
    }

    public List<String> getInternalVideoSearchPaths() {
        return internalVideoSearchPaths;
    }

    public List<String> getInternalVectorSearchPaths() {
        return internalVectorSearchPaths;
    }
}
