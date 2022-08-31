package org.keepchildreninschool.danak.feature.user_management.domain.model

data class UserWithActiveness(
    val user: User,
    val isActive: Boolean
)
