package org.danakapp.danak.core.asset.legacy.dbstorage.infrastructor;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import org.danakapp.danak.core.asset.legacy.dbstorage.repositories.AssetBundleRepository;
import org.danakapp.danak.core.asset.legacy.dbstorage.repositories.AssetItemRepository;

/**
 * The AssetDb class is a final class that extends the SQLiteOpenHelper class.
 * It is responsible for managing the asset database.
 */
public final class AssetDb extends SQLiteOpenHelper {
    public final static String dbName = "savadd_assets.db";

    /**
     * The AssetDb class is a class that extends the SQLiteOpenHelper class.
     * It is responsible for managing the asset database.
     *
     * @param context The context of the application.
     */
    public AssetDb(@Nullable Context context) {
        super(context, dbName, null, 1);
    }

    /**
     * This method is called when the database is created for the first time.
     * It creates the necessary tables in the database.
     *
     * @param db The database instance.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        // create tables
        db.execSQL(AssetBundleRepository.getCreateTableScript());
        db.execSQL(AssetItemRepository.getCreateTableScript());
    }

    /**
     * This method is called when the database needs to be upgraded.
     *
     * @param db         The database instance.
     * @param oldVersion The old version of the database.
     * @param newVersion The new version of the database.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }
}
