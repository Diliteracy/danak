package org.danakapp.danak.core.asset.legacy.dbstorage;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import org.danakapp.danak.core.asset.legacy.dbstorage.repositories.AssetBundleRepository;
import org.danakapp.danak.core.asset.legacy.dbstorage.entities.AssetBundle;
import org.danakapp.danak.core.asset.legacy.dbstorage.infrastructor.AssetDb;

import javax.annotation.Nullable;

public class AssetService {
    private final Context context;
    private final AssetBundleRepository bundleRepository;

    public AssetService(Context context) {
        this.context = context;
        bundleRepository = new AssetBundleRepository();
    }

    public @Nullable AssetBundle getLastBundle() {
        try (AssetDb conn = new AssetDb(context)) {
            SQLiteDatabase db = conn.getReadableDatabase();
            return bundleRepository.getLast(db);
        }
    }
}
