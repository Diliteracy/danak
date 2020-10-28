package org.onebillion.onecourse.savadd.util.concurrency;

import android.os.Handler;

import java.util.concurrent.ExecutorService;

/**
 * Saeid Farahi: A class to incorporate both an Executor and a Handler to perform async tasks
 */
public class Asyncer {
    private final ExecutorService executor;
    private final Handler handler;

    public Asyncer(ExecutorService executor, Handler handler) {
        this.executor = executor;
        this.handler = handler;
    }

    public void execute(Runnable runnable) {
        executor.execute(runnable);
    }

    public void onThread(Runnable runnable) {
        handler.post(runnable);
    }

    public ExecutorService getExecutorService() {
        return executor;
    }
}
