package org.onebillion.onecourse.feature.list_management.presentation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import org.keepchildreninschool.core.Resource
import org.onebillion.onecourse.feature.list_management.domain.model.List
import org.onebillion.onecourse.feature.list_management.domain.usecase.GetActiveStudyList

@HiltViewModel
class ListManagementViewModel(
    private val getActiveStudyList: GetActiveStudyList
) : ViewModel() {
    fun retrieveActiveStudyList(userId: Long): Flow<Resource<List>> {
        return getActiveStudyList(userId)
    }
}