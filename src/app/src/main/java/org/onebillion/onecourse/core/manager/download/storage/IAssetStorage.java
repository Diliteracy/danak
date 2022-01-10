package org.onebillion.onecourse.core.manager.download.storage;

import org.onebillion.onecourse.core.manager.download.types.FluentResult;
import org.onebillion.onecourse.core.manager.download.types.Runnable2;

import java.io.InputStream;

public interface IAssetStorage {
    /**
     * Removes a file
     * @param filePath file path on device
     * @return
     */
    boolean delete(String filePath);

    /**
     * Extracts a zip file
     * @param fileTag file tag for logging purposes
     * @param stream the stream to the zip file
     * @param streamDone called when stream download operation is done.
     *                         this does not mean that the stream is downloaded
     * @return
     */
    FluentResult<Boolean> save(String fileTag, InputStream stream, Runnable streamDone,
                               Runnable2<Integer> updateDownloadProgress, long fileSize);

    void extractZipFile(String zipFile, Runnable2<Integer> updateDownloadProgress,
                        Runnable onSuccess, Runnable onError);
}
