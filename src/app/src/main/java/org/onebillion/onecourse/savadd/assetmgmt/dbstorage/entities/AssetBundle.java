package org.onebillion.onecourse.savadd.assetmgmt.dbstorage.entities;

public class AssetBundle {
    private int version;

    public int getVersion() {
        return version;
    }

    public AssetBundle setVersion(int version) {
        this.version = version;
        return this;
    }
}
