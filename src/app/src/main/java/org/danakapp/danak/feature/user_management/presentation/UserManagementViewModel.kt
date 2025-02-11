package org.danakapp.danak.feature.user_management.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.feature.user_management.domain.model.UserWithActiveness
import org.danakapp.danak.feature.user_management.domain.usecase.ChangeActiveUser
import org.danakapp.danak.feature.user_management.domain.usecase.CheckDeviceRegistered
import org.danakapp.danak.feature.user_management.domain.usecase.GetNonArchivedUsers
import org.danakapp.danak.feature.user_management.domain.usecase.RegisterDevice
import javax.inject.Inject


/**
 * The UserManagementViewModel class is a ViewModel used for managing user-related functionality.
 */
@HiltViewModel
class UserManagementViewModel @Inject constructor(
    private val getNonArchivedUsers: GetNonArchivedUsers,
    private val changeActiveUser: ChangeActiveUser,
    private val checkDeviceRegistered: CheckDeviceRegistered,
    private val registerDevice: RegisterDevice
) : ViewModel() {
    private val _registerDeviceUiEvents = Channel<RegisterDeviceUiEvents>()
    val registerDeviceUiEvents = _registerDeviceUiEvents.receiveAsFlow()

    private val _users = MutableStateFlow(emptyList<UserWithActiveness>())
    val users = _users.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val finishButtonVisible = users.mapLatest { userList ->
        userList.any { it.isActive }
    }

    /**
     * Retrieves the users data.
     */
    fun retrieveUsers() {
        getNonArchivedUsers().onEach { state ->
            when (state) {
                is GetNonArchivedUsers.State.Succeed -> {
                    _users.value = state.users
                }

                GetNonArchivedUsers.State.Loading -> {}
                is GetNonArchivedUsers.State.Failed -> {}
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Handles the click event when a user item is clicked.
     *
     * @param userId The id of the user that was clicked.
     *
     */
    fun onUserItemClick(userId: Long) {
        when (changeActiveUser(userId)) {
            ChangeActiveUser.State.Succeed -> {}
            is ChangeActiveUser.State.Failed -> {}
        }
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
}