package org.keepchildreninschool.danak.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import org.keepchildreninschool.danak.core.database.entity.UserEntity

@Dao
interface UserDAO {
    @Insert
    suspend fun createUser(user: UserEntity?): Long?

    @Query("SELECT * FROM UserEntity")
    suspend fun getUsers(): List<UserEntity?>?

    @Query("SELECT * FROM UserEntity WHERE id = :id")
    suspend fun getUser(id: Long): UserEntity?

    @Query(
        "SELECT EXISTS(SELECT * FROM UserEntity " +
                "WHERE firstName = :firstName AND lastName = :lastName)"
    )
    suspend fun isUserExists(firstName: String?, lastName: String?): Boolean?

    @Update
    suspend fun updateUser(userEntity: UserEntity?)
}