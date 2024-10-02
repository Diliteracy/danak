package org.danakapp.danak.core.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import org.danakapp.danak.core.database.converter.EnumConverter;
import org.danakapp.danak.core.database.dao.DiagnosticsActivityDAO;
import org.danakapp.danak.core.database.dao.ListDAO;
import org.danakapp.danak.core.database.dao.RemedialUnitDAO;
import org.danakapp.danak.core.database.dao.UnitDAO;
import org.danakapp.danak.core.database.dao.UnitListDAO;
import org.danakapp.danak.core.database.dao.UserActivityDAO;
import org.danakapp.danak.core.database.dao.UserDAO;
import org.danakapp.danak.core.database.entity.DiagnosticsActivityEntity;
import org.danakapp.danak.core.database.entity.DiagnosticsQuestionEntity;
import org.danakapp.danak.core.database.entity.ListEntity;
import org.danakapp.danak.core.database.entity.RemedialUnitEntity;
import org.danakapp.danak.core.database.entity.UnitEntity;
import org.danakapp.danak.core.database.entity.UnitListEntity;
import org.danakapp.danak.core.database.entity.UserActivityEntity;
import org.danakapp.danak.core.database.entity.UserEntity;

@Database(entities = {
        ListEntity.class,
        UnitEntity.class,
        UnitListEntity.class,
        UserActivityEntity.class,
        UserEntity.class,
        RemedialUnitEntity.class,
        DiagnosticsActivityEntity.class,
        DiagnosticsQuestionEntity.class},
        exportSchema = false,
        version = 10)
@TypeConverters(EnumConverter.class)
public abstract class ApplicationDatabase extends RoomDatabase {
    public static final String DB_NAME = "danak_db";
    private static ApplicationDatabase instance;

    public abstract ListDAO listDAO();

    public abstract UnitDAO unitDAO();

    public abstract UnitListDAO unitListDAO();

    public abstract UserDAO userDAO();

    public abstract UserActivityDAO userActivityDAO();

    public abstract RemedialUnitDAO remedialUnitDAO();

    public abstract DiagnosticsActivityDAO diagnosticsActivityDAO();

    public static synchronized ApplicationDatabase getInstance(Context context) {
        if (instance == null)
            instance = Room.databaseBuilder(context.getApplicationContext(), ApplicationDatabase.class, DB_NAME)
                    .addMigrations(
                            MIGRATION_1_2,
                            MIGRATION_2_3,
                            MIGRATION_3_4,
                            MIGRATION_4_5,
                            MIGRATION_5_6,
                            MIGRATION_6_7,
                            MIGRATION_7_8,
                            MIGRATION_8_9,
                            MIGRATION_9_10
                    )
                    .build();
        return instance;
    }

    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE ListEntity "
                    + " ADD COLUMN persianName TEXT");
            database.execSQL("ALTER TABLE ListEntity "
                    + " ADD COLUMN 'order' INTEGER NOT NULL DEFAULT 0");
        }
    };

    public static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE ListEntity "
                    + " ADD COLUMN presenterName TEXT");
        }
    };

    public static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("DELETE FROM ListEntity WHERE NOT (id IN " +
                    "(SELECT MIN(id) FROM ListEntity GROUP BY type, ListEntity.'order'))");

            database.execSQL("CREATE TABLE useractivity_temp(" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "userId INTEGER NOT NULL, " +
                    "unitListId INTEGER NOT NULL, " +
                    "timeStamp INTEGER NOT NULL, " +
                    "skipped INTEGER NOT NULL, " +
                    "CONSTRAINT fk_UserEntity_UserActivityEntity " +
                    "FOREIGN KEY (userId) REFERENCES UserEntity(id) " +
                    "ON DELETE NO ACTION, " +
                    "CONSTRAINT fk_UnitListEntity_UserActivityEntity " +
                    "FOREIGN KEY (unitListId) REFERENCES UnitListEntity(id) " +
                    "ON DELETE NO ACTION)");
            database.execSQL("INSERT INTO useractivity_temp SELECT * FROM UserActivityEntity");
            database.execSQL("DROP TABLE UserActivityEntity");
            database.execSQL("ALTER TABLE useractivity_temp RENAME TO UserActivityEntity");
        }
    };

    public static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE ListEntity "
                    + " ADD COLUMN sessionUnitCount INTEGER NOT NULL DEFAULT 15");
        }
    };

    public static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE UserEntity "
                    + " ADD COLUMN universalId INTEGER DEFAULT null");
        }
    };

    public static final Migration MIGRATION_6_7 = new Migration(6, 7) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("DROP TABLE IF EXISTS UserPenalty");
            database.execSQL("CREATE TABLE RemedialUnitEntity(" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "userId INTEGER NOT NULL, " +
                    "listId INTEGER NOT NULL, " +
                    "unitId TEXT NOT NULL, " +
                    "doneTimeStamp INTEGER, " +
                    "CONSTRAINT fk_UserEntity_RemedialUnitEntity " +
                    "FOREIGN KEY (userId) REFERENCES UserEntity(id) " +
                    "ON DELETE CASCADE, " +
                    "CONSTRAINT fk_ListEntity_RemedialUnitEntity " +
                    "FOREIGN KEY (listId) REFERENCES ListEntity(id) " +
                    "ON DELETE CASCADE," +
                    "CONSTRAINT fk_UnitEntity_RemedialUnitEntity " +
                    "FOREIGN KEY (unitId) REFERENCES UnitEntity(id) " +
                    "ON DELETE CASCADE)");
        }
    };

    public static final Migration MIGRATION_7_8 = new Migration(7, 8) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE UserActivityEntity "
                    + " ADD COLUMN timeSpent INTEGER DEFAULT NULL");
            database.execSQL("ALTER TABLE UserActivityEntity "
                    + " ADD COLUMN isTimestampReliable INTEGER NOT NULL DEFAULT 0");
        }
    };

    public static final Migration MIGRATION_8_9 = new Migration(8, 9) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE DiagnosticsActivityEntity(" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "userId INTEGER NOT NULL, " +
                    "unitListId INTEGER NOT NULL, " +
                    "totalQuestionsCount INTEGER NOT NULL, " +
                    "wrongAnswersCount INTEGER NOT NULL, " +
                    "doneTimestamp INTEGER NOT NULL, " +
                    "isDoneTimestampReliable INTEGER NOT NULL DEFAULT 0, " +
                    "serverSyncTimestamp INTEGER DEFAULT NULL)");
            database.execSQL("CREATE TABLE DiagnosticsQuestionEntity(" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "activityId INTEGER NOT NULL, " +
                    "eventId TEXT NOT NULL, " +
                    "params TEXT NOT NULL, " +
                    "correctAnswer TEXT NOT NULL, " +
                    "result TEXT NOT NULL)");
        }
    };

    public static final Migration MIGRATION_9_10 = new Migration(9, 10) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE UserEntity "
                    + "ADD COLUMN isArchived INTEGER NOT NULL DEFAULT 0");
        }
    };
}
