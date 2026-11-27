package me.weishu.kernelsu.ui.component.choosekmidialog

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.preference.CheckboxLocation
import io.github.suqi8.coui.kmp.preference.CheckboxPreference
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.util.getCurrentKmi
import me.weishu.kernelsu.ui.util.getSupportedKmis

/**
 * COUI (ColorOS 17) KMI picker.
 *
 * Mirrors [ChooseKmiDialogMiuix]. COUI dialogs own the title and summary slots and their content
 * slot carries no padding, so the list supplies its own horizontal inset while the
 * [DialogButtonBar] stays pinned to the bottom edge of the panel. The dialog height cap is aligned
 * with the other COUI list dialogs in this port.
 */
@Composable
fun ChooseKmiDialogCoui(
    show: Boolean,
    onDismissRequest: () -> Unit,
    onSelected: (String?) -> Unit
) {
    val supportedKMIs by produceState(initialValue = emptyList()) {
        value = getSupportedKmis()
    }
    val currentKmi by produceState(initialValue = "") {
        value = getCurrentKmi()
    }
    val currentSelection = rememberSaveable(currentKmi) { mutableStateOf(currentKmi) }

    // Dismissing keeps the pending selection for the next time the dialog opens.
    val cancel = {
        onDismissRequest()
        currentSelection.value = currentKmi
    }

    OverlayDialog(
        show = show,
        title = stringResource(R.string.select_kmi),
        summary = stringResource(R.string.current_kmi, currentKmi.let { it.ifBlank { "Unknown" } }),
        onDismissRequest = cancel,
        content = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .padding(horizontal = 24.dp),
            ) {
                items(supportedKMIs) { kmi ->
                    CheckboxPreference(
                        title = kmi,
                        summary = if (kmi == currentKmi) stringResource(R.string.current_device_kmi) else null,
                        checkboxLocation = CheckboxLocation.End,
                        insideMargin = PaddingValues(vertical = 12.dp),
                        checked = currentSelection.value == kmi,
                        holdDownState = currentSelection.value == kmi,
                        onCheckedChange = { _ ->
                            currentSelection.value = kmi
                        },
                    )
                }
            }
            DialogButtonBar(
                negative = DialogButtonBarAction(
                    text = stringResource(android.R.string.cancel),
                    onClick = cancel,
                ),
                positive = DialogButtonBarAction(
                    text = stringResource(R.string.confirm),
                    enabled = supportedKMIs.contains(currentSelection.value),
                    recommended = true,
                    onClick = {
                        onSelected(currentSelection.value)
                        onDismissRequest()
                    },
                ),
            )
        },
    )
}
