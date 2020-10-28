package org.onebillion.onecourse.savadd.extensions;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

public final class URLExtensions {
    public static String download(URL url, String method) {
        try {
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod(method);
            return HttpURLConnectionExtensions.download(connection, true);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
