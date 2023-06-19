package org.danakapp.danak.core.asset.legacy.dbstorage.repositories;

public class AssetItemRepository {
    public final static String table = "asset_item";

    public static String getCreateTableScript() {
        return "create table if not exists " + table + " ( "
                + "version integer not null, "
                + "type text not null, "
                + "file text not null, "
                + "done integer not null, "
                + "primary key (version, type, file)"
                + " )";
    }
}
