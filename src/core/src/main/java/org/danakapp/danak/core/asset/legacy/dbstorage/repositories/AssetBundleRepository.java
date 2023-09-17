package org.danakapp.danak.core.asset.legacy.dbstorage.repositories;

import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import org.danakapp.danak.core.asset.legacy.dbstorage.infrastructor.SqliteHelper;
import org.danakapp.danak.core.asset.legacy.extensions.ListExtensions;
import org.danakapp.danak.core.asset.legacy.dbstorage.entities.AssetBundle;

import java.util.List;

public class AssetBundleRepository {
    public static final String table = "asset_bundle";

    public static String getCreateTableScript() {
        return "create table if not exists " + table + " ( "
                + "version integer primary key"
                + " )";
    }

    public AssetBundle getLast(SQLiteDatabase db) {
        String columns = TextUtils.join(", ", new String[]{
                "version"
        });
        String query = "select " + columns + " from " + table + " order by version desc limit 1";
        List<AssetBundle> items = SqliteHelper.select(db, query, null, cursor -> {
            return new AssetBundle()
                    .setVersion(cursor.getInt(0));
        });
        AssetBundle res = ListExtensions.firstOrDefault(items, null);
        return res;
    }
}
