package org.danakapp.danak.fixtures

import org.danakapp.danak.core.database.entity.UserEntity
import org.danakapp.danak.feature.user_management.domain.model.Activity
import org.danakapp.danak.feature.user_management.domain.model.User
import org.danakapp.danak.feature.user_management.domain.model.UserWithActiveness
import org.danakapp.danak.feature.user_management.domain.model.UserWithActivity

object UserFixtures {
    fun getDummyUserEntity(id: Long = 1L) = UserEntity(
        id,
        id,
        "dummyF$id",
        "dummyL$id",
        false
    )

    fun getDummyUserEntities(count: Int): List<UserEntity> {
        val entities = mutableListOf<UserEntity>()
        for (i in 1..count) {
            entities.add(
                UserEntity(
                    i.toLong(),
                    i.toLong(),
                    "dummyF$i",
                    "dummyL$i",
                    false
                )
            )
        }
        return entities
    }

    fun getDummyUserWithActiveness(count: Int): List<UserWithActiveness> {
        val entities = mutableListOf<UserWithActiveness>()
        for (i in 1..count) {
            entities.add(
                UserWithActiveness(
                    user = getDummyUser(id = i.toLong()),
                    isActive = false
                )
            )
        }
        return entities
    }

    fun getDummyUser(
        id: Long = 1L,
        firstName: String = "dummyF$id",
        lastName: String = "dummyL$id",
        universalId: Long = 1L,
        isArchived: Boolean = false
    ) = User(
        id = id,
        firstName = firstName,
        lastName = lastName,
        universalId = universalId,
        isArchived = isArchived
    )

    fun getDummyUserWithActivity(
        userId: Long = 1L,
        userFirstName: String = "dummyF$userId",
        userLastName: String = "dummyL$userId",
        userUniversalId: Long = 1L,
        totalUnitsCount: Int = 2000,
        completedUnitsCount: Int = 500
    ) = UserWithActivity(
        user = getDummyUser(id = userId, universalId = userUniversalId),
        activities = listOf(
            Activity(
                listUniqueName = "list1",
                totalUnitsCount = totalUnitsCount,
                completedUnitsCount = completedUnitsCount
            )
        )
    )
}