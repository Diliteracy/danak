package org.onebillion.onecourse.core.manager.download.dbstorage;

import org.onebillion.onecourse.core.manager.download.dbstorage.entities.AssetBundle;
import org.onebillion.onecourse.core.manager.download.dbstorage.entities.AssetItem;
import org.onebillion.onecourse.core.manager.download.types.FluentResult;

import java.util.List;

public interface IAssetService {
    AssetBundle getLastBundle();
    FluentResult<Boolean> setItemsDone(List<AssetItem> items, boolean done);
    FluentResult<Boolean> addBundle(int version, List<AssetItem> items);
    List<AssetItem> getItems(int version, boolean done);
    int getItemsCount(int version);
    void removeVersion(int version);
}
