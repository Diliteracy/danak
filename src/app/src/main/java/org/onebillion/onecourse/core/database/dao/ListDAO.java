package org.onebillion.onecourse.core.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import io.reactivex.rxjava3.core.Maybe;
import org.onebillion.onecourse.core.database.entity.ListEntity;

@Dao
public
interface ListDAO {
    @Insert
    Maybe<Long> insert(ListEntity entity);
//    @Insert
//    void createList();
//    @Delete
//    void deleteList();
//    @Update
//    void updateList();
//    @Query("")
//    void getList();
//    @Query("")
//    void getAllList();
}
