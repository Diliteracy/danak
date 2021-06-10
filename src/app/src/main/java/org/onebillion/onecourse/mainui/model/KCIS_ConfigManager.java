package org.onebillion.onecourse.mainui.model;

import android.annotation.SuppressLint;

import org.onebillion.onecourse.mainui.activity.MainActivity;
import org.onebillion.onecourse.core.media.OBAudioManager;
import org.onebillion.onecourse.core.media.OBImageManager;
import org.onebillion.onecourse.core.utils.OBSystemsManager;
import org.onebillion.onecourse.core.utils.OBUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.StringTokenizer;

/**
 * Mohammad Hanifi
 */
public class KCIS_ConfigManager {
    private static KCIS_ConfigManager instance;

    // Extensions
    private final ArrayList<String> imageExtensions;
    private final ArrayList<String> audioExtensions;
    private final ArrayList<String> videoExtensions;
    private final ArrayList<String> vectorExtensions;

    // Skin Colours
    private final ArrayList<String> skinColours;

    // Sound Effects
    private final String sfxStar;

    // Localisations
    private final int localisationSkinColourIndex;
    private final String localisationClothColour;
    private final String localisationLanguageId;
    private final String localisationFallbackLanguageId;

    // Brightness
    private final boolean isBrightnessManagerEnabled;
    private final int brightnessCheckIntervalSecond;
    private final float brightnessTurnOffValue;

    // Audio
    private final int audioMinVolume;
    private final int audioDefaultVolume;

    // Battery
    private final HashMap<String, BatteryLevel> batteryLevels;

    // Fat Controller
    private final String fatControllerNightModeHours;
    private final int fatControllerPlayzoneActiveHour;

    // Assets
    private final String assetsExternalPath;
    private final boolean assetsLookForZippedFiles;
    private final boolean assetsUnzipAllOnStartup;
    private final String assetsPriorityFolders;

    // Debug
    private final boolean isDebugEnabled;
    private final boolean shouldDebugShowBackArrow;
    private final boolean isDebugCommunityModeOverrideEnabled;
    private final String debugActivateCommunityModeOverridePassword;

    // App
    private final String appGenFolder;
    private final String appMainFolder;
    private final String appMasterlist;

    // Sfx Vols
    private final HashMap<String, Float> internalSfxVolumes;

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
    private List<File> internalAssetsSearchPaths;

    // RectBar
    private final boolean isRectBarVisible;
    private final int numberOfRectsInRectBar;
    private final ArrayList<String> rectColors;

    // StarBar
    private final ArrayList<String> starColors;
    private final String starBorderColor;
    private final String defaultStarColor;

    private KCIS_ConfigManager(Builder builder) {
        this.imageExtensions = builder.imageExtensions;
        this.audioExtensions = builder.audioExtensions;
        this.videoExtensions = builder.videoExtensions;
        this.vectorExtensions = builder.vectorExtensions;
        this.skinColours = builder.skinColours;
        this.sfxStar = builder.sfxStar;
        this.localisationSkinColourIndex = builder.localisationSkinColourIndex;
        this.localisationClothColour = builder.localisationClothColour;
        this.localisationLanguageId = builder.localisationLanguageId;
        this.localisationFallbackLanguageId = builder.localisationFallbackLanguageId;
        this.isBrightnessManagerEnabled = builder.isBrightnessManagerEnabled;
        this.brightnessCheckIntervalSecond = builder.brightnessCheckIntervalSecond;
        this.brightnessTurnOffValue = builder.brightnessTurnOffValue;
        this.audioMinVolume = builder.audioMinVolume;
        this.audioDefaultVolume = builder.audioDefaultVolume;
        this.batteryLevels = builder.batteryLevels;
        this.fatControllerNightModeHours = builder.fatControllerNightModeHours;
        this.fatControllerPlayzoneActiveHour = builder.fatControllerPlayzoneActiveHour;
        this.assetsExternalPath = builder.assetsExternalPath;
        this.assetsLookForZippedFiles = builder.assetsLookForZippedFiles;
        this.assetsUnzipAllOnStartup = builder.assetsUnzipAllOnStartup;
        this.assetsPriorityFolders = builder.assetsPriorityFolders;
        this.isDebugEnabled = builder.isDebugEnabled;
        this.shouldDebugShowBackArrow = builder.shouldDebugShowBackArrow;
        this.isDebugCommunityModeOverrideEnabled = builder.isDebugCommunityModeOverrideEnabled;
        this.debugActivateCommunityModeOverridePassword = builder.debugActivateCommunityModeOverridePassword;
        this.appGenFolder = builder.appGenFolder;
        this.appMainFolder = builder.appMainFolder;
        this.appMasterlist = builder.appMasterlist;
        String appMasterlistPlayzone = builder.appMasterlistPlayzone;
        String appMasterlistLibrary = builder.appMasterlistLibrary;
        this.internalSfxVolumes = builder.internalSfxVolumes;
        this.currentLanguage = builder.currentLanguage;
        this.currentActivityFolder = builder.currentActivityFolder;
        this.isRectBarVisible = builder.isRectBarVisible;
        this.numberOfRectsInRectBar = builder.numberOfRectsInRectBar;
        this.rectColors = builder.rectColors;
        this.starColors = builder.starColors;
        this.starBorderColor = builder.starBorderColor;
        this.defaultStarColor = builder.defaultStarColor;
    }

