package org.onebillion.onecourse.core.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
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

    public UnitListEntity(long listId, String unitId,long step) {
        this.listId = listId;
        this.unitId = unitId;
        this.step = step;
    }
}
