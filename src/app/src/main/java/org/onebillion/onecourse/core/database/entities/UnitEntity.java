package org.onebillion.onecourse.core.database.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class UnitEntity {
    @PrimaryKey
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
    public String awardStart;
    public String showBack;
}
