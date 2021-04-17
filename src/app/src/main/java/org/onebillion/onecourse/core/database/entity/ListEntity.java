package org.onebillion.onecourse.core.database.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class ListEntity {
    @PrimaryKey
    public Long id;
    public String name;
    public String token;
    public ListTypeEntity type;
}
