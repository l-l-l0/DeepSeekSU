package me.weishu.kernelsu.ui.webui

import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.window.WindowDialog
import me.weishu.kernelsu.R

/**
 * COUI (ColorOS 17) handler for the WebUI's JavaScript dialogs (alert / confirm / prompt).
 *
 * The module WebUI runs in its own activity that composes no COUI
 * [io.github.suqi8.coui.kmp.basic.Scaffold], so an `overlay.OverlayDialog` would register itself
 * with a popup host nothing provides and never show. [WindowDialog] is COUI's window-level dialog
 * for exactly that case; as a real dialog window it also stacks above the Android WebView the page
 * is drawn in.
 *
 * The message goes to the dialog's own `summary` slot so long JavaScript messages scroll inside the
 * panel while [DialogButtonBar] stays pinned to the bottom.
 */
@Composable
fun HandleWebUIEventCoui(
    webUIState: WebUIState,
    fileLauncher: ActivityResultLauncher<Intent>
) {
    when (val event = webUIState.uiEvent) {
        is WebUIEvent.ShowAlert -> {
            val showDialog = remember(event) { mutableStateOf(true) }
            WindowDialog(
                show = showDialog.value,
                summary = event.message,
                content = {
                    DialogButtonBar(
                        negative = null,
                        positive = DialogButtonBarAction(
                            text = stringResource(R.string.confirm),
                            recommended = true,
                            onClick = {
                                webUIState.onAlertResult()
                                showDialog.value = false
                            },
                        ),
                    )
                }
            )
        }

        is WebUIEvent.ShowConfirm -> {
            val showDialog = remember(event) { mutableStateOf(true) }
            WindowDialog(
                show = showDialog.value,
                summary = event.message,
                onDismissRequest = { webUIState.onConfirmResult(false) },
                content = {
                    DialogButtonBar(
                        negative = DialogButtonBarAction(
                            text = stringResource(android.R.string.cancel),
                            onClick = {
                                webUIState.onConfirmResult(false)
                                showDialog.value = false
                            },
                        ),
                        positive = DialogButtonBarAction(
                            text = stringResource(R.string.confirm),
                            recommended = true,
                            onClick = {
                                webUIState.onConfirmResult(true)
                                showDialog.value = false
                            },
                        ),
                    )
                }
            )
        }

        is WebUIEvent.ShowPrompt -> {
            val showDialog = remember(event) { mutableStateOf(true) }
            var text by remember(event) { mutableStateOf(event.defaultValue) }
            WindowDialog(
                show = showDialog.value,
                summary = event.message,
                onDismissRequest = { webUIState.onPromptResult(null) },
                // COUI pads the built-in slots but not this one, so the field brings its own inset.
                customContent = {
                    TextField(
                        value = text,
                        onValueChange = { text = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        singleLine = true,
                    )
                },
                content = {
                    DialogButtonBar(
                        negative = DialogButtonBarAction(
                            text = stringResource(android.R.string.cancel),
                            onClick = {
                                webUIState.onPromptResult(null)
                                showDialog.value = false
                            },
                        ),
                        positive = DialogButtonBarAction(
                            text = stringResource(R.string.confirm),
                            recommended = true,
                            onClick = {
                                webUIState.onPromptResult(text)
                                showDialog.value = false
                            },
                        ),
                    )
                }
            )
        }

        is WebUIEvent.ShowFileChooser -> {
            LaunchedEffect(event) {
                try {
                    fileLauncher.launch(event.intent)
                } catch (_: Exception) {
                    webUIState.onFileChooserResult(null)
                }
            }
        }

        else -> {}
    }
}
