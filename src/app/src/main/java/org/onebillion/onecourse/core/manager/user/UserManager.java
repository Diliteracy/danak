package org.onebillion.onecourse.core.manager.user;

import org.onebillion.onecourse.core.cache.PreferencesManager;
import org.onebillion.onecourse.core.database.ApplicationDatabase;
import org.onebillion.onecourse.core.database.entity.UserEntity;
import org.onebillion.onecourse.core.database.entity.UserWithActivenessEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class UserManager {
    private final PreferencesManager preferencesManager;
    private final ApplicationDatabase database;

    public UserManager(PreferencesManager preferencesManager, ApplicationDatabase database) {
        this.preferencesManager = preferencesManager;
        this.database = database;
    }

    public List<UserWithActivenessEntity> getUsersWithActivness() {
        List<UserEntity> userEntities = doOnIOThread(() -> database.userDAO().getUsers());
        long activeUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
        List<UserWithActivenessEntity> userWithActivenessEntities = new ArrayList<>();
        for (UserEntity userEntity : userEntities) {
            UserWithActivenessEntity user = new UserWithActivenessEntity(userEntity,
                    userEntity.getId() == activeUserId);
            userWithActivenessEntities.add(user);
        }
        return userWithActivenessEntities;
    }

    private <T> T doOnIOThread(Callable<T> callable) {
        return Single.fromCallable(callable).subscribeOn(Schedulers.io()).blockingGet();
    }
}
