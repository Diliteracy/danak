package org.onebillion.onecourse.core.manager.asset.download;

import java.util.List;
import java.util.Map;

/**
 * A download manager with simple functionalities.
 */
public interface IDownloadManager {

    int SINGLE_DOWNLOADS = 0;

    /**
     * Start to download a file. Download id will be assigned automatically.
     * Download will be added to {@link IDownloadManager#SINGLE_DOWNLOADS} queue.
     * @param url complete url of the file to be downloaded.
     * @param filePath path to where the file should save on local storage.
     * @param customHeaders custom headers for using in download requesst.
     *                      pass <code>null</code> if no custom headers needed.
     * @return the assigned download id.
     */
    int start(String url, String filePath, Map<String, String> customHeaders);

    /**
     * Cancel the download of a file which is in the {@link IDownloadManager#SINGLE_DOWNLOADS} queue.
     * The file will be removed.
     * @param id download id of the file.
     */
    void cancel(int id);

    /**
     * Resume the download of a file which is in the {@link IDownloadManager#SINGLE_DOWNLOADS} queue.
     * @param id downlaod id of the file.
     */
    void resume(int id);

    /**
     * Pause the download of a file which is in the {@link IDownloadManager#SINGLE_DOWNLOADS} queue.
     * @param id downlaod id of the file.
     */
    void pause(int id);

    /**
     * Return a {@link DownloadFile} object using download id.
     * @param id download id.
     * @param result callback to notify the caller when the result is ready.
     */
    void getDownload(int id, Result<DownloadFile> result);

    /**
     * Create a new download queue.
     * @param id id of the new queue.
     */
    void createNewQueue(int id);

    /**
     * Remove a queue. Uncompleted files will be deleted.
     * @param id id of the queue
     */
    void removeQueue(int id);

    /**
     * Add a file to a download queue. Download id will be assigned automatically.
     * @param url complete url of the file to be downloaded.
     * @param filePath path to where the file should save on local storage.
     * @param queueId id of the queue which new download will added to it.
     * @param customHeaders custom headers for using in download requesst.
     *                      pass <code>null</code> if no custom headers needed.
     * @return the assigned download id.
     */
    int addToQueue(String url, String filePath, int queueId, Map<String, String> customHeaders);

    /**
     * Remove a file from a download queue. Uncompleted files will be deleted.
     * @param queueId id of the queue.
     * @param downloadId id of the file.
     */
    void removeFromQueue(int queueId, int downloadId);

    /**
     * Start a queue.
     * @param id queue id.
     */
    void startQueue(int id);

    /**
     * Stop a queue.
     * @param id queue id.
     */
    void stopQueue(int id);

    /**
     * Return all downloads in a queue.
     * @param queueId id of the queue
     * @param result callback to notify the caller when the result is ready.
     */
    void getQueueDownloads(int queueId, Result<List<DownloadFile>> result);

    /**
     * Check if a queue is stopped or not.
     * @param id id of the queue.
     * @param result callback to notify the caller when the result is ready.
     */
    void isQueueStopped(int id, Result<Boolean> result);

    /**
     * Close the downloader and release resources.
     */
    void close();

    /**
     * Attaches a status listener to a download manager.
     * @param listener the listener to be attached.
     */
    void setDownloadStatusListener(IDownloadStatusListener listener);

    /**
     * Listener to report the different statuses and changes of the downloads.
     */
    interface IDownloadStatusListener {

        /**
         * Called to report that the download process has started for a file.
         * @param downloadFile {@link DownloadFile} object of the download which just started.
         */
        void onStarted(DownloadFile downloadFile);

        /**
         * Called when a download is cancelled.
         * @param downloadFile {@link DownloadFile} object of the download which just canceled.
         */
        void onCanceled(DownloadFile downloadFile);

        /**
         * Called when a download is un-paused and started to download again.
         * @param downloadFile {@link DownloadFile} object of the download which just resumed.
         */
        void onResumed(DownloadFile downloadFile);

        /**
         * Called when a download is paused.
         * @param downloadFile {@link DownloadFile} object of the download which just paused.
         */
        void onPaused(DownloadFile downloadFile);

        /**
         * Called several times to report the progress of a download when downloading.
         * @param downloadFile {@link DownloadFile} object of the download which its progress just updated.
         * @param etaInMilliSeconds Estimated time remaining in milliseconds for the download to complete.
         * @param downloadedBytesPerSecond Average downloaded bytes per second.
         */
        void onProgress(DownloadFile downloadFile, long etaInMilliSeconds, long downloadedBytesPerSecond);

        /**
         * Called when an error occurs when downloading a download.
         * @param downloadFile {@link DownloadFile} object of the download which just faced an error.
         * @param error error that occurred.
         */
        void onError(DownloadFile downloadFile, Throwable error);

        /**
         * Called when an error occurs when downloading a download.
         * @param queueId id of the queue in which error occurred.
         *                it can be -1 which means unknown.
         * @param downloadId id of the download file in which error occurred.
         *                   it can be -1 which means unknown.
         * @param error error that occurred.
         */
        void onError(int queueId, int downloadId, Throwable error);

        /**
         * Called when a download completes.
         * @param downloadFile {@link DownloadFile} object of the download which just completed.
         */
        void onCompleted(DownloadFile downloadFile);
    }

    interface Result<T> {
        void onReady(T result);
    }
}
