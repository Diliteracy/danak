package org.keepchildreninschool.danak.core.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

@Entity
public class UnitEntity {
    @PrimaryKey
    @NonNull
    public String id;
    public String target;
    public String config;
    public String params;
    public String icon;
    @SerializedName("targetDuration")
    public String duration;
    public String passThreshold;
    public String catAudio;
    public String lang;
    public String ubIndex;
    public String awardStar;
    public String showBack;

    @NonNull
    public String getId() {
        return id;
    }

    public void setId(@NonNull String id) {
        this.id = id;
    }

    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    public String getConfig() {
        return config;
    }

    public void setConfig(String config) {
        this.config = config;
    }

    public String getParams() {
        return params;
    }

    public void setParams(String params) {
        this.params = params;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getPassThreshold() {
        return passThreshold;
    }

    public void setPassThreshold(String passThreshold) {
        this.passThreshold = passThreshold;
    }

    public String getCatAudio() {
        return catAudio;
    }

    public void setCatAudio(String catAudio) {
        this.catAudio = catAudio;
    }

    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    public String getUbIndex() {
        return ubIndex;
    }

    public void setUbIndex(String ubIndex) {
        this.ubIndex = ubIndex;
    }

    public String getAwardStar() {
        return awardStar;
    }

    public void setAwardStar(String awardStar) {
        this.awardStar = awardStar;
    }

    public String getShowBack() {
        return showBack;
    }

    public void setShowBack(String showBack) {
        this.showBack = showBack;
    }
}
