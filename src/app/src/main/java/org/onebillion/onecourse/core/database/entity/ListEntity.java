package org.onebillion.onecourse.core.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class ListEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String name;
    public String token;
    public ListTypeEntity type;

    public ListEntity(String name, String token, ListTypeEntity type) {
        this.name = name;
        this.token = token;
        this.type = type;
    }
}
