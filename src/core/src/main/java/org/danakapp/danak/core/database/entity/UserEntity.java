package org.danakapp.danak.core.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity
public class UserEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public Long universalId;
    public String firstName;
    public String lastName;
    public boolean isArchived;

    public UserEntity(String firstName, String lastName) {
        this.universalId = null;
        this.firstName = firstName;
        this.lastName = lastName;
        this.isArchived = false;
    }

    @Ignore
    public UserEntity(long id, Long universalId, String firstName, String lastName, boolean isArchived) {
        this.id = id;
        this.universalId = universalId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.isArchived = isArchived;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Long getUniversalId() {
        return universalId;
    }

    public void setUniversalId(Long universalId) {
        this.universalId = universalId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public boolean isArchived() {
        return isArchived;
    }

    public void setArchived(boolean archived) {
        isArchived = archived;
    }

    @NonNull
    @Override
    public String toString() {
        return firstName + " " + lastName;
    }
}
