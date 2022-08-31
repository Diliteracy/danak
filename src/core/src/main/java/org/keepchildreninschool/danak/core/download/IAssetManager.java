package org.keepchildreninschool.danak.core.download;

import android.content.res.AssetFileDescriptor;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

/**
 * Saeid Farahi: This class handles IAssetPlan, IAssetDownloader and IAssetStore to manage app's required assets
 */
public interface IAssetManager {
    public AssetFileDescriptor getAssetFileDescriptor(String path) throws FileNotFoundException;
    public InputStream getInputStream(String path) throws IOException;
    public void run(Runnable callback);
    String getAssetType();
}
