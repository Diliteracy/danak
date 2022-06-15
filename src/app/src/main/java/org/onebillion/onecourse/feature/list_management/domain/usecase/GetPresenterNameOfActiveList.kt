package org.onebillion.onecourse.feature.list_management.domain.usecase

import org.onebillion.onecourse.feature.list_management.domain.repository.ListRepository
import javax.inject.Inject

class GetPresenterNameOfActiveList @Inject constructor(
    private val listRepository: ListRepository
) {
    suspend operator fun invoke(userId: Long) =
        listRepository.getPresenterName(listRepository.getActiveStudyList(userId))
}