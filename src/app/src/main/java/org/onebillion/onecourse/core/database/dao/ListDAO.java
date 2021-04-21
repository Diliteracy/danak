package org.onebillion.onecourse.core.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import org.onebillion.onecourse.core.database.entity.ListEntity;

@Dao
public
interface ListDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    Long insert(ListEntity entity);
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
