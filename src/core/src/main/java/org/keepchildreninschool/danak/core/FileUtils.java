package org.keepchildreninschool.danak.core;

import android.content.Context;
import android.graphics.Typeface;

import org.keepchildreninschool.danak.core.cache.PlayZoneMediaManager;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FileUtils {
    private static FileUtils instance;
    private final Context context;

    private FileUtils(Context context) {
        this.context = context;
    }

    public static void createInstance(Context context) {
        instance = new FileUtils(context);
    }

    public static FileUtils getInstance() {
        return instance;
    }

    public String getFilePathForTempFile() {
        String fileName = new SimpleDateFormat("yyyy_MM_dd_HH_mm_ss").format(new Date());
        try {
            File outputFile = File.createTempFile(fileName, ".tmp", context.getCacheDir());
            return outputFile.getPath();
        } catch (Exception exception) {
            Logger logger = Logger.getAnonymousLogger();
            logger.log(Level.SEVERE, "Error in filePathForTempFile", exception);
        }
        return null;
    }

    public void deleteEmptyFilesInFolder(String folderName) {
        try {
            File outputDir = context.getDir(folderName, Context.MODE_PRIVATE);
            for (File file : outputDir.listFiles()) {
                if (file.length() == 0)
                    file.delete();
            }
        } catch (Exception exception) {
            Logger logger = Logger.getAnonymousLogger();
            logger.log(Level.SEVERE, "Error in deleteEmptyFilesInFolder", exception);
        }
    }

    public void cleanUpTempFiles() {
        File outputDir = context.getCacheDir();
        File[] files = outputDir.listFiles();
        for (File file : files) {
            file.delete();
        }
    }

    public String pathToMedia(String fileName) {
        File dir = context.getDir(PlayZoneMediaManager.MEDIA_FOLDER, Context.MODE_PRIVATE);
        return dir.getAbsolutePath() + "/" + fileName;
    }

    public Typeface createTypeFaceFromAssets(String fontPath) {
        return Typeface.createFromAsset(context.getAssets(), fontPath);
    }
}
