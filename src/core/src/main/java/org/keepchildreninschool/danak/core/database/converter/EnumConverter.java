package org.keepchildreninschool.danak.core.database.converter;

import androidx.room.TypeConverter;

import org.keepchildreninschool.danak.core.database.entity.ListTypeEntity;

public class EnumConverter {
    @TypeConverter
    public ListTypeEntity toListType(String value){
        return Enum.valueOf(ListTypeEntity.class,value);
    }

    @TypeConverter
    public String fromListType(ListTypeEntity value) {
        return value.name();
    }

}
