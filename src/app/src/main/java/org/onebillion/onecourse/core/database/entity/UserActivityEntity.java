package org.onebillion.onecourse.core.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(foreignKeys = {
        @ForeignKey(entity = UserEntity.class,
                parentColumns = "id",
                childColumns = "userId",
                onDelete = ForeignKey.CASCADE),
        @ForeignKey(entity = UnitListEntity.class,
                parentColumns = "id",
                childColumns = "unitListId",
                onDelete = ForeignKey.CASCADE)
})
public class UserActivityEntity {
    @PrimaryKey
    @NonNull
    public long id;
    public long userId;
    public long unitListId;
    public long timeStamp;
}
