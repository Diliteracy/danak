package org.danakapp.danak.core.database.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(foreignKeys = {
        @ForeignKey(entity = UserEntity.class,
                parentColumns = "id",
                childColumns = "userId"),
        @ForeignKey(entity = UnitListEntity.class,
                parentColumns = "id",
                childColumns = "unitListId")
})
public class UserActivityEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long userId;
    public long unitListId;
    public long timeStamp;
    public boolean skipped;
    public Long timeSpent;
    public boolean isTimestampReliable;

    public UserActivityEntity(long userId,
                              long unitListId,
                              long timeStamp,
                              boolean isTimestampReliable,
                              boolean skipped,
                              Long timeSpent) {
        this.userId = userId;
        this.unitListId = unitListId;
        this.timeStamp = timeStamp;
        this.isTimestampReliable = isTimestampReliable;
        this.skipped = skipped;
        this.timeSpent = timeSpent;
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

    public long getUnitListId() {
        return unitListId;
    }

    public void setUnitListId(long unitListId) {
        this.unitListId = unitListId;
    }

    public long getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(long timeStamp) {
        this.timeStamp = timeStamp;
    }

    public boolean isSkipped() {
        return skipped;
    }

    public void setSkipped(boolean skipped) {
        this.skipped = skipped;
    }

    public Long getTimeSpent() {
        return timeSpent;
    }

    public void setTimeSpent(Long timeSpent) {
        this.timeSpent = timeSpent;
    }

    public boolean isTimestampReliable() {
        return isTimestampReliable;
    }

    public void setTimestampReliable(boolean timestampReliable) {
        isTimestampReliable = timestampReliable;
    }
}
