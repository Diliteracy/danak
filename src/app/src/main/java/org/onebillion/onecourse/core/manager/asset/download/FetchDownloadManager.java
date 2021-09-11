package org.onebillion.onecourse.core.manager.asset.download;

import com.tonyodev.fetch2.Download;
import com.tonyodev.fetch2.Error;
import com.tonyodev.fetch2.FetchConfiguration;
import com.tonyodev.fetch2.FetchListener;
import com.tonyodev.fetch2.Request;
import com.tonyodev.fetch2.Status;
import com.tonyodev.fetch2core.DownloadBlock;
import com.tonyodev.fetch2rx.RxFetch;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import io.reactivex.Observable;
import io.reactivex.disposables.CompositeDisposable;

public class FetchDownloadManager implements IDownloadManager {
    private final RxFetch fetch;
    private final CompositeDisposable compositeDisposable = new CompositeDisposable();
    private IDownloadStatusListener statusListener;

    public FetchDownloadManager(FetchConfiguration configuration) {
        this.fetch = RxFetch.Impl.getRxInstance(configuration);
    }

    @Override
    public int start(String url, String filePath, Map<String, String> customHeaders) {
        // create request
        Request request = new Request(url, filePath);
        request.setGroupId(SINGLE_DOWNLOADS);
        if (customHeaders != null) {
            for (Map.Entry<String, String> entry : customHeaders.entrySet())
                request.addHeader(entry.getKey(), entry.getValue());
        }

        // enqueue file for download
        compositeDisposable.add(fetch.enqueue(request).asFlowable().subscribe(
                request1 -> {

                },
                throwable ->
                        statusListener.onError(request.getGroupId(), request.getId(), throwable)));

        return request.getId();
    }

    @Override
    public void cancel(int id) {
        compositeDisposable.add(fetch.getDownload(id).asFlowable().subscribe(download -> {
            if (!Objects.requireNonNull(download).getStatus().equals(Status.COMPLETED)) {
                Observable.concat(fetch.cancel(id).asObservable(),
                        fetch.delete(id).asObservable()).subscribe();
            }
        }, throwable -> statusListener.onError(SINGLE_DOWNLOADS, id, throwable)));
    }

    @Override
    public void resume(int id) {
        compositeDisposable.add(fetch.resume(id).asFlowable().subscribe(
                download -> {
                },
                throwable ->
                        statusListener.onError(SINGLE_DOWNLOADS, id, throwable)));
    }

    @Override
    public void pause(int id) {
        compositeDisposable.add(fetch.pause(id).asFlowable().subscribe(
                download -> {
                },
                throwable ->
                        statusListener.onError(SINGLE_DOWNLOADS, id, throwable)));
    }

    @Override
    public void getDownload(int id, Result<DownloadFile> result) {
        compositeDisposable.add(
                fetch.getDownload(id).asObservable()
                        .map(this::toDownloadFile)
                        .subscribe(result::onReady)
        );
    }

    @Override
    public void createNewQueue(int id) {

    }

    @Override
    public void removeQueue(int id) {
        compositeDisposable.add(
                Observable.concat(
                        fetch.getDownloadsInGroup(id).asObservable()
                                .flatMapIterable(downloads -> downloads)
                                .filter(download -> !download.getStatus().equals(Status.COMPLETED))
                                .map(download -> fetch.delete(
                                        download.getId()).asObservable().subscribe()),
                        fetch.cancelGroup(id).asObservable(),
                        fetch.removeGroup(id).asObservable()
                ).subscribe(o -> {

                }, throwable -> statusListener.onError(id, -1, throwable)));
    }

    @Override
    public int addToQueue(
            String url, String filePath, int queueId,
            Map<String, String> customHeaders
    ) {
        Request request = new Request(url, filePath);
        request.setGroupId(queueId);
        request.setDownloadOnEnqueue(false);
        if (customHeaders != null) {
            for (Map.Entry<String, String> entry : customHeaders.entrySet())
                request.addHeader(entry.getKey(), entry.getValue());
        }

        compositeDisposable.add(fetch.enqueue(request).asFlowable().subscribe(
                request1 -> {
                },
                throwable ->
                        statusListener.onError(request.getGroupId(), request.getId(), throwable)));

        return request.getId();
    }

