package org.onebillion.onecourse.savadd.clean.infrastructure.entities;

import org.onebillion.onecourse.savadd.clean.infrastructure.enumerations.UnitTypes;

import java.util.UUID;

public class Unit {
    private String id, type, userId, universalKey, target, iconId, params, config;

    public Unit() {
        id = UUID.randomUUID().toString();
        type = UnitTypes.NONE;
        userId = null;
        universalKey = null;
        target = null;
        iconId = null;
        params = null;
        config = null;
    }

    public Unit(Unit Unit) {
        id = Unit.id;
        type = Unit.type;
        userId = Unit.userId;
        universalKey = Unit.universalKey;
        target = Unit.target;
        iconId = Unit.iconId;
        params = Unit.params;
        config = Unit.config;
    }

    public static int universalKeyLength() {
        return 5;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUniversalKey() {
        return universalKey;
    }

    public void setUniversalKey(String universalKey) {
        this.universalKey = universalKey;
    }

    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    public String getIconId() {
        return iconId;
    }

    public void setIconId(String iconId) {
        this.iconId = iconId;
    }

    public String getParams() {
        return params;
    }

    public void setParams(String params) {
        this.params = params;
    }

    public String getConfig() {
        return config;
    }

    public void setConfig(String config) {
        this.config = config;
    }
}
