package org.onebillion.onecourse.core.manager.download.runners;

import org.onebillion.onecourse.core.manager.download.concurrency.Asyncer;
import org.onebillion.onecourse.core.manager.download.connections.AssetConnectionResult;
import org.onebillion.onecourse.core.manager.download.connections.IAssetConnection;
import org.onebillion.onecourse.core.manager.download.dbstorage.entities.AssetItem;
import org.onebillion.onecourse.core.manager.download.storage.IAssetStorage;
import org.onebillion.onecourse.core.manager.download.types.FluentResult;
import org.onebillion.onecourse.core.manager.download.types.Runnable2;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class OfflineAssetRunner implements IAssetRunner {
    private final int retryCount;
    private final IAssetStorage storage;
    private final Asyncer asyncer;
    private final Queue<Asset> q;
    private final String assetRoot;
    private Runnable2<AssetItem> itemDone;
    private Runnable2<Boolean> completed;
    private Runnable2<Integer> updateDownloadProgress;

    public OfflineAssetRunner(int retryCount, IAssetStorage storage, Asyncer asyncer, String assetRoot) {
        this.retryCount = retryCount;
        this.storage = storage;
        this.asyncer = asyncer;
        q = new LinkedList<>();
        this.assetRoot = assetRoot;
    }

    @Override
    public void run(List<AssetItem> items, Runnable2<AssetItem> assetItemDone,
                    Runnable2<Boolean> completed,
                    Runnable2<Integer> updateDownloadProgress) {
        // add items to queue
        q.clear();
        for (AssetItem item : items) {
            q.add(new Asset(item));
        }

        // set callbacks
        itemDone = assetItemDone;
        this.completed = completed;
        this.updateDownloadProgress = updateDownloadProgress;

        // run each item one by one
        asyncer.execute(this::runNext);
    }

    private void runNext() {

        // if there are no more items in the queue then all is done
        if (q.size() == 0) {
            asyncer.execute(() -> {
                completed.run(true);
            });
            return;
        }

        // get next item
        Asset x = q.remove();
        x.retried++;

        // if you encounter an item that you have retried enough
        // then something is wrong with the server
        if (x.retried > retryCount) {
            asyncer.execute(() -> {
                completed.run(false);
            });
            return;
        }

        // check item type
        if (x.item.getType().equals("download")) {
            // save the file
            storage.extractZipFile(assetRoot + "/" + x.item.getFile(), updateDownloadProgress, () -> {
                // raise event
                asyncer.execute(() -> {
                    itemDone.run(x.item);
                });
            }, () -> {
                // there was a problem saving the file, so add the file again to the queue
                q.add(x);
            });
        }

        // next item
        asyncer.execute(this::runNext);
    }

    private static class Asset {
        private AssetItem item;
        private int retried;

        private Asset(AssetItem item) {
            this.item = item;
            this.retried = 0;
        }
    }
}
