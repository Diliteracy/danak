package org.onebillion.onecourse.core.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import org.onebillion.onecourse.core.database.entity.UserEntity;

import java.util.List;

@Dao
public
interface UserDAO {
    @Insert
    Long createUser(UserEntity user);

    @Query("SELECT * FROM UserEntity")
    List<UserEntity> getUsers();

    @Query("SELECT * FROM UserEntity WHERE id = :id")
    UserEntity getUser(long id);

    @Query("SELECT EXISTS(SELECT * FROM UserEntity " +
            "WHERE firstName = :firstName AND lastName = :lastName)")
    Boolean isUserExists(String firstName, String lastName);

    @Update
    void updateUser(UserEntity userEntity);
}
