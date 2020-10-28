package org.onebillion.onecourse.savadd.extensions;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.util.List;
import java.util.Map;

public final class HttpURLConnectionExtensions {
    public static String download(HttpURLConnection connection, boolean closeConnection) {
        try {
            connection.connect();
            if (!((connection.getResponseCode() == HttpURLConnection.HTTP_OK) ||
                    (connection.getResponseCode() == HttpURLConnection.HTTP_PARTIAL))) {
                return null;
            }

            InputStream stream = connection.getInputStream();
            String res = InputStreamExtensions.toString(stream, true);
            if (closeConnection) {
                try {
                    connection.disconnect();
                } catch (Exception e) {
                }
            }
            return res;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static List<String> getHeaderValues(HttpURLConnection connection, String headerName) {
        Map<String, List<String>> headers = connection.getHeaderFields();
        try {
            for (Map.Entry<String, List<String>> item : headers.entrySet()) {
                String key = item.getKey();
                if (key == null) {
                    continue;
                }
                if (key.equalsIgnoreCase("content-length")) {
                    return item.getValue();
                }
            }
        } catch (Exception e) {
        }
        return null;
    }
}
