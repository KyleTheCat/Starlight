package dev.kylethecat.starlight.ui.utils

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Shows a snackbar with an optional Undo action. It runs on an app-wide scope, so Undo still
 * works after the list row that triggered it has scrolled out of composition.
 */
class UndoController(
    private val host: SnackbarHostState,
    val scope: CoroutineScope,
) {
    fun show(
        message: String,
        undoLabel: String?,
        onUndo: () -> Unit = {},
    ) {
        scope.launch {
            host.currentSnackbarData?.dismiss()
            val result =
                host.showSnackbar(
                    message = message,
                    actionLabel = undoLabel,
                    duration = SnackbarDuration.Short,
                )
            if (result == SnackbarResult.ActionPerformed) onUndo()
        }
    }
}

val LocalUndoController = staticCompositionLocalOf<UndoController> { error("No UndoController provided") }
