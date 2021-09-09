package org.onebillion.onecourse.core.manager.asset;

import android.content.Context;

import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import net.lingala.zip4j.progress.ProgressMonitor;

import java.io.IOException;


public class ZipUtility implements IZip{

    private Context context;
    private ZipStatusListener zipStatusListener;

    public void setCallBackEventListener(ZipStatusListener zipStatusListener) {
        this.zipStatusListener = zipStatusListener;
    }

    public ZipUtility(Context context) {
        this.context = context;
    }

    @Override
    public void extractAll(String source, String destination, ZipStatusListener listener) {

        ZipFile zipFile = new ZipFile(source);
        ProgressMonitor progressMonitor = zipFile.getProgressMonitor();

        zipFile.setRunInThread(true);
        try {
            zipFile.extractAll(destination);
        } catch (ZipException e) {
            e.printStackTrace();
        }

        while (!progressMonitor.getState().equals(ProgressMonitor.State.READY)) {
            int p = progressMonitor.getPercentDone();
            listener.onWork(p);

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        if (progressMonitor.getResult().equals(ProgressMonitor.Result.SUCCESS)) {
            int p = progressMonitor.getPercentDone();
            listener.onFinish(p);
        } else if (progressMonitor.getResult().equals(ProgressMonitor.Result.ERROR)) {
            listener.onError(String.valueOf(ProgressMonitor.Result.ERROR));
        } else if (progressMonitor.getResult().equals(ProgressMonitor.Result.CANCELLED)) {
            listener.onError(String.valueOf(ProgressMonitor.Result.CANCELLED));
        }
    }

    @Override
    public void removeFileFromZip(String source, String fileName) {
        try {
            new ZipFile(source).removeFile(fileName);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    @Override
    public void extractSingleFile(String source, String fileName, String destination) {
        try {
            new ZipFile(source).extractFile(fileName, destination);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}
