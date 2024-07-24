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
import kotlinx.coroutines.flow.map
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
import org.danakapp.danak.feature.user_management.domain.usecase.RecoverUser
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
    private val registerDevice: RegisterDevice,
    private val recoverUser: RecoverUser
) : ViewModel() {
    private val _registerDeviceUiEvents = Channel<RegisterDeviceUiEvents>()
    val registerDeviceUiEvents = _registerDeviceUiEvents.receiveAsFlow()

    private val _addEditUserUiEvents = Channel<AddEditUserUiEvents>()
    val addEditUserUiEvents = _addEditUserUiEvents.receiveAsFlow()

    private val _recoveryUserUiEvents = Channel<RecoveryUserUiEvents>()
    val recoveryUserUiEvents = _recoveryUserUiEvents.receiveAsFlow()

    private val _users = MutableStateFlow(emptyList<UserWithActiveness>())
    val users = _users.asStateFlow()

    private val _formFirstName = MutableStateFlow("")
    val formFirstName = _formFirstName.asStateFlow()

    private val _formLastName = MutableStateFlow("")
    val formLastName = _formLastName.asStateFlow()

    private val _formRecoveryPhrase = MutableStateFlow("")
    val formRecoveryPhrase = _formRecoveryPhrase.asStateFlow()

    private val _isRecoveryLoading = MutableStateFlow(false)
    val isRecoveryLoading = _isRecoveryLoading.asStateFlow()

    val formSaveButtonEnable =
        _formFirstName.combineTransform(_formLastName) { firstName, lastName ->
            emit(firstName.isNotBlank() && lastName.isNotBlank())
        }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val formRecoverButtonEnable = _formRecoveryPhrase.map { it.isNotBlank() }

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
     * Sets the recovery phrase value for the form.
     *
     * @param recoveryPhrase The recovery phrase to be set.
     */
    fun setRecoveryPhrase(recoveryPhrase: String) {
        _formRecoveryPhrase.value = recoveryPhrase
    }

    /**
     * Resets form to initial values.
     */
    fun resetForm() {
        _formFirstName.value = ""
        _formLastName.value = ""
        _formRecoveryPhrase.value = ""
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
                retrieveUsers()
            }

            is ChangeActiveUser.State.Failed -> {}
        }
    }

    /**
     * Handles the click event when the save button is clicked.
     *
     * @param userId the user id that changes will be saved for it.
     * Defaults to null, which will cause a new user to be created.
     */
    fun onSaveButtonClick(userId: Long? = null) {
        viewModelScope.launch {
            when (saveUser(userId, _formFirstName.value, _formLastName.value)) {
                SaveUser.State.UserCreated -> {
                    _addEditUserUiEvents.send(
                        AddEditUserUiEvents.SavedUserSuccessfully(R.string.user_created)
                    )
                    resetForm()
                    retrieveUsers()
                }

                SaveUser.State.UserUpdated -> {
                    _addEditUserUiEvents.send(
                        AddEditUserUiEvents.SavedUserSuccessfully(R.string.user_updated)
                    )
                    resetForm()
                    retrieveUsers()
                }

                SaveUser.State.UserAlreadyExist -> {
                    _addEditUserUiEvents.send(
                        AddEditUserUiEvents.FailedSaveUser(R.string.error_user_already_exist)
                    )
                }

                is SaveUser.State.Failed -> {
                    _addEditUserUiEvents.send(
                        AddEditUserUiEvents.FailedSaveUser(R.string.error_save_user)
                    )
                }
            }
        }
    }

    /**
     * Handles the click event when the recover button is clicked.
     *
     * @param androidId The android id of this device.
     */
    fun onRecoverButtonClick(androidId: String) {
        recoverUser(_formRecoveryPhrase.value, androidId).onEach { state ->
            when (state) {
                RecoverUser.State.Loading -> {
                    resetForm()
                    _isRecoveryLoading.value = true
                }

                is RecoverUser.State.Failed -> {
                    resetForm()
                    _isRecoveryLoading.value = false
                    _recoveryUserUiEvents.send(
                        RecoveryUserUiEvents.FailedRecoverUser(R.string.error_recovering_user)
                    )
                }

                is RecoverUser.State.InvalidRecoveryPhrase -> {
                    resetForm()
                    _isRecoveryLoading.value = false
                    _recoveryUserUiEvents.send(
                        RecoveryUserUiEvents.FailedRecoverUser(R.string.error_recovery_phrase_invalid)
                    )
                }

                is RecoverUser.State.UserReplaced -> {
                    resetForm()
                    _isRecoveryLoading.value = false
                    _recoveryUserUiEvents.send(
                        RecoveryUserUiEvents.RecoveredUserSuccessfully(
                            R.string.user_recovered_old_one_renamed,
                            state.firstName,
                            state.lastName
                        )
                    )
                    retrieveUsers()
                }

                is RecoverUser.State.UserUpdated -> {
                    resetForm()
                    _isRecoveryLoading.value = false
                    _recoveryUserUiEvents.send(
                        RecoveryUserUiEvents.RecoveredUserSuccessfully(
                            R.string.user_recovered,
                            state.firstName,
                            state.lastName
                        )
                    )
                    retrieveUsers()
                }

                is RecoverUser.State.UserRecovered -> {
                    resetForm()
                    _isRecoveryLoading.value = false
                    _recoveryUserUiEvents.send(
                        RecoveryUserUiEvents.RecoveredUserSuccessfully(
                            R.string.user_recovered,
                            state.firstName,
                            state.lastName
                        )
                    )
                    retrieveUsers()
                }
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Retrieves user info from its Id.
     */
    fun retrieveUserInfo(userId: Long): User? {
        retrieveUsers()
        return _users.value.find {
            it.user.id == userId
        }?.user
    }

    fun onHiddenBoxClick(androidId: String) {
        viewModelScope.launch {
            when (val result = checkDeviceRegistered(androidId)) {
                CheckDeviceRegistered.State.DeviceNotRegistered -> {
                    _registerDeviceUiEvents.send(RegisterDeviceUiEvents.DeviceNotRegistered)
                }

                is CheckDeviceRegistered.State.DeviceRegistered -> {
                    _registerDeviceUiEvents.send(
                        RegisterDeviceUiEvents.DeviceAlreadyRegistered(
                            result.deviceId
                        )
                    )
                }

                is CheckDeviceRegistered.State.Error -> {
                    _registerDeviceUiEvents.send(
                        RegisterDeviceUiEvents.FailedRegisterDevice(
                            result.errorMessage ?: "خطا"
                        )
                    )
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
                        _registerDeviceUiEvents.send(RegisterDeviceUiEvents.DeviceRegistered)
                    }

                    is RegisterDevice.State.Error -> {
                        _registerDeviceUiEvents.send(
                            RegisterDeviceUiEvents.FailedRegisterDevice(
                                result.errorMessage ?: "خطا"
                            )
                        )
                    }
                }
            }
        }
    }

    sealed class RegisterDeviceUiEvents {
        object DeviceNotRegistered : RegisterDeviceUiEvents()
        data class DeviceAlreadyRegistered(val deviceId: String) : RegisterDeviceUiEvents()
        object DeviceRegistered : RegisterDeviceUiEvents()
        data class FailedRegisterDevice(val message: String) : RegisterDeviceUiEvents()
    }

    sealed class AddEditUserUiEvents {
        data class SavedUserSuccessfully(val messageId: Int) : AddEditUserUiEvents()
        data class FailedSaveUser(val messageId: Int) : AddEditUserUiEvents()
    }

    sealed class RecoveryUserUiEvents {
        data class FailedRecoverUser(val messageId: Int) : RecoveryUserUiEvents()
        data class RecoveredUserSuccessfully(
            val messageId: Int,
            val userFirstName: String,
            val userLastName: String
        ) : RecoveryUserUiEvents()
    }
}