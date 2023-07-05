package org.danakapp.danak.core.asset.legacy.dbstorage.entities;


/**
 * The AssetBundle class represents an asset bundle.
 *
 * <p>
 * This class provides methods to get and set the version of the asset bundle.
 * </p>
 *
 */
public class AssetBundle {
    private int version;

    /**
     * Returns the version of the asset bundle.
     *
     * @return The version of the asset bundle.
     */
    public int getVersion() {
        return version;
    }

    /**
     * Sets the version of the asset bundle.
     *
     * @param version The version to set.
     * @return The updated AssetBundle object.
     */
    public AssetBundle setVersion(int version) {
        this.version = version;
        return this;
    }
}
