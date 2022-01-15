package org.onebillion.onecourse.core.manager.download;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Handler;
import android.text.TextUtils;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.FragmentManager;

import org.onebillion.onecourse.core.cache.PreferencesManager;
import org.onebillion.onecourse.core.manager.download.runners.OfflineAssetRunner;
import org.onebillion.onecourse.mainui.activity.MainActivity;
import org.onebillion.onecourse.core.manager.download.connections.AssetConnectionFactory;
import org.onebillion.onecourse.core.manager.download.connections.IAssetConnection;
import org.onebillion.onecourse.core.manager.download.dbstorage.AssetService;
import org.onebillion.onecourse.core.manager.download.dbstorage.IAssetService;
import org.onebillion.onecourse.core.manager.download.dbstorage.entities.AssetBundle;
import org.onebillion.onecourse.core.manager.download.dbstorage.entities.AssetItem;
import org.onebillion.onecourse.core.manager.download.helpers.ServerFilesHelper;
import org.onebillion.onecourse.core.manager.download.runners.DefaultAssetRunner;
import org.onebillion.onecourse.core.manager.download.runners.IAssetRunner;
import org.onebillion.onecourse.core.manager.download.storage.AssetStorage;
import org.onebillion.onecourse.core.manager.download.storage.IAssetStorage;
import org.onebillion.onecourse.core.manager.download.ui.DownloadDialog;
import org.onebillion.onecourse.core.manager.download.ui.IDownloadUI;
import org.onebillion.onecourse.core.manager.download.types.FluentResult;
import org.onebillion.onecourse.core.manager.download.types.Runnable2;
import org.onebillion.onecourse.core.manager.download.concurrency.Asyncer;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;

import static android.content.Context.MODE_PRIVATE;

public class AssetManager implements IAssetManager {
    private static final int DOWNLOAD_RETRY = 2;

    private final Context context;
    private Asyncer asyncer;
    private final int versionCode;
    private final FragmentManager fragmentManager;

    private final boolean needToDownload;
    private final File assetsRoot;

    private IDownloadUI ui;
    private Runnable done;

    private final IAssetService service;
    private final IAssetConnection connection;
    private IAssetRunner runner;

    private int totalItems;
    private int doneItems;
    private boolean alreadyAskedAboutOfflineInstallation = false;

