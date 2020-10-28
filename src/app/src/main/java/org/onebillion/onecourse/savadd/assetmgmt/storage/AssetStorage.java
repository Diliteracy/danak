package org.onebillion.onecourse.savadd.assetmgmt.storage;

import org.apache.commons.io.FileUtils;
import org.onebillion.onecourse.savadd.types.FluentResult;
import org.onebillion.onecourse.savadd.util.ZipUtil;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

public class AssetStorage implements IAssetStorage {
    private final File rootDir;
    private final File tempDir;

    public AssetStorage(File rootDir, File tempDir) {
        this.rootDir = rootDir;
        this.tempDir = tempDir;
    }

    @Override
    public boolean delete(String filePath) {
        File file = new File(rootDir, filePath);
        try {
            if (file.exists()) {
                return file.delete();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private static void removeFile(File file) {
        try {
            if (file.exists()) {
                file.delete();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static boolean download(InputStream stream, File file, Runnable streamDownloaded) {
        try {
            FileUtils.copyInputStreamToFile(stream, file);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        } finally {
            try {
                stream.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
            try {
                streamDownloaded.run();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public FluentResult<Boolean> save(String fileTag, InputStream stream, Runnable streamDone) {
        FluentResult<Boolean> res = new FluentResult<>();

        // generate random zip file name
        String zipFileName = UUID.randomUUID().toString().replace("-", "") + ".zip";
        File zipFile = new File(tempDir, zipFileName);

        // try to remove zip file if exists
        removeFile(zipFile);

        // download zip file
        boolean downloaded = download(stream, zipFile, streamDone);
        if (!downloaded || !zipFile.exists()) {
            return res.addError("خطا در دانلود فایل: " + fileTag);
        }

        // extract zip file
        try {
            ZipUtil.unzip(zipFile, rootDir);
        } catch (IOException e) {
            e.printStackTrace();
            return res.addError("خطا در استخراج فایل ها:‌ " + fileTag);
        }

        // remove zip file
        removeFile(zipFile);

        return res;
    }
}
