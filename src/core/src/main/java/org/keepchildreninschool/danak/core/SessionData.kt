package org.keepchildreninschool.danak.core

import android.os.Parcelable
import kotlinx.parcelize.Parcelize


@Parcelize
data class SessionData(
    val isAllAssetsAvailable: Boolean = false,
    val activeUser: SessionDataUser? = null,
    val activeList: SessionDataList? = null,
    val isWorkDayCompleted: Boolean = false
) : Parcelable

@Parcelize
data class SessionDataUser(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val avatar: String? = null
) : Parcelable

@Parcelize
data class SessionDataList(
    val id: Long,
    val persianName: String,
    val presenterName: String,
    val unitCountPerSession: Int
) : Parcelable
