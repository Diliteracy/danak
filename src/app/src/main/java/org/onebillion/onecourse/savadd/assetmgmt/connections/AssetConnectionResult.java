package org.onebillion.onecourse.savadd.assetmgmt.connections;

import java.io.InputStream;

public abstract class AssetConnectionResult {
    public String filePath;
    public InputStream stream;
    public long fileSizeBytes;
    public String error;
    public int downloadBufferLength;
    public abstract void disconnect();
}
