package org.onebillion.onecourse.savadd.assetmgmt.dbstorage.infrastructor;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import org.onebillion.onecourse.savadd.assetmgmt.dbstorage.repositories.AssetBundleRepository;
import org.onebillion.onecourse.savadd.assetmgmt.dbstorage.repositories.AssetItemRepository;

public final class AssetDb extends SQLiteOpenHelper {
    public final static String dbName = "savadd_assets.db";

    public AssetDb(@Nullable Context context) {
        super(context, dbName, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // create tables
        db.execSQL(AssetBundleRepository.getCreateTableScript());
        db.execSQL(AssetItemRepository.getCreateTableScript());
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }
}
