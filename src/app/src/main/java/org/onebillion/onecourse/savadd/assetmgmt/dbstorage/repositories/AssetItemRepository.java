package org.onebillion.onecourse.savadd.assetmgmt.dbstorage.repositories;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import org.onebillion.onecourse.savadd.assetmgmt.dbstorage.entities.AssetItem;
import org.onebillion.onecourse.savadd.assetmgmt.dbstorage.infrastructor.SqliteHelper;
import org.onebillion.onecourse.savadd.extensions.ListExtensions;

import java.util.List;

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

    public int getAllCount(SQLiteDatabase db, int version) {
        String columns = TextUtils.join(", ", new String[]{
                "count(*) as cnt"
        });
        String[] args = new String[]{
                Integer.toString(version)
        };
        String query = "select " + columns + " from " + table + " where version=?";
        List<Integer> items = SqliteHelper.select(db, query,args, cursor -> {
            return cursor.getInt(0);
        });
        return ListExtensions.firstOrDefault(items, null);
    }

    public List<AssetItem> get(SQLiteDatabase db, int version, boolean done) {
        String columns = TextUtils.join(", ", new String[]{
                "version", "type", "file", "done"
        });
        String[] args = new String[]{
                Integer.toString(version),
                Integer.toString(done ? 1 : 0)
        };
        String query = "select " + columns + " from " + table + " where version=? and done=?";
        List<AssetItem> res = SqliteHelper.select(db, query, args, cursor -> {
            return new AssetItem()
                    .setVersion(cursor.getInt(0))
                    .setType(cursor.getString(1))
                    .setFile(cursor.getString(2))
                    .setDone(cursor.getInt(3));
        });
        return res;
    }

    public boolean insert(SQLiteDatabase db, int version, String type, String file) {
        ContentValues v = new ContentValues();
        v.put("version", version);
        v.put("type", type);
        v.put("file", file);
        v.put("done", 0);
        long x = db.insert(table, null, v);
        return x > 0;
    }

    public boolean setDone(SQLiteDatabase db, int version, String type, String file, boolean done) {
        ContentValues v = new ContentValues();
        v.put("done", done ? 1 : 0);
        int x = db.update(table, v, "version=? and type=? and file=?", new String[]{
                Integer.toString(version),
                type,
                file
        });
        return x > 0;
    }

    public int removeAllOlderThan(SQLiteDatabase db, int version) {
        return db.delete(table, "version<?", new String[]{
                Integer.toString(version)
        });
    }
}
