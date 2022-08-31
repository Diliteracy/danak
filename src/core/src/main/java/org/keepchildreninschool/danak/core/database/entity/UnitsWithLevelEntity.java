package org.keepchildreninschool.danak.core.database.entity;

import java.util.ArrayList;

public class UnitsWithLevelEntity {
    ArrayList<UnitEntity> units;
    int level;


    public UnitsWithLevelEntity(ArrayList<UnitEntity> units, int level) {
        this.units = units;
        this.level = level;
    }

    public ArrayList<UnitEntity> getUnits() {
        return units;
    }

    public int getLevel() {
        return level;
    }
}
