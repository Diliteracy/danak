package org.danakapp.danak.feature.user_management.domain.model

data class UserWithActivity(
    val user: User,
    val activities: List<Activity>
)
