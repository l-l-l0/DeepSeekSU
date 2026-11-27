package me.weishu.kernelsu.ui.component.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.overlay.OverlayLoadingDialog
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.registry.RegistryUrls
import me.weishu.kernelsu.ui.component.markdown.MarkdownContent

/**
 * COUI (ColorOS 17) loading dialog.
 *
 * Uses the COUI rotating progress dialog, which cannot be dismissed by the user: back and
 * outside taps are consumed by the dialog itself, mirroring [LoadingDialogMiuix].
 */
@Composable
fun LoadingDialogCoui(
    showDialog: MutableState<Boolean>,
) {
    OverlayLoadingDialog(
        show = showDialog.value,
        text = stringResource(R.string.processing),
    )
}

/**
 * COUI (ColorOS 17) confirmation dialog.
 *
 * The COUI dialog owns the title and message slots, so the message scrolls while the
 * [DialogButtonBar] stays pinned to the bottom edge of the panel.
 */
@Composable
fun ConfirmDialogCoui(
    visuals: ConfirmDialogVisuals,
    confirm: () -> Unit,
    dismiss: () -> Unit,
    showDialog: MutableState<Boolean>
) {
    val dismissDialog = {
        dismiss()
        showDialog.value = false
    }
    // Registry content (and any HTML, which only comes from the registry) is rendered locked down.
    val renderAsMarkdown = visuals.content != null &&
        (visuals.isRestricted || visuals.isHtml || visuals.isMarkdown)

    val customContent: (@Composable () -> Unit)? = if (renderAsMarkdown) {
        {
            MarkdownBody(
                content = visuals.content.orEmpty(),
                isMarkdown = !visuals.isHtml,
                restrictedBaseUrl = if (visuals.isRestricted) RegistryUrls.DEFAULT_BASE_URL else null,
            )
        }
    } else {
        null
    }

    OverlayDialog(
        show = showDialog.value,
        title = visuals.title,
        summary = if (renderAsMarkdown) null else visuals.content,
        onDismissRequest = dismissDialog,
        customContent = customContent,
        content = {
            DialogButtonBar(
                negative = DialogButtonBarAction(
                    text = visuals.dismiss ?: stringResource(id = android.R.string.cancel),
                    onClick = dismissDialog,
                ),
                positive = DialogButtonBarAction(
                    text = visuals.confirm ?: stringResource(id = android.R.string.ok),
                    recommended = true,
                    onClick = {
                        confirm()
                        showDialog.value = false
                    },
                ),
            )
        }
    )
}

/**
 * Renders markdown / HTML inside the COUI dialog. The dialog content slot carries no padding,
 * so the body supplies its own horizontal inset; the button bar below it stays full width.
 */
@Composable
private fun MarkdownBody(
    content: String,
    isMarkdown: Boolean,
    restrictedBaseUrl: String?,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, bottom = 8.dp),
    ) {
        MarkdownContent(
            content = content,
            isMarkdown = isMarkdown,
            restrictedBaseUrl = restrictedBaseUrl,
        )
    }
}