    /**
     * @param context
     * @param threadHandler
     * @param server
     * @param versionCode
     * @param assetsType:   none, download, bundled
     */
    public AssetManager(Context context, Handler threadHandler, ExecutorService executor, String server,
                        int versionCode, String assetsType, FragmentManager fragmentManager) throws Exception {
        this.context = context;
        this.fragmentManager = fragmentManager;
        this.versionCode = versionCode;
        asyncer = new Asyncer(executor, threadHandler);
        needToDownload = assetsType.equalsIgnoreCase("download");
        service = new AssetService(context);
        File root = context.getFilesDir();
        assetsRoot = new File(root, "assets");
        if (assetsRoot.exists() == false) {
            assetsRoot.mkdir();
        }
        if (needToDownload) {
            File tempRoot = new File(root, "zip_files");
            if (tempRoot.exists()) {
                try {
                    deleteRecursive(tempRoot);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            tempRoot.mkdir();

            AssetConnectionFactory assetConnectionFactory = new AssetConnectionFactory(context, server);
            connection = assetConnectionFactory.create();
            IAssetStorage storage = new AssetStorage(assetsRoot, tempRoot);
            runner = new DefaultAssetRunner(DOWNLOAD_RETRY, connection, storage, asyncer);
        } else {
            server = null;
            connection = null;
            runner = null;
        }

        ui = DownloadDialog.newInstance();
    }

    private static void deleteRecursive(File fileOrDirectory) {
        if (fileOrDirectory.isDirectory())
            for (File child : fileOrDirectory.listFiles())
                deleteRecursive(child);

        try {
            fileOrDirectory.delete();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public AssetFileDescriptor getAssetFileDescriptor(String path) throws FileNotFoundException {
        File file = new File(assetsRoot, path);
        if (file.exists()) {
            Uri uri = Uri.fromFile(file);
            AssetFileDescriptor fd = context.getContentResolver().openAssetFileDescriptor(uri, "r");
            return fd;
        }
        return null;
    }

    @Override
    public InputStream getInputStream(String path) throws IOException {
        File file = new File(assetsRoot, path);
        if (file.exists()) {
            return new FileInputStream(file);
        }
        return null;
    }

    private void updateDialog(String message, int messageColor, int progressPercentage, String progress,
                              Runnable retryCallback, boolean showGif) {
        asyncer.onThread(() -> {
            if (message == null) {
                ui.setMessage("", Color.BLACK).hideMessage();
            } else {
                ui.setMessage(message, messageColor).showMessage();
            }
            if (progressPercentage < 0) {
                ui.setProgress(0, "-/-").setIndeterminateProgress(true);
            } else {
                ui.setIndeterminateProgress(false).setProgress(progressPercentage, progress);
            }
            if (retryCallback == null) {
                ui.setRetryListener(null).hideRetryButton();
            } else {
                ui.setRetryListener(retryCallback).showRetryButton();
            }
            if (showGif) {
                ui.showGif();
            } else {
                ui.hideGif();
            }
        });
    }

    private void updateDialogProgress(int percentage) {
        String message = runner instanceof DefaultAssetRunner ? "در حال دانلود فایل ها..." : "در حال نصب فایل ها...";
        asyncer.onThread(() -> ui.setRetryListener(null)
                .hideRetryButton()
                .setIndeterminateProgress(false)
                .setProgress(percentage, doneItems + "/" + totalItems)
                .setMessage(message, Color.BLACK)
                .showMessage()
                .showGif());
    }

    @Override
    public void run(Runnable done) {
        this.done = done;
        if (!needToDownload) {
            done.run();
            return;
        }

        try {
            // show dialog
            DownloadDialog.show(ui, fragmentManager);

            // start checking assets
            start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void start() {
        // hide retry button
        updateDialog("در حال ارزیابی فایل های برنامه...", Color.BLACK, -1, null,
                null, true);

        Runnable2<List<String>> onError = errors -> {
            // show errors
            updateDialog(TextUtils.join("\n", errors), Color.RED, -1, null,
                    this::start, false);
        };

        File externalBatchFolder = new File(context.getExternalFilesDir(null),
                "batch-" + versionCode);

        List<AssetItem> undoneItems = service.getItems(versionCode, false);
        AssetBundle lastBundle = service.getLastBundle();

        boolean isBatchFolderExists = externalBatchFolder.exists();
        boolean isBatchFolderNeeded = lastBundle == null // first time installing the app
                || lastBundle.getVersion() < versionCode // updating
                || (lastBundle.getVersion() == versionCode && undoneItems.size() > 0); // install started before, but it didn't finish
        if (!alreadyAskedAboutOfflineInstallation
                && isBatchFolderExists
                && isBatchFolderNeeded) {
            alreadyAskedAboutOfflineInstallation = true;
            ui.close();
            new AlertDialog.Builder(context)
                    .setCancelable(false)
                    .setMessage(String.format("پوشه‌ی batch-%s در حافظه‌ی دستگاه یافت شد.", versionCode))
                    .setNeutralButton("نصب آنلاین", (dialog, which) -> {
                        DownloadDialog.show(ui, fragmentManager);
                        start();
                    })
                    .setPositiveButton("نصب آفلاین", (dialog, which) -> {
                        DownloadDialog.show(ui, fragmentManager);
                        File manifestFilePath =
                                new File(externalBatchFolder, "manifest.json");
                        FluentResult<List<AssetItem>> itemsResult =
                                ServerFilesHelper.loadManifest(versionCode, manifestFilePath.getAbsolutePath());

                        if (!itemsResult.IsOk()) {
                            onError.run(itemsResult.getErrors());
                            return;
                        }

                        AssetBundle last = service.getLastBundle();
                        if (last == null || last.getVersion() < versionCode) {
                            // add to database
                            AssetBundle assetBundle = new AssetBundle().setVersion(versionCode);
                            List<AssetItem> items = itemsResult.getValue();
                            FluentResult<Boolean> addResult = service.addBundle(
                                    assetBundle.getVersion(), items);
                            if (!addResult.IsOk()) {
                                onError.run(addResult.getErrors());
                                return;
                            }

                            // delete everything from internal storage
                            deleteRecursive(assetsRoot);
                        }

                        // initialize offline asset runner
                        File root = context.getFilesDir();
                        File tempRoot = new File(root, "zip_files");
                        if (tempRoot.exists()) {
                            try {
                                deleteRecursive(tempRoot);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                        tempRoot.mkdir();
                        IAssetStorage storage = new AssetStorage(assetsRoot, tempRoot);
                        runner = new OfflineAssetRunner(DOWNLOAD_RETRY, storage, asyncer,
                                externalBatchFolder.getAbsolutePath()
                                        .substring(0, externalBatchFolder.getAbsolutePath()
                                                .lastIndexOf("/")));

                        checkAssets();
                    })
                    .show();
            return;
        }

        // ensure assets are known
        asyncer.execute(() -> {

            // check last version
            AssetBundle last = service.getLastBundle();

            // if there is no bundle, add it
            if (last == null) {

                // download manifest
                String manifestFilePath = "batch-" + versionCode + "/" + "manifest.json";
                FluentResult<List<AssetItem>> itemsResult =
                        ServerFilesHelper.loadManifest(connection, versionCode, manifestFilePath, DOWNLOAD_RETRY);

                if (!itemsResult.IsOk()) {
                    onError.run(itemsResult.getErrors());
                    return;
                }

                // add to database
                last = new AssetBundle().setVersion(versionCode);
                List<AssetItem> items = itemsResult.getValue();
                FluentResult<Boolean> addResult = service.addBundle(last.getVersion(), items);
                if (!addResult.IsOk()) {
                    onError.run(addResult.getErrors());
                    return;
                }
            }

            // downgrade is not possible
            if (last.getVersion() > versionCode) {
                onError.run(Arrays.asList("قابلیت برگشت به نسخه قبل وجود ندارد"));
                return;
            }

            // upgrade
            if (last.getVersion() < versionCode) {
                // download manifest
                String manifestFilePath = "batch-" + last.getVersion() + "-" + versionCode + "/" + "manifest.json";
                FluentResult<List<AssetItem>> itemsResult =
                        ServerFilesHelper.loadManifest(connection, versionCode, manifestFilePath, DOWNLOAD_RETRY);

                if (!itemsResult.IsOk()) {
                    onError.run(itemsResult.getErrors());
                    return;
                }

                // add to database
                last = new AssetBundle().setVersion(versionCode);
                List<AssetItem> items = itemsResult.getValue();
                FluentResult<Boolean> addResult = service.addBundle(last.getVersion(), items);
                if (!addResult.IsOk()) {
                    onError.run(addResult.getErrors());
                    return;
                }
            }

            checkAssets();
        });
    }

    private void checkAssets() {
        // get items
        totalItems = service.getItemsCount(versionCode);
        List<AssetItem> items = service.getItems(versionCode, false);
        doneItems = totalItems - items.size();

        // update dialog
        updateDialogProgress(0);

        // if there are no operations to be done, then end this
        if (items.size() == 0) {
            // mohammad
            new PreferencesManager(MainActivity.mainActivity)
                    .getUnitExtraDataManager().setShouldUpdateUnitsInDb(false);
            // end
            assetsChecked(true);
            return;
        } else {
            // mohammad
            new PreferencesManager(MainActivity.mainActivity)
                    .getUnitExtraDataManager().setShouldUpdateUnitsInDb(true);
            // end
        }

        runner.run(items, this::assetItemDone, this::assetsChecked, this::updateDialogProgress);
    }

    private void assetItemDone(AssetItem item) {
        // store in database
        service.setItemsDone(Arrays.asList(item), true);

        doneItems++;

        // update dialog
        updateDialogProgress(0);
    }

    private void assetsChecked(boolean success) {
        if (success) {
            // close dialog
            asyncer.onThread(() -> {
                try {
                    ui.close();
                } catch (Exception e) {

                }
            });
            // end manager
            done.run();
        } else {
            updateDialog("خطا هنگام دانلود فایل ها...", Color.RED, -1, null,
                    this::checkAssets, false);
        }
    }
}
