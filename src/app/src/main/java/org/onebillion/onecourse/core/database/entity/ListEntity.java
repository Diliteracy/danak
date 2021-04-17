package org.onebillion.onecourse.core.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class ListEntity {
    @PrimaryKey
    @NonNull
    public Long id;
    public String name;
    public String token;
    public ListTypeEntity type;
}
