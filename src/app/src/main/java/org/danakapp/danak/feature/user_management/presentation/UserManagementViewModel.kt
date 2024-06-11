package org.danakapp.danak.feature.user_management.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combineTransform
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.R
import org.danakapp.danak.feature.user_management.domain.model.User
import org.danakapp.danak.feature.user_management.domain.model.UserWithActiveness
import org.danakapp.danak.feature.user_management.domain.usecase.ChangeActiveUser
import org.danakapp.danak.feature.user_management.domain.usecase.CheckDeviceRegistered
import org.danakapp.danak.feature.user_management.domain.usecase.GetUsers
import org.danakapp.danak.feature.user_management.domain.usecase.RegisterDevice
import org.danakapp.danak.feature.user_management.domain.usecase.SaveUser
import javax.inject.Inject


/**
 * The UserManagementViewModel class is a ViewModel used for managing user-related functionality.
 *
 * @param getUsers The GetUsers use case for retrieving user data.
 * @param changeActiveUser The ChangeActiveUser use case for changing the active user.
 * @param saveUser The SaveUser use case for saving user data.
 *
 */
@HiltViewModel
class UserManagementViewModel @Inject constructor(
    private val getUsers: GetUsers,
    private val changeActiveUser: ChangeActiveUser,
    private val saveUser: SaveUser,
    private val checkDeviceRegistered: CheckDeviceRegistered,
    private val registerDevice: RegisterDevice
) : ViewModel() {
    private val _uiEvents = Channel<UiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    private val _users = MutableStateFlow(emptyList<UserWithActiveness>())
    val users = _users.asStateFlow()

    private val _currentUserId = MutableStateFlow<Long?>(null)

    private val _formTitle = MutableStateFlow<Int?>(null)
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
     * Retrieves the users data.
     */
    fun retrieveUsers() {
        getUsers().onEach {
            when (it) {
                is GetUsers.State.Succeed -> {
                    if (it.users.isEmpty()) {
                        _finishButtonVisible.value = false
                    } else {
                        _finishButtonVisible.value = true
                        _users.value = it.users
                    }
                }

                GetUsers.State.Loading -> {}
                is GetUsers.State.Failed -> {}
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Handles the click event when a user item is clicked.
     *
     * @param user The user object that was clicked.
     *
     */
    fun onUserItemClick(user: User) {
        when (changeActiveUser(user.id)) {
            ChangeActiveUser.State.Succeed -> {
                _currentUserId.value = user.id
                _formTitle.value = R.string.edit_user
                _formFirstNameEnable.value = true
                _formLastNameEnable.value = true
                _formFirstName.value = user.firstName
                _formLastName.value = user.lastName
                retrieveUsers()
            }

            is ChangeActiveUser.State.Failed -> {}
        }
    }

    /**
     * Handles the click event when the save button is clicked.
     */
    fun onSaveButtonClick() {
        viewModelScope.launch {
            when (saveUser(_currentUserId.value, _formFirstName.value, _formLastName.value)) {
                SaveUser.State.UserCreated -> {
                    _uiEvents.send(
                        UiEvents.SavedUserSuccessfully(R.string.user_created)
                    )
                    _formFirstNameEnable.value = false
                    _formLastNameEnable.value = false
                    _formTitle.value = null
                    _formFirstName.value = ""
                    _formLastName.value = ""
                    retrieveUsers()
                }

                SaveUser.State.UserUpdated -> {
                    _uiEvents.send(
                        UiEvents.SavedUserSuccessfully(R.string.user_updated)
                    )
                    _formFirstNameEnable.value = false
                    _formLastNameEnable.value = false
                    _formTitle.value = null
                    _formFirstName.value = ""
                    _formLastName.value = ""
                    retrieveUsers()
                }

                SaveUser.State.UserAlreadyExist -> {
                    _uiEvents.send(
                        UiEvents.FailedSaveUser(R.string.error_user_already_exist)
                    )
                }

                is SaveUser.State.Failed -> {
                    _uiEvents.send(
                        UiEvents.FailedSaveUser(R.string.error_save_user)
                    )
                }
            }
        }
    }

    /**
     * Handles the click event when the "New User" button is clicked.
     */
    fun onNewUserButtonClick() {
        _currentUserId.value = null
        _formTitle.value = R.string.add_user
        _formFirstNameEnable.value = true
        _formLastNameEnable.value = true
        _formFirstName.value = ""
        _formLastName.value = ""
    }

    fun onHiddenBoxClick(androidId: String) {
        viewModelScope.launch {
            when (val result = checkDeviceRegistered(androidId)) {
                CheckDeviceRegistered.State.DeviceNotRegistered -> {
                    _uiEvents.send(UiEvents.DeviceNotRegistered)
                }

                is CheckDeviceRegistered.State.DeviceRegistered -> {
                    _uiEvents.send(UiEvents.DeviceAlreadyRegistered(result.deviceId))
                }

                is CheckDeviceRegistered.State.Error -> {
                    _uiEvents.send(UiEvents.FailedRegisterDevice(result.errorMessage ?: "خطا"))
                }
            }
        }
    }

    fun registerDeviceInServer(password: String, androidId: String) {
        viewModelScope.launch {
            if (password.startsWith(BuildConfig.REGISTER_PASSWORD)) {
                val deviceId = password.substringAfter(BuildConfig.REGISTER_PASSWORD)
                when (val result = registerDevice(deviceId, androidId)) {
                    RegisterDevice.State.DeviceRegistered -> {
                        _uiEvents.send(UiEvents.DeviceRegistered)
                    }

                    is RegisterDevice.State.Error -> {
                        _uiEvents.send(UiEvents.FailedRegisterDevice(result.errorMessage ?: "خطا"))
                    }
                }
            }
        }
    }

    sealed class UiEvents {
        data class SavedUserSuccessfully(val messageId: Int) : UiEvents()
        data class FailedSaveUser(val messageId: Int) : UiEvents()
        object DeviceNotRegistered : UiEvents()
        data class DeviceAlreadyRegistered(val deviceId: String) : UiEvents()
        object DeviceRegistered : UiEvents()
        data class FailedRegisterDevice(val message: String) : UiEvents()
    }
}