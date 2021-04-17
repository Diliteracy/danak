package org.onebillion.onecourse.core.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import javax.annotation.Nonnull;

@Entity
public class UnitEntity {
    @PrimaryKey
    @NonNull
    public String id;
    public String target;
    public String config;
    public String params;
    public String icon;
    public String duration;
    public String passThreshold;
    public String catAudio;
    public String lang;
    public String ubIndex;
    public String awardStar;
    public String showBack;
}
