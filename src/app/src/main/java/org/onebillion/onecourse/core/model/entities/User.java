package org.onebillion.onecourse.core.model.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class User {
    @PrimaryKey
    public long id;
    public String firstName;
    public String lastName;
}