    @Override
    public void removeFromQueue(int queueId, int downloadId) {
        compositeDisposable.add(fetch.getDownload(downloadId).asFlowable().subscribe(download -> {
            if (!Objects.requireNonNull(download).getStatus().equals(Status.COMPLETED)) {
                Observable.concat(fetch.cancel(downloadId).asObservable(),
                        fetch.delete(downloadId).asObservable()).subscribe();
            } else {
                fetch.remove(downloadId).asFlowable().subscribe();
            }
        }, throwable -> statusListener.onError(queueId, downloadId, throwable)));
    }

    @Override
    public void startQueue(int id) {
        compositeDisposable.add(fetch.resumeGroup(id).asFlowable().subscribe(
                download -> {
                },
                throwable -> statusListener.onError(id, -1, throwable)));
    }

    @Override
    public void stopQueue(int id) {
        compositeDisposable.add(fetch.pauseGroup(id).asFlowable().subscribe(
                download -> {
                },
                throwable -> statusListener.onError(id, -1, throwable)));
    }

    @Override
    public void getQueueDownloads(int queueId, Result<List<DownloadFile>> result) {
        compositeDisposable.add(fetch.getDownloadsInGroup(queueId).asObservable()
                .flatMapIterable(downloads -> downloads)
                .map(this::toDownloadFile)
                .toList()
                .subscribe(result::onReady,
                        throwable -> statusListener.onError(queueId, -1, throwable)));
    }

    @Override
    public void isQueueStopped(int id, Result<Boolean> result) {
        compositeDisposable.add(
                fetch.getDownloadsInGroupWithStatus(id,
                        Arrays.asList(Status.DOWNLOADING, Status.QUEUED))
                        .asObservable()
                        .subscribe(downloads -> {
                            if (downloads.size() > 0)
                                result.onReady(false);
                            else
                                result.onReady(true);
                        })
        );
    }

    @Override
    public void close() {
        compositeDisposable.dispose();
        fetch.close();
    }

    @Override
    public void setDownloadStatusListener(IDownloadStatusListener downloadStatusListener) {
        this.statusListener = downloadStatusListener;
        fetch.addListener(new FetchListener() {
            @Override
            public void onAdded(@NotNull Download download) {
            }

            @Override
            public void onQueued(@NotNull Download download, boolean b) {
            }

            @Override
            public void onWaitingNetwork(@NotNull Download download) {
            }

            @Override
            public void onCompleted(@NotNull Download download) {
                statusListener.onCompleted(toDownloadFile(download));
            }

            @Override
            public void onError(
                    @NotNull Download download, @NotNull Error error,
                    @Nullable Throwable throwable
            ) {
                statusListener.onError(toDownloadFile(download), throwable);
            }

            @Override
            public void onDownloadBlockUpdated(
                    @NotNull Download download,
                    @NotNull DownloadBlock downloadBlock, int i
            ) {
            }

            @Override
            public void onStarted(
                    @NotNull Download download, @NotNull List<?
                    extends DownloadBlock> list, int i
            ) {
                statusListener.onStarted(toDownloadFile(download));
            }

            @Override
            public void onProgress(@NotNull Download download, long l, long l1) {
                statusListener.onProgress(toDownloadFile(download), l, l1);
            }

            @Override
            public void onPaused(@NotNull Download download) {
                statusListener.onPaused(toDownloadFile(download));
            }

            @Override
            public void onResumed(@NotNull Download download) {
                statusListener.onResumed(toDownloadFile(download));
            }

            @Override
            public void onCancelled(@NotNull Download download) {
                statusListener.onCanceled(toDownloadFile(download));
            }

            @Override
            public void onRemoved(@NotNull Download download) {
            }

            @Override
            public void onDeleted(@NotNull Download download) {
            }
        });
    }

    private DownloadFile toDownloadFile(Download download) {
        return new DownloadFile(download.getId(), download.getUrl(), download.getFile(),
                download.getGroup(), download.getDownloaded(), download.getTotal(),
                DownloadFile.Status.values()[download.getStatus().ordinal()]);
    }
}
