package org.keepchildreninschool.danak.feature.user_management.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.feature.user_management.domain.model.User
import org.keepchildreninschool.danak.feature.user_management.domain.model.UserWithActiveness
import org.keepchildreninschool.danak.feature.user_management.domain.usecase.ChangeActiveUser
import org.keepchildreninschool.danak.feature.user_management.domain.usecase.GetUsers
import org.keepchildreninschool.danak.feature.user_management.domain.usecase.SaveUser
import javax.inject.Inject

@HiltViewModel
class UserManagementViewModel @Inject constructor(
    private val getUsers: GetUsers,
    private val changeActiveUser: ChangeActiveUser,
    private val saveUser: SaveUser
) : ViewModel() {
    private val _uiEvents = Channel<UiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    private val _users = MutableStateFlow(emptyList<UserWithActiveness>())
    val users = _users.asStateFlow()

    private val _currentUserId = MutableStateFlow<Long?>(null)

    private val _formTitle = MutableStateFlow<StringResource?>(null)
    val formTitle = _formTitle.asStateFlow()

    private val _formFirstName = MutableStateFlow("")
    val formFirstName = _formFirstName.asStateFlow()
    private val _formFirstNameEnable = MutableStateFlow(false)
    val formFirstNameEnable = _formFirstNameEnable.asStateFlow()

    private val _formLastName = MutableStateFlow("")
    val formLastName = _formLastName.asStateFlow()
    private val _formLastNameEnable = MutableStateFlow(false)
    val formLastNameEnable = _formLastNameEnable.asStateFlow()

    val formSaveButtonEnable =
        _formFirstName.combineTransform(_formLastName) { firstName, lastName ->
            emit(firstName.isNotBlank() && lastName.isNotBlank())
        }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val _finishButtonVisible = MutableStateFlow(false)
    val finishButtonVisible = _finishButtonVisible.asStateFlow()

    fun setFirstName(firstName: String) {
        _formFirstName.value = firstName
    }

    fun setLastName(lastName: String) {
        _formLastName.value = lastName
    }

    fun retrieveUsers() {
        getUsers().onEach {
            when (it) {
                is Resource.Error -> {}
                is Resource.Loading -> {}
                is Resource.Success -> {
                    if (it.data.isNullOrEmpty()) {
                        _finishButtonVisible.value = false
                    } else {
                        _finishButtonVisible.value = true
                        _users.value = it.data!!
                    }
                }
            }
        }.launchIn(viewModelScope)
    }

    fun onUserItemClick(user: User) {
        changeActiveUser(user.id)
        _currentUserId.value = user.id
        _formTitle.value = StringResource(R.string.edit_user)
        _formFirstNameEnable.value = true
        _formLastNameEnable.value = true
        _formFirstName.value = user.firstName
        _formLastName.value = user.lastName
        retrieveUsers()
    }

    fun onSaveButtonClick() {
        viewModelScope.launch {
            when (val result = saveUser(_currentUserId.value, _formFirstName.value, _formLastName.value)) {
                is Resource.Error -> {
                    _uiEvents.send(
                        UiEvents.FailedSaveUser(result.message!!)
                    )
                }
                is Resource.Loading -> {}
                is Resource.Success -> {
                    _uiEvents.send(
                        UiEvents.SavedUserSuccessfully(result.data!!)
                    )
                    _formFirstNameEnable.value = false
                    _formLastNameEnable.value = false
                    _formTitle.value = null
                    _formFirstName.value = ""
                    _formLastName.value = ""
                    retrieveUsers()
                }
            }
        }
    }

    fun onNewUserButtonClick() {
        _currentUserId.value = null
        _formTitle.value = StringResource(R.string.add_user)
        _formFirstNameEnable.value = true
        _formLastNameEnable.value = true
        _formFirstName.value = ""
        _formLastName.value = ""
    }

    sealed class UiEvents {
        data class SavedUserSuccessfully(val message: StringResource) : UiEvents()
        data class FailedSaveUser(val message: StringResource) : UiEvents()
    }
}