package com.xiloapps.sweetfocus.ui.event

sealed class UiEvent {
    data class ShowSnackbar(
        val message: String,
        val type: SnackbarType = SnackbarType.SUCCESS,
        val actionLabel: String? = null
    ) : UiEvent()
}

enum class SnackbarType {
    SUCCESS,
    ERROR,
    DELETE
}
