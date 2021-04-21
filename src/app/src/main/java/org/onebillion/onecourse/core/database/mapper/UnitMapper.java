package org.onebillion.onecourse.core.database.mapper;

import org.onebillion.onecourse.core.database.entity.UnitEntity;
import org.onebillion.onecourse.core.xml.OBXMLNode;

public class UnitMapper {
    OBXMLNode unit;

    public UnitMapper(OBXMLNode unit) {
        this.unit = unit;
    }

    public UnitEntity map() {
        UnitEntity result = new UnitEntity();
        result.caption = unit.attributes.get("id").subSequence(0,3).toString();
        result.showBack = unit.attributes.get("showBack");
        result.icon = unit.attributes.get("icon");
        result.awardStar = unit.attributes.get("awardStar");
        result.duration = unit.attributes.get("targetDuration");
        result.passThreshold = unit.attributes.get("passThreshold");
        result.params = unit.attributes.get("params");
        result.lang = unit.attributes.get("lang");
        result.config = unit.attributes.get("config");
        result.catAudio = unit.attributes.get("catAudio");
        result.target = unit.attributes.get("target");
        result.ubIndex = unit.attributes.get("ubIndex");
        return result;
    }
}
