package org.danakapp.danak.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import org.danakapp.danak.core.database.entity.ActivityWithUserAndQuestionsEntity
import org.danakapp.danak.core.database.entity.DiagnosticsActivityEntity
import org.danakapp.danak.core.database.entity.DiagnosticsQuestionEntity

@Dao
interface DiagnosticsActivityDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDiagnosticsActivity(diagnosticsActivityEntity: DiagnosticsActivityEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDiagnosticsQuestions(questions: List<DiagnosticsQuestionEntity>)

    @Query("SELECT COUNT(id) FROM DiagnosticsActivityEntity WHERE serverSyncTimestamp IS NULL")
    suspend fun countUnsyncedDiagnosticsActivities(): Long

    @Transaction
    @Query("SELECT * FROM DiagnosticsActivityEntity WHERE serverSyncTimestamp IS NULL")
    suspend fun getUnsyncedDiagnosticsActivities(): List<ActivityWithUserAndQuestionsEntity>

    @Query("UPDATE DiagnosticsActivityEntity SET serverSyncTimestamp = :newTimestamp " +
            "WHERE id IN (:activityIds)")
    fun updateServerSyncTimestamp(activityIds: List<Long>, newTimestamp: Long)
}