package org.onebillion.onecourse.core.database.entity;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(indices = {@Index(value = {"name"},
        unique = true)})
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

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public ListTypeEntity getType() {
        return type;
    }

    public void setType(ListTypeEntity type) {
        this.type = type;
    }
}
