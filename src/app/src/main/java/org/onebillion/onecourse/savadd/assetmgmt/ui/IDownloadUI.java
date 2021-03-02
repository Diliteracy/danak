package org.onebillion.onecourse.savadd.assetmgmt.ui;

public interface IDownloadUI {
    IDownloadUI setTitle(String title);

    IDownloadUI setRetryListener(Runnable callback);

    IDownloadUI hideRetryButton();

    IDownloadUI showRetryButton();

    IDownloadUI setProgress(int progressPercentage, String progressText);

    IDownloadUI setDanakButtonsVisibility(boolean shouldShow);

    IDownloadUI setFirstDanakOnClickListener(Runnable callback);

    IDownloadUI setSecondDanakOnClickListener(Runnable callback);

    IDownloadUI setThirdDanakOnClickListener(Runnable callback);

    IDownloadUI setIndeterminateProgress(boolean indeterminate);

    IDownloadUI setMessage(String message, int color);

    IDownloadUI hideMessage();

    IDownloadUI showMessage();

    IDownloadUI hideGif();

    IDownloadUI showGif();

    void close();
}
