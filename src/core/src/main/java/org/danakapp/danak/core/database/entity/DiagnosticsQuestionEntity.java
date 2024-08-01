package org.danakapp.danak.core.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class DiagnosticsQuestionEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long activityId;
    @NonNull
    public String eventId;
    @NonNull
    public String params;
    @NonNull
    public String correctAnswer;
    @NonNull
    public DiagnosticsQuestionResultEntity result;

    public DiagnosticsQuestionEntity(long activityId, @NonNull String eventId, @NonNull String params, @NonNull String correctAnswer, DiagnosticsQuestionResultEntity result) {
        this.activityId = activityId;
        this.eventId = eventId;
        this.params = params;
        this.correctAnswer = correctAnswer;
        this.result = result;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    @NonNull
    public String getEventId() {
        return eventId;
    }

    public void setEventId(@NonNull String eventId) {
        this.eventId = eventId;
    }

    @NonNull
    public String getParams() {
        return params;
    }

    public void setParams(@NonNull String params) {
        this.params = params;
    }

    @NonNull
    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(@NonNull String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public DiagnosticsQuestionResultEntity getResult() {
        return result;
    }

    public void setResult(DiagnosticsQuestionResultEntity result) {
        this.result = result;
    }
}
