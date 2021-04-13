package org.onebillion.onecourse.core.model.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(foreignKeys = {
        @ForeignKey(entity = User.class,
                parentColumns = "id",
                childColumns = "userId",
                onDelete = ForeignKey.CASCADE)
})
public class UserPenalty {
    @PrimaryKey
    public long id;
    public long userId;
    public boolean penalized;
}
