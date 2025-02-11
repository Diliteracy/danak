package org.danakapp.danak.feature.user_management.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combineTransform
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.danakapp.danak.R
import org.danakapp.danak.feature.user_management.domain.usecase.GetUserInfo
import org.danakapp.danak.feature.user_management.domain.usecase.UpdateUser
import javax.inject.Inject

@HiltViewModel
class EditUserViewModel @Inject constructor(
    private val updateUser: UpdateUser,
    private val getUserInfo: GetUserInfo,
    private val stateHandle: SavedStateHandle
) : ViewModel() {
    private val _editUserUiEvents = Channel<EditUserUiEvents>()
    val editUserUiEvents = _editUserUiEvents.receiveAsFlow()

    private val _formFirstName = MutableStateFlow("")
    val formFirstName = _formFirstName.asStateFlow()

    private val _formLastName = MutableStateFlow("")
    val formLastName = _formLastName.asStateFlow()

    val formSaveButtonEnable =
        _formFirstName.combineTransform(_formLastName) { firstName, lastName ->
            emit(firstName.isNotBlank() && lastName.isNotBlank())
        }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /**
     * Retrieves user info from its id.
     */
    fun retrieveUserInfo() {
        val userId = stateHandle.get<Long>("userId")
        viewModelScope.launch {
            if (userId == null) {
                _editUserUiEvents.send(EditUserUiEvents.FailedRetrieveUserData)
                return@launch
            }
            when (val result = getUserInfo(userId)) {
                is GetUserInfo.State.Succeed -> {
                    _formFirstName.value = result.user.firstName
                    _formLastName.value = result.user.lastName
                }

                GetUserInfo.State.UserNotFound,
                is GetUserInfo.State.Failed -> {
                    _editUserUiEvents.send(EditUserUiEvents.FailedRetrieveUserData)
                }
            }
        }
    }

    /**
     * Sets the first name value for the form.
     *
     * @param firstName The first name to be set.
     */
    fun setFirstName(firstName: String) {
        _formFirstName.value = firstName
    }

    /**
     * Sets the last name value for the form.
     *
     * @param lastName The last name to be set.
     */
    fun setLastName(lastName: String) {
        _formLastName.value = lastName
    }

    /**
     * Handles the click event when the save button is clicked.
     */
    fun onSaveButtonClick() {
        val userId = stateHandle.get<Long>("userId")
        viewModelScope.launch {
            if (userId == null) {
                _editUserUiEvents.send(EditUserUiEvents.FailedRetrieveUserData)
                return@launch
            }
            when (updateUser(userId, _formFirstName.value, _formLastName.value)) {
                UpdateUser.State.UserUpdated -> {
                    _editUserUiEvents.send(
                        EditUserUiEvents.SavedUserSuccessfully(R.string.user_updated)
                    )
                }

                UpdateUser.State.UserAlreadyExist -> {
                    _editUserUiEvents.send(
                        EditUserUiEvents.FailedSaveUser(R.string.error_user_already_exist)
                    )
                }

                is UpdateUser.State.Failed -> {
                    _editUserUiEvents.send(
                        EditUserUiEvents.FailedSaveUser(R.string.error_save_user)
                    )
                }
            }
        }
    }

    sealed class EditUserUiEvents {
        data class SavedUserSuccessfully(val messageId: Int) : EditUserUiEvents()
        data class FailedSaveUser(val messageId: Int) : EditUserUiEvents()
        object FailedRetrieveUserData : EditUserUiEvents()
    }
}