    public static KCIS_ConfigManager getInstance() {
        if (instance == null)
            instance = loadDefaultConfigManager();
        return instance;
    }

    public static KCIS_ConfigManager setInstance(KCIS_ConfigManager configManager) {
        instance = configManager;
        return instance;
    }

    private static KCIS_ConfigManager loadDefaultConfigManager() {
        HashMap<String, BatteryLevel> batteryLevels = new HashMap<>();
        batteryLevels.put("battery_level_normal", new BatteryLevel(
                100, 35, 0.6f,
                300, false,
                0, false
        ));
        batteryLevels.put("battery_level_low", new BatteryLevel(
                35, 5, 0.4f,
                30, true,
                5, false
        ));
        batteryLevels.put("battery_level_critical", new BatteryLevel(
                5, 0, 0.2f,
                10, false,
                0, true
        ));
        HashMap<String, Float> sfxVolumes = new HashMap<>();
        sfxVolumes.put("trumpet", 0.3f);
        sfxVolumes.put("wrong", 0.7f);
        sfxVolumes.put("cf_bigsplash", 0.3f);
        sfxVolumes.put("cf_short_slide_2", 1.25f);
        sfxVolumes.put("ripple_click_1", 0.4f);
        return new Builder()
                .setImageExtensions(new ArrayList<>(Arrays.asList("png", "jpg")))
                .setAudioExtensions(new ArrayList<>(Arrays.asList("m4a")))
                .setVideoExtensions(new ArrayList<>(Arrays.asList("mp4")))
                .setVectorExtensions(new ArrayList<>(Arrays.asList("svg")))
                .setSkinColours(new ArrayList<>(Arrays.asList(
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
                )))
                .setSfxStar("trumpet")
                .setLocalisationSkinColourIndex(3)
                .setLocalisationClothColour("177,33,254")
                .setLocalisationLanguageId("fa")
                .setLocalisationFallbackLanguageId("en_GB")
                .setBrightnessManagerEnabled(false)
                .setBrightnessCheckIntervalSecond(180)
                .setBrightnessTurnOffValue(0.1f)
                .setAudioMinVolume(0)
                .setAudioDefaultVolume(50)
                .setBatteryLevels(batteryLevels)
                .setFatControllerNightModeHours("5,6")
                .setFatControllerPlayzoneActiveHour(0)
                .setAssetsExternalPath("/onebillion/assets")
                .setAssetsLookForZippedFiles(false)
                .setAssetsUnzipAllOnStartup(false)
                .setAssetsPriorityFolders("oc-gen,oc-setup,oc-community,masterlists")
                .setDebugEnabled(true)
                .setShouldDebugShowBackArrow(true)
                .setDebugCommunityModeOverrideEnabled(true)
                .setDebugActivateCommunityModeOverridePassword("remus")
                .setAppGenFolder("oc-gen")
                .setAppMainFolder("menu")
                .setAppMasterlist("community_fa")
                .setAppMasterlistPlayzone("playzone_fa")
                .setAppMasterlistLibrary("library_fa")
                .setInternalSfxVolumes(sfxVolumes)
                .setRectBarVisible(false)
                .setNumberOfRectsInRectBar(52)
                .setRectColors(new ArrayList<>(Arrays.asList(
                        "62,185,64",
                        "254,205,47",
                        "252,13,27",
                        "25,149,251"
                )))
                .setStarColors(new ArrayList<>(Arrays.asList(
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
                )))
                .setStarBorderColor("220,220,220")
                .setDefaultStarColor("255,255,0")
                .build();
    }

