package org.onebillion.onecourse.core.database.backup;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.RawQuery;
import androidx.room.Update;
import androidx.sqlite.db.SupportSQLiteQuery;

import org.onebillion.onecourse.core.database.entity.UserEntity;

import java.util.List;

@Dao
public
interface BackupDAO {
    @RawQuery
    int checkpoint(SupportSQLiteQuery supportSQLiteQuery);
}
