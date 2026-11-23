package com.ofirtal.shabbatalarm.ui.common

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** How long an "Undo" message stays: 5 seconds. */
private const val UNDO_MESSAGE_MILLIS = 5_000L

/**
 * Shows a message with an "Undo" button for 5 seconds.
 * Calls [onUndo] only if the user taps Undo.
 */
suspend fun SnackbarHostState.showWithUndo(
    message: String,
    undoLabel: String,
    onUndo: () -> Unit,
) {
    currentSnackbarData?.dismiss() // only one message at a time
    coroutineScope {
        // The built-in lengths are 4 seconds (Short) or 10 (Long), so for 5 seconds
        // we show it with no time limit and close it ourselves.
        val timer = launch {
            delay(UNDO_MESSAGE_MILLIS)
            currentSnackbarData?.dismiss()
        }
        val result = showSnackbar(
            message = message,
            actionLabel = undoLabel,
            duration = SnackbarDuration.Indefinite,
        )
        // The message is gone (Undo tapped, or the 5 seconds passed): stop the timer.
        // Important, so an old timer never closes a newer message.
        timer.cancel()
        if (result == SnackbarResult.ActionPerformed) {
            onUndo()
        }
    }
}