    public int getSkinColour(int offset) {
        int index = (localisationSkinColourIndex + offset) % skinColours.size();
        return OBUtils.colorFromRGBString(skinColours.get(index));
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
        List result = new ArrayList();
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
        List result = new ArrayList();
        List<String> searchPaths = generateSearchPathsForFolders(appDir, genDir);
        //
        List<String> languages = new ArrayList();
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
                if (OBUtils.assetsDirectoryExists(newPath)) {
                    result.add(newPath);
                }
            }
        }
        //
        for (String dir : searchPaths) {
            if (dir == null) continue;
            //
            String newPath = OBUtils.stringByAppendingPathComponent(dir, "sfx");
            if (OBUtils.assetsDirectoryExists(newPath)) {
                result.add(newPath);
            }
        }
        //
        return result;
    }

    private List<String> getImageSearchPaths(String appDir, String genDir) {
        List result = new ArrayList();
        List<String> searchPaths = generateSearchPathsForFolders(appDir, genDir);
        //
        for (String resolution : Arrays.asList("img/shared_4", "img/shared_3")) {
            for (String dir : searchPaths) {
                if (dir == null) continue;
                //
                String newPath = OBUtils.stringByAppendingPathComponent(dir, resolution);
                if (OBUtils.assetsDirectoryExists(newPath)) {
                    result.add(newPath);
                }
            }
        }
        return result;
    }

    private List<String> getConfigSearchPaths(String appDir, String genDir) {
        List result = new ArrayList();
        List<String> searchPaths = generateSearchPathsForFolders(appDir, genDir);
        //
        for (String dir : searchPaths) {
            if (dir == null) continue;
            //
            String newPath = OBUtils.stringByAppendingPathComponent(dir, "config");
            if (OBUtils.assetsDirectoryExists(newPath)) {
                result.add(newPath);
            }
        }
        //
        return result;
    }

    private List<String> getVectorSearchPaths(String appDir, String genDir) {
        List result = new ArrayList();
        List<String> searchPaths = generateSearchPathsForFolders(appDir, genDir);
        //
        for (String dir : searchPaths) {
            if (dir == null) continue;
            //
            String newPath = OBUtils.stringByAppendingPathComponent(dir, "img/vector");
            if (OBUtils.assetsDirectoryExists(newPath)) {
                result.add(newPath);
            }
        }
        //
        return result;
    }

    private List<String> getVideoSearchPaths(String appDir, String genDir, String languageCode) {
        List result = new ArrayList();
        List<String> searchPaths = generateSearchPathsForFolders(appDir, genDir);
        //
        for (String dir : searchPaths) {
            if (dir == null) continue;
            //
            String newPath = OBUtils.stringByAppendingPathComponent(dir, "/img/movies");
            if (OBUtils.assetsDirectoryExists(newPath)) {
                result.add(newPath);
            }
            //
            newPath = OBUtils.stringByAppendingPathComponent(dir, String.format("/local/%s", languageCode));
            if (OBUtils.assetsDirectoryExists(newPath)) {
                result.add(newPath);
            }
        }
        //
        return result;
    }

    public List<File> getExternalAssetsSearchPaths() {
        if (internalAssetsSearchPaths == null) {
            internalAssetsSearchPaths = OBSystemsManager.sharedManager.getExternalAssetsFolders();
        }
        return internalAssetsSearchPaths;
    }

    public List<String> getZippedAssetsPriorityFolders() {
        return Arrays.asList(assetsPriorityFolders.split(","));
    }

    public Boolean isActivateCommunityModeOverridePasswordCorrect(String password) {
        String correctValue = debugActivateCommunityModeOverridePassword;
        return correctValue != null && correctValue.equals(password);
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

    public String getSfxStar() {
        return sfxStar;
    }

    public int getLocalisationSkinColourIndex() {
        return localisationSkinColourIndex;
    }

    public String getLocalisationClothColour() {
        return localisationClothColour;
    }

    public boolean isBrightnessManagerEnabled() {
        return isBrightnessManagerEnabled;
    }

    public int getBrightnessCheckIntervalSecond() {
        return brightnessCheckIntervalSecond;
    }

    public float getBrightnessTurnOffValue() {
        return brightnessTurnOffValue;
    }

    public int getAudioMinVolume() {
        return audioMinVolume;
    }

    public int getAudioDefaultVolume() {
        return audioDefaultVolume;
    }

    public HashMap<String, BatteryLevel> getBatteryLevels() {
        return batteryLevels;
    }

    public String getFatControllerNightModeHours() {
        return fatControllerNightModeHours;
    }

    public int getFatControllerPlayzoneActiveHour() {
        return fatControllerPlayzoneActiveHour;
    }

    public String getAssetsExternalPath() {
        return assetsExternalPath;
    }

    public boolean isAssetsLookForZippedFiles() {
        return assetsLookForZippedFiles;
    }

    public boolean isAssetsUnzipAllOnStartup() {
        return assetsUnzipAllOnStartup;
    }

    public boolean isDebugEnabled() {
        return isDebugEnabled;
    }

    public boolean isShouldDebugShowBackArrow() {
        return shouldDebugShowBackArrow;
    }

    public boolean isDebugCommunityModeOverrideEnabled() {
        return isDebugCommunityModeOverrideEnabled;
    }

    public String getAppMainFolder() {
        return appMainFolder;
    }

    public String getAppMasterlist() {
        return appMasterlist;
    }

    public HashMap<String, Float> getInternalSfxVolumes() {
        return internalSfxVolumes;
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

    public boolean isRectBarVisible() {
        return isRectBarVisible;
    }

    public int getNumberOfRectsInRectBar() {
        return numberOfRectsInRectBar;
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

    public static class Builder {
        // Extensions
        private ArrayList<String> imageExtensions;
        private ArrayList<String> audioExtensions;
        private ArrayList<String> videoExtensions;
        private ArrayList<String> vectorExtensions;

        // Skin Colours
        private ArrayList<String> skinColours;

        // Sound Effects
        private String sfxStar;

        // Localisations
        private int localisationSkinColourIndex;
        private String localisationClothColour;
        private String localisationLanguageId;
        private String localisationFallbackLanguageId;

        // Brightness
        private boolean isBrightnessManagerEnabled;
        private int brightnessCheckIntervalSecond;
        private float brightnessTurnOffValue;

        // Audio
        private int audioMinVolume;
        private int audioDefaultVolume;

        // Battery
        private HashMap<String, BatteryLevel> batteryLevels;

        // Fat Controller
        private String fatControllerNightModeHours;
        private int fatControllerPlayzoneActiveHour;

        // Assets
        private String assetsExternalPath;
        private boolean assetsLookForZippedFiles;
        private boolean assetsUnzipAllOnStartup;
        private String assetsPriorityFolders;

        // Debug
        private boolean isDebugEnabled;
        private boolean shouldDebugShowBackArrow;
        private boolean isDebugCommunityModeOverrideEnabled;
        private String debugActivateCommunityModeOverridePassword;

        // App
        private String appGenFolder;
        private String appMainFolder;
        private String appMasterlist;
        private String appMasterlistPlayzone;
        private String appMasterlistLibrary;

        // Sfx Vols
        private HashMap<String, Float> internalSfxVolumes;

        // Current
        private String currentLanguage;
        private String currentActivityFolder;

        // RectBar
        private boolean isRectBarVisible;
        private int numberOfRectsInRectBar;
        private ArrayList<String> rectColors;

        // StarBar
        private ArrayList<String> starColors;
        private String starBorderColor;
        private String defaultStarColor;

        public Builder setImageExtensions(ArrayList<String> imageExtensions) {
            this.imageExtensions = imageExtensions;
            return this;
        }

        public Builder setAudioExtensions(ArrayList<String> audioExtensions) {
            this.audioExtensions = audioExtensions;
            return this;
        }

        public Builder setVideoExtensions(ArrayList<String> videoExtensions) {
            this.videoExtensions = videoExtensions;
            return this;
        }

        public Builder setVectorExtensions(ArrayList<String> vectorExtensions) {
            this.vectorExtensions = vectorExtensions;
            return this;
        }

        public Builder setSkinColours(ArrayList<String> skinColours) {
            this.skinColours = skinColours;
            return this;
        }

        public Builder setSfxStar(String sfxStar) {
            this.sfxStar = sfxStar;
            return this;
        }

        public Builder setLocalisationSkinColourIndex(int localisationSkinColourIndex) {
            this.localisationSkinColourIndex = localisationSkinColourIndex;
            return this;
        }

        public Builder setLocalisationClothColour(String localisationClothColour) {
            this.localisationClothColour = localisationClothColour;
            return this;
        }

        public Builder setLocalisationLanguageId(String localisationLanguageId) {
            this.localisationLanguageId = localisationLanguageId;
            return this;
        }

        public Builder setLocalisationFallbackLanguageId(String localisationFallbackLanguageId) {
            this.localisationFallbackLanguageId = localisationFallbackLanguageId;
            return this;
        }

        public Builder setBrightnessManagerEnabled(boolean brightnessManagerEnabled) {
            isBrightnessManagerEnabled = brightnessManagerEnabled;
            return this;
        }

        public Builder setBrightnessCheckIntervalSecond(int brightnessCheckIntervalSecond) {
            this.brightnessCheckIntervalSecond = brightnessCheckIntervalSecond;
            return this;
        }

        public Builder setBrightnessTurnOffValue(float brightnessTurnOffValue) {
            this.brightnessTurnOffValue = brightnessTurnOffValue;
            return this;
        }

        public Builder setAudioMinVolume(int audioMinVolume) {
            this.audioMinVolume = audioMinVolume;
            return this;
        }

        public Builder setAudioDefaultVolume(int audioDefaultVolume) {
            this.audioDefaultVolume = audioDefaultVolume;
            return this;
        }

        public Builder setBatteryLevels(HashMap<String, BatteryLevel> batteryLevels) {
            this.batteryLevels = batteryLevels;
            return this;
        }

        public Builder setFatControllerNightModeHours(String fatControllerNightModeHours) {
            this.fatControllerNightModeHours = fatControllerNightModeHours;
            return this;
        }

        public Builder setFatControllerPlayzoneActiveHour(int fatControllerPlayzoneActiveHour) {
            this.fatControllerPlayzoneActiveHour = fatControllerPlayzoneActiveHour;
            return this;
        }

        public Builder setAssetsExternalPath(String assetsExternalPath) {
            this.assetsExternalPath = assetsExternalPath;
            return this;
        }

        public Builder setAssetsLookForZippedFiles(boolean assetsLookForZippedFiles) {
            this.assetsLookForZippedFiles = assetsLookForZippedFiles;
            return this;
        }

        public Builder setAssetsUnzipAllOnStartup(boolean assetsUnzipAllOnStartup) {
            this.assetsUnzipAllOnStartup = assetsUnzipAllOnStartup;
            return this;
        }

        public Builder setAssetsPriorityFolders(String assetsPriorityFolders) {
            this.assetsPriorityFolders = assetsPriorityFolders;
            return this;
        }

        public Builder setDebugEnabled(boolean debugEnabled) {
            isDebugEnabled = debugEnabled;
            return this;
        }

        public Builder setShouldDebugShowBackArrow(boolean shouldDebugShowBackArrow) {
            this.shouldDebugShowBackArrow = shouldDebugShowBackArrow;
            return this;
        }

        public Builder setDebugCommunityModeOverrideEnabled(boolean debugCommunityModeOverrideEnabled) {
            isDebugCommunityModeOverrideEnabled = debugCommunityModeOverrideEnabled;
            return this;
        }

        public Builder setDebugActivateCommunityModeOverridePassword(String debugActivateCommunityModeOverridePassword) {
            this.debugActivateCommunityModeOverridePassword = debugActivateCommunityModeOverridePassword;
            return this;
        }

        public Builder setAppGenFolder(String appGenFolder) {
            this.appGenFolder = appGenFolder;
            return this;
        }

        public Builder setAppMainFolder(String appMainFolder) {
            this.appMainFolder = appMainFolder;
            return this;
        }

        public Builder setAppMasterlist(String appMasterlist) {
            this.appMasterlist = appMasterlist;
            return this;
        }

        public Builder setAppMasterlistPlayzone(String appMasterlistPlayzone) {
            this.appMasterlistPlayzone = appMasterlistPlayzone;
            return this;
        }

        public Builder setAppMasterlistLibrary(String appMasterlistLibrary) {
            this.appMasterlistLibrary = appMasterlistLibrary;
            return this;
        }

        public Builder setInternalSfxVolumes(HashMap<String, Float> sfxVolumes) {
            this.internalSfxVolumes = sfxVolumes;
            return this;
        }

        public Builder setRectBarVisible(boolean rectBarVisible) {
            this.isRectBarVisible = rectBarVisible;
            return this;
        }

        public Builder setNumberOfRectsInRectBar(int numberOfRectsInRectBar) {
            this.numberOfRectsInRectBar = numberOfRectsInRectBar;
            return this;
        }

        public Builder setRectColors(ArrayList<String> rectColors) {
            this.rectColors = rectColors;
            return this;
        }

        public Builder setStarColors(ArrayList<String> starColors) {
            this.starColors = starColors;
            return this;
        }

        public Builder setStarBorderColor(String starBorderColor) {
            this.starBorderColor = starBorderColor;
            return this;
        }

        public Builder setDefaultStarColor(String color) {
            this.defaultStarColor = color;
            return this;
        }

        public KCIS_ConfigManager build() {
            this.currentActivityFolder = this.appMainFolder;
            this.currentLanguage = this.localisationLanguageId;
            return new KCIS_ConfigManager(this);
        }
    }

    public static class BatteryLevel {
        public int batteryMaxValue;
        public int batteryMinValue;
        public float batteryMaxBrightness;
        public int batteryMaxScreenTimeoutSeconds;
        public boolean isBatteryChargeReminderEnabled;
        public int batteryChargeReminderInternalMinutes;
        public boolean isBatteryLockScreenEnabled;

        public BatteryLevel(int batteryMaxValue, int batteryMinValue, float batteryMaxBrightness, int batteryMaxScreenTimeoutSeconds, boolean isBatteryChargeReminderEnabled, int batteryChargeReminderInternalMinutes, boolean isBatteryLockScreenEnabled) {
            this.batteryMaxValue = batteryMaxValue;
            this.batteryMinValue = batteryMinValue;
            this.batteryMaxBrightness = batteryMaxBrightness;
            this.batteryMaxScreenTimeoutSeconds = batteryMaxScreenTimeoutSeconds;
            this.isBatteryChargeReminderEnabled = isBatteryChargeReminderEnabled;
            this.batteryChargeReminderInternalMinutes = batteryChargeReminderInternalMinutes;
            this.isBatteryLockScreenEnabled = isBatteryLockScreenEnabled;
        }
    }
}
