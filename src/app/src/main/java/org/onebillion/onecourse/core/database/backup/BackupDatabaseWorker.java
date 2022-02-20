package org.onebillion.onecourse.core.database.backup;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.sqlite.db.SimpleSQLiteQuery;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import org.apache.commons.io.FileUtils;
import org.onebillion.onecourse.core.database.ApplicationDatabase;

import java.io.File;
import java.io.IOException;
import java.util.Calendar;

public class BackupDatabaseWorker extends Worker {
    public BackupDatabaseWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        ApplicationDatabase database = ApplicationDatabase.getInstance(getApplicationContext());
        database.backupDAO().checkpoint(new SimpleSQLiteQuery("pragma wal_checkpoint(full)"));

        File db = getApplicationContext().getDatabasePath("danak_db");

        Calendar currentDate = Calendar.getInstance();
        String backupFileName = String.format("backup-danak-%s", currentDate.getTime());
        File backupDirectory = new File(getApplicationContext().getExternalFilesDir(null),
                "backup");
        backupDirectory.mkdirs();
        File backup = new File(backupDirectory, backupFileName);

        try {
            FileUtils.copyFile(db, backup);
            return Result.success();
        } catch (IOException e) {
            e.printStackTrace();
            return Result.failure();
        }
    }
}
