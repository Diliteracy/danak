package org.onebillion.onecourse.core.database.backup;

import androidx.room.Dao;
import androidx.room.RawQuery;
import androidx.sqlite.db.SupportSQLiteQuery;

@Dao
public
interface BackupDAO {
    @RawQuery
    int checkpoint(SupportSQLiteQuery supportSQLiteQuery);
}
