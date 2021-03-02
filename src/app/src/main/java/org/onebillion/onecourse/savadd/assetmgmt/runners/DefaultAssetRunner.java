package org.onebillion.onecourse.savadd.assetmgmt.runners;

import org.apache.commons.io.FileUtils;
import org.onebillion.onecourse.savadd.assetmgmt.connections.AssetConnectionResult;
import org.onebillion.onecourse.savadd.assetmgmt.connections.IAssetConnection;
import org.onebillion.onecourse.savadd.assetmgmt.dbstorage.entities.AssetItem;
import org.onebillion.onecourse.savadd.assetmgmt.storage.IAssetStorage;
import org.onebillion.onecourse.savadd.types.FluentResult;
import org.onebillion.onecourse.savadd.types.Runnable2;
import org.onebillion.onecourse.savadd.util.concurrency.Asyncer;

import java.io.File;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class DefaultAssetRunner implements IAssetRunner {
    private final int retryCount;
    private final IAssetConnection connection;
    private final IAssetStorage storage;
    private final Asyncer asyncer;
    private final Queue<Asset> q;
    private Runnable2<AssetItem> itemDone;
    private Runnable2<Boolean> completed;

    public DefaultAssetRunner(int retryCount, IAssetConnection connection, IAssetStorage storage, Asyncer asyncer) {
        this.retryCount = retryCount;
        this.connection = connection;
        this.storage = storage;
        this.asyncer = asyncer;
        q = new LinkedList<>();
    }

    @Override
    public void run(List<AssetItem> items, Runnable2<AssetItem> assetItemDone, Runnable2<Boolean> completed) {
        // add items to queue
        q.clear();
        for (AssetItem item : items) {
            q.add(new Asset(item));
        }

        // set callbacks
        itemDone = assetItemDone;
        this.completed = completed;

        // run each item one by one
        asyncer.execute(this::runNext);
    }

    public void downloadList(File root, String listFileName) {
        // connect to file on server
        String fileUrl = "/" + listFileName;
        AssetConnectionResult connectionResult = connection.connect(fileUrl);
        if (connectionResult == null || connectionResult.error != null) {

            // there was a problem connecting to server, so add the file again to the queue
//            q.add(x);

        } else {

            // save the file
            try {
                File listFile = new File(root, listFileName);
                FileUtils.copyInputStreamToFile(connectionResult.stream, listFile);
            } catch (IOException e) {
                e.printStackTrace();
            }
//            if (result.IsOk() == false) {
//
//                // there was a problem saving the file, so add the file again to the queue
////                q.add(x);
//
//            } else {
//
//                // raise event
////                asyncer.execute(() -> {
////                    itemDone.run(x.item);
////                });
//
//            }
        }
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
        if (x.item.getType().equals("remove")) {

            // delete the file
            boolean result = storage.delete(x.item.getFile());
            if (!result) {

                // there was a problem when deleting the file, so add the file again to the queue
                q.add(x);

            } else {

                // raise event
                asyncer.execute(() -> {
                    itemDone.run(x.item);
                });

            }

        } else if (x.item.getType().equals("download")) {

            // connect to file on server
            String fileUrl = "/" + x.item.getFile();
            AssetConnectionResult connectionResult = connection.connect(fileUrl);
            if (connectionResult == null || connectionResult.error != null) {

                // there was a problem connecting to server, so add the file again to the queue
                q.add(x);

            } else {

                // save the file
                FluentResult<Boolean> result = storage.save(x.item.getFile(), connectionResult.stream,
                        connectionResult::disconnect);
                if (result.IsOk() == false) {

                    // there was a problem saving the file, so add the file again to the queue
                    q.add(x);

                } else {

                    // raise event
                    asyncer.execute(() -> {
                        itemDone.run(x.item);
                    });

                }
            }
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
