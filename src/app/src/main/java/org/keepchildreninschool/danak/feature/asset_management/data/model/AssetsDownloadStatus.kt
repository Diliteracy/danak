package org.keepchildreninschool.danak.feature.asset_management.data.model

data class AssetsDownloadStatus(
    val isCurrentItemDone: Boolean = false,
    val isAllItemsDone: Boolean = false,
    val currentItemProgress: Int = 0,
    val totalItems: Int = 0,
    val doneItems: Int = 0,
    val errors: List<String> = emptyList()
)
