package com.fernandez.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernandez.shopapp.domain.model.NotificationResult
import com.fernandez.shopapp.domain.model.Recipient
import com.fernandez.shopapp.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SendNotificationUiState(
    val form: FormState = FormState.Idle,
    val result: NotificationResult? = null,
)

@HiltViewModel
class SendNotificationViewModel @Inject constructor(
    private val repository: UserRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SendNotificationUiState())
    val state: StateFlow<SendNotificationUiState> = _state.asStateFlow()

    fun send(subject: String, message: String, recipient: Recipient) {
        if (_state.value.form == FormState.Saving) return
        _state.value = SendNotificationUiState(FormState.Saving)
        viewModelScope.launch {
            _state.value = repository.sendNotification(subject.trim(), message.trim(), recipient).fold(
                onSuccess = { SendNotificationUiState(FormState.Saved, it) },
                onFailure = { SendNotificationUiState(FormState.Error(it.message ?: "No se pudo enviar el correo")) },
            )
        }
    }
}
