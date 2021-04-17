package org.onebillion.onecourse.core.database.dao;

import androidx.room.*;

@Dao
interface ListDAO {
    @Insert
    void createList();
    @Delete
    void deleteList();
    @Update
    void updateList();
    @Query("")
    void getList();
    @Query("")
    void getAllList();
}
