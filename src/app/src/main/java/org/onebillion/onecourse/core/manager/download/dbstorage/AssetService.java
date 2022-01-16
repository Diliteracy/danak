package org.onebillion.onecourse.core.manager.download.dbstorage;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import org.onebillion.onecourse.core.manager.download.dbstorage.entities.AssetBundle;
import org.onebillion.onecourse.core.manager.download.dbstorage.entities.AssetItem;
import org.onebillion.onecourse.core.manager.download.dbstorage.infrastructor.AssetDb;
import org.onebillion.onecourse.core.manager.download.dbstorage.infrastructor.SqliteHelper;
import org.onebillion.onecourse.core.manager.download.dbstorage.repositories.AssetBundleRepository;
import org.onebillion.onecourse.core.manager.download.dbstorage.repositories.AssetItemRepository;
import org.onebillion.onecourse.core.manager.download.types.FluentResult;

import java.util.List;

public class AssetService implements IAssetService {
    private final Context context;
    private final AssetBundleRepository bundleRepository;
    private final AssetItemRepository itemRepository;

    public AssetService(Context context) {
        this.context = context;
        bundleRepository = new AssetBundleRepository();
        itemRepository = new AssetItemRepository();
    }

    @Override
    public AssetBundle getLastBundle() {
        try (AssetDb conn = new AssetDb(context)) {
            SQLiteDatabase db = conn.getReadableDatabase();
            return bundleRepository.getLast(db);
        }
    }

    @Override
    public FluentResult<Boolean> setItemsDone(List<AssetItem> items, boolean done) {
        try (AssetDb conn = new AssetDb(context)) {
            SQLiteDatabase db = conn.getWritableDatabase();
            return SqliteHelper.withTransaction(db, () -> {
                FluentResult<Boolean> res = new FluentResult<>();
                if (items != null) {
                    for (int i = 0; i < items.size(); i++) {
                        AssetItem ar = items.get(i);
                        boolean flag = itemRepository
                                .setDone(db, ar.getVersion(), ar.getType(), ar.getFile(), done);
                        if (!flag) {
                            return res.addError("خطا در ثبت اطلاعات فایل ها");
                        }
                    }
                }
                return res;
            });
        }
    }

    @Override
    public FluentResult<Boolean> addBundle(int version, List<AssetItem> items) {
        try (AssetDb conn = new AssetDb(context)) {
            SQLiteDatabase db = conn.getWritableDatabase();
            return SqliteHelper.withTransaction(db, () -> {
                FluentResult<Boolean> res = new FluentResult<>();
                // remove previous bundles and their items
                bundleRepository.removeAllOlderThan(db, version);
                itemRepository.removeAllOlderThan(db, version);

                // add bundle and its items
                boolean flag = bundleRepository.insert(db, version);
                if (!flag) {
                    return res.addError("خطا در ثبت اطلاعات باندل");
                }
                if (items != null) {
                    for (int i = 0; i < items.size(); i++) {
                        AssetItem ar = items.get(i);
                        flag = itemRepository.insert(db, ar.getVersion(), ar.getType(), ar.getFile());
                        if (!flag) {
                            return res.addError("خطا در ثبت اطلاعات فایل ها");
                        }
                    }
                }
                return res;
            });
        }
    }

    @Override
    public List<AssetItem> getItems(int version, boolean done) {
        try (AssetDb conn = new AssetDb(context)) {
            SQLiteDatabase db = conn.getReadableDatabase();
            return itemRepository.get(db, version, done);
        }
    }

    @Override
    public int getItemsCount(int version) {
        try (AssetDb conn = new AssetDb(context)) {
            SQLiteDatabase db = conn.getReadableDatabase();
            return itemRepository.getAllCount(db, version);
        }
    }

    @Override
    public void removeVersion(int version) {
        try (AssetDb conn = new AssetDb(context)) {
            SQLiteDatabase db = conn.getWritableDatabase();
            SqliteHelper.withTransaction(db, () -> {
                FluentResult<Boolean> res = new FluentResult<>();
                bundleRepository.removeAllOlderThan(db, version + 1);
                itemRepository.removeAllOlderThan(db, version + 1);
                return res;
            });
        }
    }
}
