package org.onebillion.onecourse.savadd.assetmgmt.dbstorage.repositories;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import org.onebillion.onecourse.savadd.assetmgmt.dbstorage.entities.AssetBundle;
import org.onebillion.onecourse.savadd.assetmgmt.dbstorage.infrastructor.SqliteHelper;
import org.onebillion.onecourse.savadd.extensions.ListExtensions;

import java.util.List;

public class AssetBundleRepository {
    public static final String table = "asset_bundle";

    public static String getCreateTableScript() {
        return "create table if not exists " + table + " ( "
                + "version integer primary key"
                + " )";
    }

    public boolean insert(SQLiteDatabase db, int version) {
        ContentValues v = new ContentValues();
        v.put("version", version);
        long x = db.insert(table, null, v);
        return x > 0;
    }

    public int removeAllOlderThan(SQLiteDatabase db, int version) {
        return db.delete(table, "version<?", new String[]{
                Integer.toString(version)
        });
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
