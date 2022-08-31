package org.keepchildreninschool.danak.core.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity/*(foreignKeys = {
        @ForeignKey(entity = ListEntity.class,
                parentColumns = "id",
                childColumns = "listId",
                onDelete = ForeignKey.CASCADE),
        @ForeignKey(entity = UserEntity.class,
                parentColumns = "id",
                childColumns = "unitId",
                onDelete = ForeignKey.CASCADE)
})*/
public class UnitListEntity {
    @PrimaryKey(autoGenerate = true)
    @NonNull
    public long id;
    public long listId;
    public String unitId;
    public long step;
    public int level;

    public UnitListEntity(long listId, String unitId, long step, int level) {
        this.listId = listId;
        this.unitId = unitId;
        this.step = step;
        this.level = level;
    }


    public long getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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

    public long getStep() {
        return step;
    }

    public void setStep(long step) {
        this.step = step;
    }
}
