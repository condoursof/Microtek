package com.csplmrepair.microtek.ui.base.activity

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.BufferOverflow


open class BaseVM : ViewModel() {

    private val _loading = MutableSharedFlow<Boolean>(
        replay = 1, // Keep the latest loading state
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    private val _uiEvent = MutableSharedFlow<UiEvent>(
        replay = 0, // One-time events
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    val loading: SharedFlow<Boolean> = _loading
    val uiEvent: SharedFlow<UiEvent> = _uiEvent

    fun setLoader(value: Boolean = false) { _loading.tryEmit(value) }

    fun showError(message: String = "Facing issue, please try again later!!") { _uiEvent.tryEmit(UiEvent.Error(message)) }

    fun showMessage(message: String = "Something went wrong, please try again later!!") { _uiEvent.tryEmit(UiEvent.Message(message)) }

    sealed class UiEvent {
        data class Error(val message: String) : UiEvent()
        data class Message(val message: String) : UiEvent()
    }

    override fun onCleared() {
        super.onCleared()

    }
}
