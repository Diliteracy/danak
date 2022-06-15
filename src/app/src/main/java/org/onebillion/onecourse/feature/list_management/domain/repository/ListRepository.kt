package org.onebillion.onecourse.feature.list_management.domain.repository

interface ListRepository {
    /**
     * Returns id of the active study list of the given user id.
     *
     * @param userId
     * @return id of the active list
     */
    fun getActiveStudyList(userId: Long): Long

    /**
     * Returns presenter name of the given list id.
     *
     * @param listId
     * @return name of the presenter
     */
    suspend fun getPresenterName(listId: Long): String?
}