package org.onebillion.onecourse.savadd.extensions;

import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;

public final class InputStreamExtensions {
    public static String toString(InputStream stream, boolean closeStream) {
        StringWriter sw = new StringWriter();
        try {
            IOUtils.copy(stream, sw, "UTF-8");
            String res = sw.toString();
            if (closeStream){
                try {
                    stream.close();
                } catch (Exception e) {
                }
            }
            try {
                sw.close();
            } catch (Exception e) {
            }
            return res;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
