package org.danakapp.danak.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import org.danakapp.danak.core.database.entity.DiagnosticsActivityEntity
import org.danakapp.danak.core.database.entity.DiagnosticsQuestionEntity
import org.danakapp.danak.core.database.entity.UnitListEntity

@Dao
interface DiagnosticsActivityDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDiagnosticsActivity(diagnosticsActivityEntity: DiagnosticsActivityEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDiagnosticsQuestions(questions: List<DiagnosticsQuestionEntity>)
}