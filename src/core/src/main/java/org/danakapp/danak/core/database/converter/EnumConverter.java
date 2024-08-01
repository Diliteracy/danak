package org.danakapp.danak.core.database.converter;

import androidx.room.TypeConverter;

import org.danakapp.danak.core.database.entity.DiagnosticsQuestionResultEntity;
import org.danakapp.danak.core.database.entity.ListTypeEntity;

public class EnumConverter {
    @TypeConverter
    public ListTypeEntity toListType(String value) {
        return Enum.valueOf(ListTypeEntity.class, value);
    }

    @TypeConverter
    public String fromListType(ListTypeEntity value) {
        return value.name();
    }

    @TypeConverter
    public DiagnosticsQuestionResultEntity toDiagnosticsQuestionResult(String value) {
        return Enum.valueOf(DiagnosticsQuestionResultEntity.class, value);
    }

    @TypeConverter
    public String fromDiagnosticsQuestionResult(DiagnosticsQuestionResultEntity value) {
        return value.name();
    }
}
