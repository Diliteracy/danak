package org.onebillion.onecourse.core.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import org.onebillion.onecourse.core.database.entity.ListEntity;

import java.util.List;

@Dao
public
interface ListDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    Long insert(ListEntity entity);

    @Query("SELECT * FROM ListEntity WHERE type = 'LIBRARY'")
    List<ListEntity> getLibraryLists();

    @Query("SELECT * FROM ListEntity WHERE type = 'PLAY_ZONE'")
    List<ListEntity> getPlayZoneLists();

    @Query("SELECT * FROM ListEntity WHERE type='STUDY'")
    List<ListEntity> getStudyList();

    @Query("SELECT id FROM ListEntity WHERE name = :name")
    long getListIdByName(String name);

    @Query("SELECT name FROM ListEntity WHERE id = :id")
    String getListNameById(long id);

    @Query("SELECT persianName FROM ListEntity WHERE `order` = :order")
    String getListPersianNameByOrder(int order);

    @Query("SELECT id FROM ListEntity WHERE `order` = :order")
    Long getListIdByOrder(int order);

    @Query("SELECT `order` FROM ListEntity ORDER BY `order` DESC LIMIT 1")
    Integer getMaxListOrder();

    @Query("SELECT `order` FROM ListEntity WHERE id = :id")
    Integer getOrderById(long id);
}
