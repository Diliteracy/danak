package org.keepchildreninschool.danak.feature.user_management.domain.model

data class User(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val avatar: String? = null
)