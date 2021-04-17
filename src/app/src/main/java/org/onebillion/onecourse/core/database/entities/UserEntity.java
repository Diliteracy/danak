package org.onebillion.onecourse.core.database.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class UserEntity {
    @PrimaryKey
    public long id;
    public String firstName;
    public String lastName;
}
