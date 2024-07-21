package org.danakapp.danak.core.database.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class DiagnosticsActivityEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long userId;
    public long unitListId;
    public int totalQuestionsCount;
    public int wrongAnswersCount;
    public long doneTimestamp;
    public boolean isDoneTimestampReliable;
    public Long serverSyncTimestamp;

    public DiagnosticsActivityEntity(long userId, long unitListId, int totalQuestionsCount, int wrongAnswersCount, long doneTimestamp, boolean isDoneTimestampReliable) {
        this.userId = userId;
        this.unitListId = unitListId;
        this.totalQuestionsCount = totalQuestionsCount;
        this.wrongAnswersCount = wrongAnswersCount;
        this.doneTimestamp = doneTimestamp;
        this.isDoneTimestampReliable = isDoneTimestampReliable;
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

    public int getTotalQuestionsCount() {
        return totalQuestionsCount;
    }

    public void setTotalQuestionsCount(int totalQuestionsCount) {
        this.totalQuestionsCount = totalQuestionsCount;
    }

    public int getWrongAnswersCount() {
        return wrongAnswersCount;
    }

    public void setWrongAnswersCount(int wrongAnswersCount) {
        this.wrongAnswersCount = wrongAnswersCount;
    }

    public long getDoneTimestamp() {
        return doneTimestamp;
    }

    public void setDoneTimestamp(long doneTimestamp) {
        this.doneTimestamp = doneTimestamp;
    }

    public boolean isDoneTimestampReliable() {
        return isDoneTimestampReliable;
    }

    public void setDoneTimestampReliable(boolean doneTimestampReliable) {
        isDoneTimestampReliable = doneTimestampReliable;
    }

    public Long getServerSyncTimestamp() {
        return serverSyncTimestamp;
    }

    public void setServerSyncTimestamp(Long serverSyncTimestamp) {
        this.serverSyncTimestamp = serverSyncTimestamp;
    }
}
