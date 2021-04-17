package org.onebillion.onecourse.core.cache;

public enum PreferencesType {
    PLAYZONE_MEDIA("playzone_media");

    private final String value;

    PreferencesType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
