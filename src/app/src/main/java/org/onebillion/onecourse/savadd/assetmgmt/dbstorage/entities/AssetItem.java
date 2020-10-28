package org.onebillion.onecourse.savadd.assetmgmt.dbstorage.entities;

public class AssetItem {

    private int version;
    /**
     * remove or download values
     */
    private String type;
    private String file;
    private boolean done;

    public int getVersion() {
        return version;
    }

    public AssetItem setVersion(int version) {
        this.version = version;
        return this;
    }

    public String getType() {
        return type;
    }

    /**
     *
     * @param type: remove or download
     * @return
     */
    public AssetItem setType(String type) {
        this.type = type;
        return this;
    }

    public String getFile() {
        return file;
    }

    public AssetItem setFile(String file) {
        this.file = file;
        return this;
    }

    public boolean getDone() {
        return done;
    }

    public AssetItem setDone(int done) {
        this.done = done != 0;
        return this;
    }

    public AssetItem setDone(boolean done) {
        this.done = done;
        return this;
    }
}
