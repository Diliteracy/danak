package org.onebillion.onecourse.core.manager.user;

import org.onebillion.onecourse.core.cache.PreferencesManager;
import org.onebillion.onecourse.core.database.ApplicationDatabase;
import org.onebillion.onecourse.core.database.entity.UserEntity;
import org.onebillion.onecourse.core.database.entity.UserWithActivenessEntity;

import java.util.ArrayList;
import java.util.List;

import static org.onebillion.onecourse.core.thread.RxThreadUtils.doOnIoThread;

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
