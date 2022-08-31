package org.keepchildreninschool.danak.core.database.entity;

import java.util.List;

public class UnitWithUnitListEntity {
    List<UnitEntity> unitEntity;
    List<UnitListEntity> unitListEntity;

    public UnitWithUnitListEntity(List<UnitEntity> unitEntity, List<UnitListEntity> unitListEntity) {
        this.unitEntity = unitEntity;
        this.unitListEntity = unitListEntity;
    }

    public List<UnitEntity> getUnitEntity() {
        return unitEntity;
    }

    public List<UnitListEntity> getUnitListEntity() {
        return unitListEntity;
    }
}
