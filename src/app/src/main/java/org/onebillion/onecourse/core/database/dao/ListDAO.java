package org.onebillion.onecourse.core.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import org.onebillion.onecourse.core.database.entity.ListEntity;

import java.util.List;

@Dao
public
interface ListDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    Long insert(ListEntity entity);

    @Update
    void update(ListEntity entity);

    @Query("SELECT * FROM ListEntity WHERE type = 'LIBRARY'")
    List<ListEntity> getLibraryLists();

    @Query("SELECT * FROM ListEntity WHERE type = 'PLAY_ZONE'")
    List<ListEntity> getPlayZoneLists();

    @Query("SELECT * FROM ListEntity WHERE type='STUDY'")
    List<ListEntity> getStudyList();

    @Query("SELECT id FROM ListEntity WHERE name = :name")
    long getListIdByName(String name);

    @Query("SELECT persianName FROM ListEntity WHERE type='STUDY' and `order` = :order")
    String getStudyListPersianNameByOrder(int order);

    @Query("SELECT id FROM ListEntity WHERE type='STUDY' and `order` = :order")
    long getStudyListIdByOrder(int order);

    @Query("SELECT `order` FROM ListEntity ORDER BY `order` DESC LIMIT 1")
    Integer getMaxListOrder();

    @Query("SELECT persianName FROM ListEntity WHERE type='STUDY' and id = :id")
    String getStudyListPersianNameById(long id);

    @Query("SELECT presenterName FROM ListEntity WHERE id = :id")
    String getListPresenterNameById(long id);

    @Query("SELECT sessionUnitCount FROM ListEntity WHERE id = :id")
    int getListSessionUnitCountById(long id);
}
