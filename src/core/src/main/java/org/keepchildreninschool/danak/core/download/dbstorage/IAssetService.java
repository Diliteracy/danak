package org.keepchildreninschool.danak.core.download.dbstorage;

import org.keepchildreninschool.danak.core.download.dbstorage.entities.AssetBundle;
import org.keepchildreninschool.danak.core.download.dbstorage.entities.AssetItem;
import org.keepchildreninschool.danak.core.download.types.FluentResult;

import java.util.List;

public interface IAssetService {
    AssetBundle getLastBundle();
    FluentResult<Boolean> setItemsDone(List<AssetItem> items, boolean done);
    FluentResult<Boolean> addBundle(int version, List<AssetItem> items);
    List<AssetItem> getItems(int version, boolean done);
    int getItemsCount(int version);
    void removeVersion(int version);
}
