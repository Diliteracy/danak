package org.onebillion.onecourse.savadd.util.concurrency;

import org.onebillion.onecourse.savadd.types.Runnable2;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public final class JobQueueAsyncer<TJob> {
    private final Asyncer asyncer;
    private final Queue<TJob> jobs;
    private Runnable done;
    private Runnable2<TJob> callback;

    public JobQueueAsyncer(Asyncer asyncer, List<TJob> jobs) {
        this.asyncer = asyncer;
        this.jobs = new LinkedList(jobs);
    }

    public JobQueueAsyncer<TJob> setJobCallback(Runnable2<TJob> callback) {
        this.callback = callback;
        return this;
    }

    public JobQueueAsyncer<TJob> setFinishedCallback(Runnable done) {
        this.done = done;
        return this;
    }

    public void runNext() {
        asyncer.execute(this::_runNext);
    }

    private void _runNext() {
        if (jobs.size() == 0) {
            done.run();
            return;
        }
        TJob job = jobs.remove();
        callback.run(job);
    }
}
