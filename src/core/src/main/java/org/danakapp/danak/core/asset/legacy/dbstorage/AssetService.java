package org.danakapp.danak.core.asset.legacy.dbstorage;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import org.danakapp.danak.core.asset.legacy.dbstorage.repositories.AssetBundleRepository;
import org.danakapp.danak.core.asset.legacy.dbstorage.entities.AssetBundle;
import org.danakapp.danak.core.asset.legacy.dbstorage.infrastructor.AssetDb;

import javax.annotation.Nullable;

/**
 * The AssetService class is responsible for managing assets and asset bundles.
 */
public class AssetService {
    private final Context context;
    private final AssetBundleRepository bundleRepository;

    /**
     * Constructs a new AssetService instance with the specified context.
     *
     * @param context The application context.
     */
    public AssetService(Context context) {
        this.context = context;
        bundleRepository = new AssetBundleRepository();
    }

    /**
     * Retrieves the last asset bundle from the database.
     *
     * @return The last asset bundle, or null if no bundle is found.
     */
    public @Nullable AssetBundle getLastBundle() {
        try (AssetDb conn = new AssetDb(context)) {
            SQLiteDatabase db = conn.getReadableDatabase();
            return bundleRepository.getLast(db);
        }
    }
}
