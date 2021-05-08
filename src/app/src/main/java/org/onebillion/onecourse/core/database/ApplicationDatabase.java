package org.onebillion.onecourse.core.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import org.onebillion.onecourse.core.database.dao.*;
import org.onebillion.onecourse.core.database.entity.*;
import org.onebillion.onecourse.core.database.converter.EnumConverter;

@Database(entities = {
        ListEntity.class,
//        ListTypeEntity.class,
        UnitEntity.class,
        UnitListEntity.class,
        UserActivityEntity.class,
        UserEntity.class,
        UserPenaltyEntity.class},
        exportSchema = false,
        version = 1)
@TypeConverters(EnumConverter.class)
public abstract class ApplicationDatabase extends RoomDatabase {
    private static final String DB_NAME = "danak_db";
    private static ApplicationDatabase instance;

    public abstract ListDAO listDAO();

    public abstract UnitDAO unitDAO();

    public abstract UnitListDAO unitListDAO();

    public abstract UserDAO userDAO();

    public abstract UserActivityDAO userActivityDAO();

    public abstract UserPenaltyDAO userPenaltyDAO();

    public static synchronized ApplicationDatabase getInstance(Context context) {
        if (instance == null)
            instance = Room.databaseBuilder(context.getApplicationContext(), ApplicationDatabase.class, DB_NAME)
                    .fallbackToDestructiveMigration()
                    .build();
        return instance;
    }
}
