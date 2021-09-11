package org.onebillion.onecourse.core.manager.asset.download;

public class DownloadFile {
    
    /**
     * Download id of the file.
     */
    private int id;

    /**
     * Complete url of the file.
     */
    private String url;

    /**
     * Path of the file on local storage.
     */
    private String filePath;

    /**
     * Id of the queue which file is in it.
     */
    private int queueId;

    /**
     * Downloaded file size in bytes.
     */
    private long downloadedFileSize;

    /**
     * Total file size in bytes.
     */
    private long totalFileSize;

    /**
     * The current status of a download.
     */
    private Status status;

    public DownloadFile(int id, String url, String filePath, int queueId, long downloadedFileSize,
                        long totalFileSize, Status status) {
        this.id = id;
        this.url = url;
        this.filePath = filePath;
        this.queueId = queueId;
        this.downloadedFileSize = downloadedFileSize;
        this.totalFileSize = totalFileSize;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public int getQueueId() {
        return queueId;
    }

    public void setQueueId(int queueId) {
        this.queueId = queueId;
    }

    public long getDownloadedFileSize() {
        return downloadedFileSize;
    }

    public void setDownloadedFileSize(long downloadedFileSize) {
        this.downloadedFileSize = downloadedFileSize;
    }

    public long getTotalFileSize() {
        return totalFileSize;
    }

    public void setTotalFileSize(long totalFileSize) {
        this.totalFileSize = totalFileSize;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    enum Status {
        NONE, QUEUED, DOWNLOADING, PAUSED, COMPLETED, CANCELLED, FAILED, REMOVED, DELETED, ADDED
    }
}
