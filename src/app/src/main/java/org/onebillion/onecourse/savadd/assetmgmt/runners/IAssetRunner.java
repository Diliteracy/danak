package org.onebillion.onecourse.savadd.assetmgmt.runners;

import org.onebillion.onecourse.savadd.assetmgmt.dbstorage.entities.AssetItem;
import org.onebillion.onecourse.savadd.types.Runnable2;

import java.io.File;
import java.util.List;

public interface IAssetRunner {
    /**
     * Runs all operations
     * @param items
     * @param assetItemDone this is called when an asset is done
     * @param completed this is called when all asset items are tried out
     */
    void run(List<AssetItem> items, Runnable2<AssetItem> assetItemDone, Runnable2<Boolean> completed);

    void downloadList(File root, String listFileName);
}
