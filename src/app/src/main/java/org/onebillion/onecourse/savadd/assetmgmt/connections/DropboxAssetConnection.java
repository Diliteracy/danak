package org.onebillion.onecourse.savadd.assetmgmt.connections;

import com.dropbox.core.DbxException;
import com.dropbox.core.DbxRequestConfig;
import com.dropbox.core.v2.DbxClientV2;
import com.dropbox.core.v2.files.DownloadBuilder;
import com.dropbox.core.v2.files.FileMetadata;

public class DropboxAssetConnection implements IAssetConnection {
    private final DbxClientV2 client;

    public DropboxAssetConnection(String accessToken) {
        client = new DbxClientV2(new DbxRequestConfig("DropboxAssetDownloader"), accessToken);
    }

    private String getFileUrl(String filePath) {
        return filePath.startsWith("/") ? filePath : "/" + filePath;
    }

    @Override
    public AssetConnectionResult connect(String filePath) {
        DropboxAssetConnectionResult res = new DropboxAssetConnectionResult();
        res.filePath = filePath;
        FileMetadata file = null;
        try {
            file = (FileMetadata) client.files().getMetadata(getFileUrl(filePath));
        } catch (DbxException e) {
            res.error = "Error while getting file metadata: " + filePath;
            e.printStackTrace();
            return null;
        }
        res.fileSizeBytes = file.getSize();
        DownloadBuilder downloadBuilder = client.files().downloadBuilder(file.getPathLower());
        try {
            res.stream = downloadBuilder.start().getInputStream();
        } catch (DbxException e) {
            res.error = "Error while connecting to: " + filePath;
            e.printStackTrace();
            return null;
        }
        res.downloadBufferLength = 4096;

        return res;
    }

    public static class DropboxAssetConnectionResult extends AssetConnectionResult {
        @Override
        public void disconnect() {
        }
    }
}
