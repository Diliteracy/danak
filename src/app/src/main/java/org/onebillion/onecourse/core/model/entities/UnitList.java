package org.onebillion.onecourse.core.model.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(foreignKeys = {
        @ForeignKey(entity = List.class,
                parentColumns = "id",
                childColumns = "listId",
                onDelete = ForeignKey.CASCADE),
        @ForeignKey(entity = User.class,
                parentColumns = "id",
                childColumns = "unitId",
                onDelete = ForeignKey.CASCADE)
})
public class UnitList {
    @PrimaryKey
    public long id;
    public long listId;
    public String unitId;
}
