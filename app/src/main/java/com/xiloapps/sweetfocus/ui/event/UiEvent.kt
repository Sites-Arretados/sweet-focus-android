package com.xiloapps.sweetfocus.ui.event

sealed class UiEvent {
    data class ShowSnackbar(
        val messageRes: Int? = null,
        val message: String? = null,
        val messageArgs: List<Any> = emptyList(),
        val type: SnackbarType = SnackbarType.SUCCESS,
        val actionLabelRes: Int? = null,
        val actionLabel: String? = null
    ) : UiEvent()
}

enum class SnackbarType {
    SUCCESS,
    ERROR,
    DELETE
}
