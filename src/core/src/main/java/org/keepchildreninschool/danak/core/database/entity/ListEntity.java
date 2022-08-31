package org.keepchildreninschool.danak.core.database.entity;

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
    public String persianName;
    public int order;
    public String presenterName;
    public int sessionUnitCount;

    public ListEntity(String name, String token, ListTypeEntity type, String persianName,
                      int order, String presenterName, int sessionUnitCount) {
        this.name = name;
        this.token = token;
        this.type = type;
        this.persianName = persianName;
        this.order = order;
        this.presenterName = presenterName;
        this.sessionUnitCount = sessionUnitCount;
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

    public String getPersianName() {
        return persianName;
    }

    public void setPersianName(String persianName) {
        this.persianName = persianName;
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    public String getPresenterName() {
        return presenterName;
    }

    public void setPresenterName(String presenterName) {
        this.presenterName = presenterName;
    }

    public int getSessionUnitCount() {
        return sessionUnitCount;
    }

    public void setSessionUnitCount(int sessionUnitCount) {
        this.sessionUnitCount = sessionUnitCount;
    }
}
