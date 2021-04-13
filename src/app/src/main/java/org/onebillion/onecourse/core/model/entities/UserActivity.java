package org.onebillion.onecourse.core.model.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(foreignKeys = {
        @ForeignKey(entity = User.class,
                parentColumns = "id",
                childColumns = "userId",
                onDelete = ForeignKey.CASCADE),
        @ForeignKey(entity = UnitList.class,
                parentColumns = "id",
                childColumns = "unitListId",
                onDelete = ForeignKey.CASCADE)
})
public class UserActivity {
    @PrimaryKey
    public long id;
    public long userId;
    public long unitListId;
    public long timeStamp;
}
