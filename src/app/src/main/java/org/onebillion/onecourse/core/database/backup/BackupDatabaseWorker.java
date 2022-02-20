package org.onebillion.onecourse.core.database.backup;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.sqlite.db.SimpleSQLiteQuery;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.comparator.LastModifiedFileComparator;
import org.apache.commons.lang3.ArrayUtils;
import org.onebillion.onecourse.core.database.ApplicationDatabase;
import org.onebillion.onecourse.mainui.activity.MainActivity;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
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

        File backupDirectory = new File(MainActivity.mainActivity.getExternalFilesDir(null),
                "backup");
        File[] backupFiles = backupDirectory.listFiles();
        if (backupFiles != null && backupFiles.length == 5) {
            Arrays.sort(backupFiles, LastModifiedFileComparator.LASTMODIFIED_COMPARATOR);
            backupFiles[0].delete();
        }

        File db = getApplicationContext().getDatabasePath("danak_db");

        Calendar currentDate = Calendar.getInstance();
        String backupFileName = String.format("backup-danak-%s", currentDate.getTime());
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
