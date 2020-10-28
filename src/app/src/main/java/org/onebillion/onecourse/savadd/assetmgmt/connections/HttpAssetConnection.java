package org.onebillion.onecourse.savadd.assetmgmt.connections;

import org.onebillion.onecourse.savadd.extensions.HttpURLConnectionExtensions;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

public class HttpAssetConnection implements IAssetConnection {
    private final String server;

    public HttpAssetConnection(String server) {
        this.server = server;
    }

    private String getFileUrl(String filePath) {
        String file = filePath.startsWith("/") ? filePath.substring(1) : filePath;
        String s = server.endsWith("/") ? server : server + "/";
        return s + file;
    }

    @Override
    public AssetConnectionResult connect(String filePath) {
        HttpAssetConnectionResult res = new HttpAssetConnectionResult();
        try {
            res.connect(filePath);
        } catch (Exception e) {
            return null;
        }
        return res;
    }

    public class HttpAssetConnectionResult extends AssetConnectionResult {
        private HttpURLConnection connection;

        public void connect(String filePath) throws IOException {
            this.filePath = filePath;
            String fileUrl = getFileUrl(filePath);
            URL url = new URL(fileUrl);
            connection = (HttpURLConnection) url.openConnection();
            connection.connect();
            // expect HTTP 200 OK, so we don't mistakenly save error report instead of the file
            if (!((connection.getResponseCode() == HttpURLConnection.HTTP_OK) ||
                    (connection.getResponseCode() == HttpURLConnection.HTTP_PARTIAL))) {
                error = "Server returned HTTP " + connection.getResponseCode() + " " + connection.getResponseMessage();
                return;
            }
            // extract file length
            List<String> contentLengthHeader = HttpURLConnectionExtensions
                    .getHeaderValues(connection, "content-length");
            fileSizeBytes = 0;
            if (contentLengthHeader != null && contentLengthHeader.size() > 0) {
                try {
                    fileSizeBytes = Long.parseLong(contentLengthHeader.get(0));
                } catch (Exception e) {
                }
            }

            stream = connection.getInputStream();
            downloadBufferLength = 8192;
        }

        @Override
        public void disconnect() {
            if (connection != null)
                connection.disconnect();
        }
    }
}
