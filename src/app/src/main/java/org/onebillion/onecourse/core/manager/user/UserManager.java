package org.onebillion.onecourse.core.manager.user;

import static org.keepchildreninschool.core.RxThreadUtils.doOnIoThread;

import org.keepchildreninschool.core.cache.PreferencesManager;
import org.keepchildreninschool.core.database.ApplicationDatabase;
import org.keepchildreninschool.core.database.entity.UserEntity;
import org.keepchildreninschool.core.database.entity.UserWithActivenessEntity;

import java.util.ArrayList;
import java.util.List;

public class UserManager {
    private final PreferencesManager preferencesManager;
    private final ApplicationDatabase database;

    public UserManager(PreferencesManager preferencesManager, ApplicationDatabase database) {
        this.preferencesManager = preferencesManager;
        this.database = database;
    }

    public List<UserWithActivenessEntity> getUsersWithActivness() {
        List<UserEntity> userEntities = doOnIoThread(() -> database.userDAO().getUsers());
        long activeUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
        List<UserWithActivenessEntity> userWithActivenessEntities = new ArrayList<>();
        for (UserEntity userEntity : userEntities) {
            UserWithActivenessEntity user = new UserWithActivenessEntity(userEntity,
                    userEntity.getId() == activeUserId);
            userWithActivenessEntities.add(user);
        }
        return userWithActivenessEntities;
    }
}
