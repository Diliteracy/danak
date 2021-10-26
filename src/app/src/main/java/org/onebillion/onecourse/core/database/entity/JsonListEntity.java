package org.onebillion.onecourse.core.database.entity;

import java.util.List;

public class JsonListEntity {
    String name;
    String presenterName;
    int token;
    int order;
    List<List<String>> units;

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
}
