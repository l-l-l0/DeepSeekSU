package me.weishu.kernelsu.ui.screen.flash

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.suqi8.coui.kmp.basic.FloatingActionButton
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.InfiniteProgressIndicator
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.SmallTopAppBar
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.icon.extended.Share
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import kotlinx.coroutines.delay
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.KeyEventBlocker

/**
 * @author weishu
 * @date 2023/1/1.
 */

/** Same countdown as [JAILBREAK_WARNING_COUNTDOWN] in the shared Miuix/Material helper. */
private const val JAILBREAK_WARNING_COUNTDOWN = 10

// Lets you flash modules sequentially when mutiple zipUris are selected
@Composable
fun FlashScreenCoui(
    state: FlashUiState,
    actions: FlashScreenActions,
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopBar(
                state.flashingStatus,
                onBack = actions.onBack,
                onSave = actions.onSaveLog,
            )
        },
        floatingActionButton = {
            if (state.flashingStatus == FlashingStatus.SUCCESS) {
                val isRebootAction = state.showRebootAction
                FloatingActionButton(
                    modifier = Modifier
                        .padding(
                            // COUI Scaffold already keeps the FAB 12dp off the edges (FabSpacing).
                            bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                                    WindowInsets.captionBar.asPaddingValues().calculateBottomPadding() + 8.dp,
                            end = 8.dp
                        )
                        .border(0.05.dp, colorScheme.outline.copy(alpha = 0.5f), CircleShape),
                    onClick = {
                        if (!state.actionInProgress) {
                            if (isRebootAction) actions.onReboot() else actions.onClose()
                        }
                    },
                    shadowElevation = 0.dp,
                    content = {
                        if (state.actionInProgress) {
                            InfiniteProgressIndicator(color = colorScheme.onPrimary)
                        } else {
                            Icon(
                                if (isRebootAction) Icons.Rounded.Refresh else Icons.Rounded.Close,
                                if (isRebootAction) stringResource(id = state.rebootLabelRes) else stringResource(id = R.string.close),
                                Modifier.size(40.dp),
                                tint = colorScheme.onPrimary
                            )
                        }
                    },
                )
            }
        },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal)
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        KeyEventBlocker {
            it.key == Key.VolumeDown || it.key == Key.VolumeUp
        }

        // COUI dialogs render inside a COUI Scaffold content scope; the shared
        // [JailbreakFlashWarningDialog] is a Material alert, so this page carries the COUI version.
        if (state.showJailbreakWarning) {
            JailbreakFlashWarningDialogCoui(
                onConfirm = actions.onConfirmJailbreakWarning,
                onDismiss = actions.onDismissJailbreakWarning,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize(1f)
                .scrollEndHaptic()
                .padding(
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    end = innerPadding.calculateEndPadding(layoutDirection),
                )
                .verticalScroll(scrollState),
        ) {
            LaunchedEffect(state.text) {
                scrollState.animateScrollTo(scrollState.maxValue)
            }
            Spacer(Modifier.height(innerPadding.calculateTopPadding()))
            Text(
                modifier = Modifier.padding(8.dp),
                text = state.text,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
            )
            Spacer(
                Modifier.height(
                    12.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                            WindowInsets.captionBar.asPaddingValues().calculateBottomPadding()
                )
            )
        }
    }
}

@Composable
private fun TopBar(
    status: FlashingStatus,
    onBack: () -> Unit = {},
    onSave: () -> Unit = {},
) {
    // COUI TopAppBar is a collapsing large-title bar; SmallTopAppBar is its fixed-height
    // counterpart and matches the plain Miuix title bar this page used to have.
    SmallTopAppBar(
        title = stringResource(
            when (status) {
                FlashingStatus.FLASHING -> R.string.flashing
                FlashingStatus.SUCCESS -> R.string.flash_success
                FlashingStatus.FAILED -> R.string.flash_failed
            }
        ),
        color = colorScheme.backgroundWithCard,
        navigationIcon = {
            IconButton(
                onClick = onBack
            ) {
                val layoutDirection = LocalLayoutDirection.current
                Icon(
                    modifier = Modifier.graphicsLayer {
                        if (layoutDirection == LayoutDirection.Rtl) scaleX = -1f
                    },
                    imageVector = COUIIcons.Back,
                    contentDescription = null,
                    tint = colorScheme.labelPrimary
                )
            }
        },
        actions = {
            IconButton(
                onClick = onSave
            ) {
                Icon(
                    imageVector = COUIIcons.Share,
                    contentDescription = stringResource(id = R.string.save_log),
                    tint = colorScheme.labelPrimary
                )
            }
        },
    )
}

/**
 * COUI (ColorOS 17) copy of the shared jailbreak flash warning.
 *
 * The confirm action counts down before it becomes available, which the COUI dialog expresses with
 * a disabled [DialogButtonBarAction] instead of a Material text button.
 */
@Composable
private fun JailbreakFlashWarningDialogCoui(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    var countdown by remember { mutableIntStateOf(JAILBREAK_WARNING_COUNTDOWN) }

    LaunchedEffect(Unit) {
        while (countdown > 0) {
            delay(1000)
            countdown--
        }
    }

    OverlayDialog(
        show = true,
        title = stringResource(android.R.string.dialog_alert_title),
        summary = stringResource(R.string.jailbreak_flash_warning),
        onDismissRequest = onDismiss,
        content = {
            DialogButtonBar(
                negative = DialogButtonBarAction(
                    text = stringResource(android.R.string.cancel),
                    onClick = onDismiss,
                ),
                positive = DialogButtonBarAction(
                    text = if (countdown > 0) {
                        stringResource(R.string.jailbreak_flash_warning_countdown, countdown)
                    } else {
                        stringResource(R.string.install_next)
                    },
                    enabled = countdown == 0,
                    recommended = true,
                    onClick = onConfirm,
                ),
            )
        },
    )
}
