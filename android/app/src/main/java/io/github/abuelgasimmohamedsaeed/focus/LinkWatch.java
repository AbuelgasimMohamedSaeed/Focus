package io.github.abuelgasimmohamedsaeed.focus;

import android.app.job.JobParameters;
import android.app.job.JobService;

/** The background check of your linked devices' sit (see Link), run by Android about every 15 minutes. */
public class LinkWatch extends JobService {
    @Override
    public boolean onStartJob(JobParameters p) {
        new Thread(() -> {
            try {
                Link.pull(getApplicationContext());
            } catch (Throwable t) {
                // never crash in the background
            }
            jobFinished(p, false);
        }).start();
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters p) {
        return true;
    }
}
