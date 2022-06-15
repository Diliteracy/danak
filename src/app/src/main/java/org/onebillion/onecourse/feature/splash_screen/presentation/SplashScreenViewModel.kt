package org.onebillion.onecourse.feature.splash_screen.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import org.onebillion.onecourse.feature.list_management.domain.usecase.GetPresenterNameOfActiveList
import javax.inject.Inject

@HiltViewModel
class SplashScreenViewModel @Inject constructor(
    private val getPresenterNameOfActiveList: GetPresenterNameOfActiveList
) : ViewModel() {
    private val _presenterName = MutableSharedFlow<String>()
    val presenterName = _presenterName.asSharedFlow()

    init {
        viewModelScope.launch {
            val name = getPresenterNameOfActiveList(0) ?: ""
            _presenterName.emit(name)
        }
    }
}