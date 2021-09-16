package org.onebillion.onecourse.core.thread;

import android.util.Log;

import java.util.concurrent.Callable;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class RxThreadUtils {
    public static String TAG = RxThreadUtils.class.getSimpleName();

    /**
     * Run a task on IO thread.
     * @param callable the task that will run.
     * @param <T> result's type of the task.
     * @return result of the task. the result cannot be null
     */
    public static <T> T doOnIoThread(Callable<T> callable) {
        return Single.fromCallable(callable).subscribeOn(Schedulers.io())
                .doOnError(e -> Log.e(TAG, e.getMessage())).blockingGet();
    }

    /**
     * Run a task on IO thread.
     * @param callable the task that will run.
     * @param <T> result's type of the task.
     * @param nullable indicate that if result can be null or not
     * @return result of the task
     */
    public static <T> T doOnIoThread(Callable<T> callable, boolean nullable) {
        if (!nullable)
            return doOnIoThread(callable);
        return Maybe.fromCallable(callable).subscribeOn(Schedulers.io())
                .doOnError(e -> Log.e(TAG, e.getMessage())).blockingGet();
    }

    /**
     * Run a task on IO thread without any return value.
     * @param runnable the task that will run.
     */
    public static void doOnIoThread(Runnable runnable) {
        Observable.fromRunnable(runnable).subscribeOn(Schedulers.io())
                .doOnError(e -> Log.e(TAG, e.getMessage())).blockingSubscribe();
    }

    /**
     * Create a {@link Single} from a {@link Callable} that will run on IO thread.
     * @param callable the {@link Callable} which a {@link Single} will be created from it.
     * @param <T> return value's type of the {@link Callable}.
     * @return the created {@link Single}.
     */
    public static <T> Single<T> getSingleOnIoThread(Callable<T> callable) {
        return Single.fromCallable(callable).subscribeOn(Schedulers.io())
                .doOnError(e -> Log.e(TAG, e.getMessage()));
    }
}
