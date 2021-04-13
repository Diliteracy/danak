package org.onebillion.onecourse.core.model.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class List {
    @PrimaryKey
    public Long id;
    public String name;
    public String token;
    public ListType type;
}
