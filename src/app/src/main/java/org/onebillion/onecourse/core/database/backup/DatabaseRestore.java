package org.onebillion.onecourse.core.database.backup;

import androidx.work.ListenableWorker;

import org.apache.commons.io.FileUtils;
import org.onebillion.onecourse.core.database.ApplicationDatabase;

import java.io.File;
import java.io.IOException;

public class DatabaseRestore {

    /**
     * Restore database from a backup file.
     * @param database the current app database
     * @param databaseFile the current app database file
     * @param backupFile the file that database will restore from.
     * @return true if restore is successful. false otherwise.
     */
    public static boolean restore(
            ApplicationDatabase database,
            File databaseFile,
            File backupFile
    ) {
        database.close();

        try {
            FileUtils.copyFile(backupFile, databaseFile);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
