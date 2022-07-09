package org.keepchildreninschool.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import org.keepchildreninschool.core.database.entity.UserEntity

@Dao
interface UserDAO {
    @Insert
    fun createUser(user: UserEntity?): Long?

    @get:Query("SELECT * FROM UserEntity")
    val users: List<UserEntity?>?

    @Query("SELECT * FROM UserEntity WHERE id = :id")
    suspend fun getUser(id: Long): UserEntity?

    @Query(
        "SELECT EXISTS(SELECT * FROM UserEntity " +
                "WHERE firstName = :firstName AND lastName = :lastName)"
    )
    fun isUserExists(firstName: String?, lastName: String?): Boolean?

    @Update
    fun updateUser(userEntity: UserEntity?)
}