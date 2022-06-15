package org.keepchildreninschool.core

import android.os.Parcelable
import kotlinx.parcelize.Parcelize


@Parcelize
data class SessionData(
    val isAllAssetsAvailable: Boolean,
    val activeUser: User?,
    val activeList: List?,
    val isWorkDayCompleted: Boolean
) : Parcelable

@Parcelize
data class User(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val avatar: String? = null
) : Parcelable

@Parcelize
data class List(
    val id: Long,
    val name: String,
    val presenterName: String
) : Parcelable
