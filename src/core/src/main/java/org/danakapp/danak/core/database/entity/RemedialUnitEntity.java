package org.danakapp.danak.core.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(foreignKeys = {
        @ForeignKey(
                entity = UserEntity.class,
                parentColumns = "id",
                childColumns = "userId",
                onDelete = ForeignKey.CASCADE
        ),
        @ForeignKey(
                entity = ListEntity.class,
                parentColumns = "id",
                childColumns = "listId",
                onDelete = ForeignKey.CASCADE
        ),
        @ForeignKey(
                entity = UnitEntity.class,
                parentColumns = "id",
                childColumns = "unitId",
                onDelete = ForeignKey.CASCADE
        )
})
public class RemedialUnitEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long userId;
    public long listId;
    @NonNull
    public String unitId;
    public Long doneTimeStamp;

    public RemedialUnitEntity(long userId, long listId, String unitId, Long doneTimeStamp) {
        this.userId = userId;
        this.listId = listId;
        this.unitId = unitId;
        this.doneTimeStamp = doneTimeStamp;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getListId() {
        return listId;
    }

    public void setListId(long listId) {
        this.listId = listId;
    }

    public String getUnitId() {
        return unitId;
    }

    public void setUnitId(String unitId) {
        this.unitId = unitId;
    }

    public long getDoneTimeStamp() {
        return doneTimeStamp;
    }

    public void setDoneTimeStamp(Long doneTimeStamp) {
        this.doneTimeStamp = doneTimeStamp;
    }
}
