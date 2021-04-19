package org.onebillion.onecourse.core.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;

import org.onebillion.onecourse.core.database.entity.UserEntity;

import io.reactivex.rxjava3.core.Maybe;

@Dao
public
interface UserDAO {
    @Insert
    Maybe<Long> createUser(UserEntity user);
}
