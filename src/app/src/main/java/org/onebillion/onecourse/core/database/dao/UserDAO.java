package org.onebillion.onecourse.core.database.dao;

import androidx.room.*;

@Dao
interface UserDAO {
    @Insert
    void createUser();
    @Delete
    void deleteUser();
    @Update
    void updateUser();
    @Query("")
    void getUser();
    @Query("")
    void getAllUser();
}
