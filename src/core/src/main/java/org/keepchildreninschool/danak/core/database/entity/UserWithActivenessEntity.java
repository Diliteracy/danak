package org.keepchildreninschool.danak.core.database.entity;

public class UserWithActivenessEntity {
    private UserEntity userEntity;
    private boolean isActive;

    public UserWithActivenessEntity(UserEntity userEntity, boolean isActive) {
        this.userEntity = userEntity;
        this.isActive = isActive;
    }

    public UserEntity getUserEntity() {
        return userEntity;
    }

    public void setUserEntity(UserEntity userEntity) {
        this.userEntity = userEntity;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }
}
