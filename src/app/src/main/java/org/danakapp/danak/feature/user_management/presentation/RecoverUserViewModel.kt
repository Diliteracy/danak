package org.danakapp.danak.feature.user_management.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import org.danakapp.danak.R
import org.danakapp.danak.feature.user_management.domain.usecase.RecoverUser
import javax.inject.Inject

@HiltViewModel
class RecoverUserViewModel @Inject constructor(
    private val recoverUser: RecoverUser
) : ViewModel() {
    private val _recoverUserUiEvents = Channel<RecoverUserUiEvents>()
    val recoverUserUiEvents = _recoverUserUiEvents.receiveAsFlow()

    private val _formRecoveryPhrase = MutableStateFlow("")
    val formRecoveryPhrase = _formRecoveryPhrase.asStateFlow()

    private val _isRecoveryLoading = MutableStateFlow(false)
    val isRecoveryLoading = _isRecoveryLoading.asStateFlow()

    val formRecoverButtonEnable = _formRecoveryPhrase.map { it.isNotBlank() }

    /**
     * Sets the recovery phrase value for the form.
     *
     * @param recoveryPhrase The recovery phrase to be set.
     */
    fun setRecoveryPhrase(recoveryPhrase: String) {
        _formRecoveryPhrase.value = recoveryPhrase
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
                    _formRecoveryPhrase.value = ""
                    _isRecoveryLoading.value = true
                }

                is RecoverUser.State.Failed -> {
                    _formRecoveryPhrase.value = ""
                    _isRecoveryLoading.value = false
                    _recoverUserUiEvents.send(
                        RecoverUserUiEvents.FailedRecoverUser(R.string.error_recovering_user)
                    )
                }

                is RecoverUser.State.InvalidRecoveryPhrase -> {
                    _formRecoveryPhrase.value = ""
                    _isRecoveryLoading.value = false
                    _recoverUserUiEvents.send(
                        RecoverUserUiEvents.FailedRecoverUser(R.string.error_recovery_phrase_invalid)
                    )
                }

                is RecoverUser.State.UserReplaced -> {
                    _formRecoveryPhrase.value = ""
                    _isRecoveryLoading.value = false
                    _recoverUserUiEvents.send(
                        RecoverUserUiEvents.RecoveredUserSuccessfully(
                            R.string.user_recovered_old_one_renamed,
                            state.firstName,
                            state.lastName
                        )
                    )
                }

                is RecoverUser.State.UserUpdated -> {
                    _formRecoveryPhrase.value = ""
                    _isRecoveryLoading.value = false
                    _recoverUserUiEvents.send(
                        RecoverUserUiEvents.RecoveredUserSuccessfully(
                            R.string.user_recovered,
                            state.firstName,
                            state.lastName
                        )
                    )
                }

                is RecoverUser.State.UserRecovered -> {
                    _formRecoveryPhrase.value = ""
                    _isRecoveryLoading.value = false
                    _recoverUserUiEvents.send(
                        RecoverUserUiEvents.RecoveredUserSuccessfully(
                            R.string.user_recovered,
                            state.firstName,
                            state.lastName
                        )
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    sealed class RecoverUserUiEvents {
        data class FailedRecoverUser(val messageId: Int) : RecoverUserUiEvents()
        data class RecoveredUserSuccessfully(
            val messageId: Int,
            val userFirstName: String,
            val userLastName: String
        ) : RecoverUserUiEvents()
    }
}