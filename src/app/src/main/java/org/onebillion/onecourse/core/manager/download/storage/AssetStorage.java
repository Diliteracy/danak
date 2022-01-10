package org.onebillion.onecourse.core.manager.download.storage;

import org.onebillion.onecourse.core.manager.asset.zip.ZipStatusListener;
import org.onebillion.onecourse.core.manager.asset.zip.ZipUtility;
import org.onebillion.onecourse.core.manager.download.types.FluentResult;
import org.onebillion.onecourse.core.manager.download.types.Runnable2;
import org.onebillion.onecourse.core.manager.download.ZipUtil;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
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

    private static boolean download(InputStream stream, File outputFile, Runnable streamDownloaded,
                                    Runnable2<Integer> updateDownloadProgress, long fileSize) {
        try {
            // mohammad
            BufferedInputStream inputStream = null;
            OutputStream outputStream = null;

            try {
                byte[] fileReader = new byte[4096];

                long fileSizeDownloaded = 0;

                outputStream = new FileOutputStream(outputFile);
                inputStream = new BufferedInputStream(stream);

                while (true) {
                    int read = inputStream.read(fileReader);

                    if (read == -1) {
                        updateDownloadProgress.run(0);
                        break;
                    }

                    outputStream.write(fileReader, 0, read);

                    fileSizeDownloaded += read;

                    updateDownloadProgress.run((int) (fileSizeDownloaded * 100L / fileSize));
                }

                outputStream.flush();
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                if (inputStream != null) {
                    inputStream.close();
                }
                if (outputStream != null) {
                    outputStream.close();
                }
            }
            // end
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
    public FluentResult<Boolean> save(String fileTag, InputStream stream, Runnable streamDone,
                                      Runnable2<Integer> updateDownloadProgress, long fileSize) {
        FluentResult<Boolean> res = new FluentResult<>();

        // generate random zip file name
        String zipFileName = UUID.randomUUID().toString().replace("-", "") + ".zip";
        File zipFile = new File(tempDir, zipFileName);

        // try to remove zip file if exists
        removeFile(zipFile);

        // download zip file
        boolean downloaded = download(stream, zipFile, streamDone, updateDownloadProgress, fileSize);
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

    @Override
    public void extractZipFile(String zipFile, Runnable2<Integer> updateDownloadProgress,
                               Runnable onSuccess, Runnable onError) {
        ZipStatusListener zipStatusListener = new ZipStatusListener() {
            @Override
            public void onFinish(String fileName) {
                onSuccess.run();
            }

            @Override
            public void onWork(int percentage, String fileName) {
                updateDownloadProgress.run(percentage);
            }

            @Override
            public void onError(String error, String fileName) {
                onError.run();
            }
        };

        // extract zip file
        new ZipUtility().extractAll(zipFile,
                rootDir.getAbsolutePath(),
                zipStatusListener);
    }
}
