package org.danakapp.danak.feature.user_management.presentation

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
import org.danakapp.danak.feature.user_management.domain.usecase.AddUser
import javax.inject.Inject

@HiltViewModel
class AddUserViewModel @Inject constructor(
    private val addUser: AddUser
) : ViewModel() {
    private val _addUserUiEvents = Channel<AddUserUiEvents>()
    val addUserUiEvents = _addUserUiEvents.receiveAsFlow()

    private val _formFirstName = MutableStateFlow("")
    val formFirstName = _formFirstName.asStateFlow()

    private val _formLastName = MutableStateFlow("")
    val formLastName = _formLastName.asStateFlow()

    val formSaveButtonEnable =
        _formFirstName.combineTransform(_formLastName) { firstName, lastName ->
            emit(firstName.isNotBlank() && lastName.isNotBlank())
        }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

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
        viewModelScope.launch {
            when (addUser(_formFirstName.value, _formLastName.value)) {
                AddUser.State.UserCreated -> {
                    _addUserUiEvents.send(
                        AddUserUiEvents.SavedUserSuccessfully(R.string.user_created)
                    )
                }

                AddUser.State.UserAlreadyExist -> {
                    _addUserUiEvents.send(
                        AddUserUiEvents.FailedSaveUser(R.string.error_user_already_exist)
                    )
                }

                is AddUser.State.Failed -> {
                    _addUserUiEvents.send(
                        AddUserUiEvents.FailedSaveUser(R.string.error_save_user)
                    )
                }
            }
        }
    }

    sealed class AddUserUiEvents {
        data class SavedUserSuccessfully(val messageId: Int) : AddUserUiEvents()
        data class FailedSaveUser(val messageId: Int) : AddUserUiEvents()
    }
}