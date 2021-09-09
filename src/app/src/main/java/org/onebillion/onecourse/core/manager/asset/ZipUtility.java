package org.onebillion.onecourse.core.manager.asset;
import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import net.lingala.zip4j.progress.ProgressMonitor;


public class ZipUtility implements IZip{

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
            listener.onFinish();
        } else if (progressMonitor.getResult().equals(ProgressMonitor.Result.ERROR)) {
            listener.onError(String.valueOf(ProgressMonitor.Result.ERROR));
        } else if (progressMonitor.getResult().equals(ProgressMonitor.Result.CANCELLED)) {
            listener.onError(String.valueOf(ProgressMonitor.Result.CANCELLED));
        }
    }

    @Override
    public void removeFileFromZip(String source, String fileName,ZipStatusListener listener) {
        ZipFile zipFile = new ZipFile(source);
        ProgressMonitor progressMonitor = zipFile.getProgressMonitor();

        zipFile.setRunInThread(true);
        try {
            new ZipFile(source).removeFile(fileName);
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
            listener.onFinish();
        } else if (progressMonitor.getResult().equals(ProgressMonitor.Result.ERROR)) {
            listener.onError(String.valueOf(ProgressMonitor.Result.ERROR));
        } else if (progressMonitor.getResult().equals(ProgressMonitor.Result.CANCELLED)) {
            listener.onError(String.valueOf(ProgressMonitor.Result.CANCELLED));
        }

    }

    @Override
    public void extractSingleFile(String source, String fileName, String destination,
                                  ZipStatusListener listener) {
        ZipFile zipFile = new ZipFile(source);
        ProgressMonitor progressMonitor = zipFile.getProgressMonitor();

        zipFile.setRunInThread(true);
        try {
            new ZipFile(source).extractFile(fileName, destination);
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
            listener.onFinish();
        } else if (progressMonitor.getResult().equals(ProgressMonitor.Result.ERROR)) {
            listener.onError(String.valueOf(ProgressMonitor.Result.ERROR));
        } else if (progressMonitor.getResult().equals(ProgressMonitor.Result.CANCELLED)) {
            listener.onError(String.valueOf(ProgressMonitor.Result.CANCELLED));
        }

    }
}
