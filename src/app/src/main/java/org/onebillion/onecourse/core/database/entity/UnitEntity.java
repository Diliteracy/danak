package org.onebillion.onecourse.core.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(indices = {@Index(value = {"caption"},
        unique = true)})
public class UnitEntity {
    @PrimaryKey(autoGenerate = true)
    @NonNull
    public long id;
    public String caption;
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
