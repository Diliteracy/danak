package org.keepchildreninschool.danak.core.database.entity;

import java.util.List;

public class JsonListEntity {
    private String name;
    private String presenterName;
    private int token;
    private int order;
    private List<List<String>> units;
    private int sessionUnitCount;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPresenterName() {
        return presenterName;
    }

    public void setPresenterName(String presenterName) {
        this.presenterName = presenterName;
    }

    public int getToken() {
        return token;
    }

    public void setToken(int token) {
        this.token = token;
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    public List<List<String>> getUnits() {
        return units;
    }

    public void setUnits(List<List<String>> units) {
        this.units = units;
    }

    public int getSessionUnitCount() {
        return sessionUnitCount;
    }

    public void setSessionUnitCount(int sessionUnitCount) {
        this.sessionUnitCount = sessionUnitCount;
    }
}
