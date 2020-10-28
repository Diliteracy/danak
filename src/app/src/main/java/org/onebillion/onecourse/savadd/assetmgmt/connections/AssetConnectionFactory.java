package org.onebillion.onecourse.savadd.assetmgmt.connections;

import android.content.Context;

/**
 * Saeid Farahi (joker)
 */
public class AssetConnectionFactory {
    private final String server;

    public AssetConnectionFactory(Context context, String server) {
        this.server = server;
    }

    public IAssetConnection create() throws Exception {
        String[] parts = server.split("\\|");
        String type = parts[0];
        String value = parts[1];
        if (type.equalsIgnoreCase("dropbox")) {
            return new DropboxAssetConnection(value);
        } else if (type.equalsIgnoreCase("http")) {
            return new HttpAssetConnection(value);
        } else {
            throw new Exception(type + " not implemented");
        }
    }
}
