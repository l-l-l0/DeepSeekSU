package me.weishu.kernelsu.ui.component.rebootlistpopup

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.ListPopupColumn
import io.github.suqi8.coui.kmp.basic.ListPopupDefaults
import io.github.suqi8.coui.kmp.basic.PopupPositionProvider
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Close2
import io.github.suqi8.coui.kmp.overlay.OverlayListPopup
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.theme.COUITheme.textStyles
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.KsuIsValid

/**
 * COUI (ColorOS 17) reboot menu.
 *
 * Mirrors [RebootListPopupMiuix]. A COUI list popup is anchored to the bounds of its parent
 * layout, so the trigger icon and the popup share a [Box] to make the icon the anchor, and the
 * position provider is the one COUI exposes as a function.
 */
@Composable
fun RebootListPopupCoui(
    modifier: Modifier = Modifier,
    alignment: PopupPositionProvider.Align = PopupPositionProvider.Align.TopEnd
) {
    val showTopPopup = remember { mutableStateOf(false) }
    KsuIsValid {
        val onReboot = rememberRebootAction()
        Box {
            IconButton(
                modifier = modifier,
                onClick = { showTopPopup.value = true },
                holdDownState = showTopPopup.value,
            ) {
                Icon(
                    imageVector = COUIIcons.Close2,
                    contentDescription = stringResource(id = R.string.reboot),
                    tint = colorScheme.labelPrimary,
                )
            }
            OverlayListPopup(
                show = showTopPopup.value,
                popupPositionProvider = ListPopupDefaults.dropdownPositionProvider(),
                alignment = alignment,
                onDismissRequest = {
                    showTopPopup.value = false
                },
            ) {
                val rebootOptions = getRebootListOption()

                ListPopupColumn {
                    rebootOptions.forEachIndexed { idx, option ->
                        RebootDropdownItemCoui(
                            option = option,
                            showTopPopup = showTopPopup,
                            optionSize = rebootOptions.size,
                            index = idx,
                            onReboot = onReboot,
                        )
                    }
                }
            }
        }
    }
}

/**
 * One row of the COUI reboot menu.
 *
 * The signature matches [RebootDropdownItem]. COUI has no `DropdownImpl` equivalent for
 * [OverlayListPopup]: rows are plain content inside a [ListPopupColumn] and the popup panel owns
 * the rounded edges and their padding, so `optionSize` and `index` are only kept for signature
 * parity and the row inset is fixed.
 */
@Composable
fun RebootDropdownItemCoui(
    option: RebootListOption,
    showTopPopup: MutableState<Boolean>,
    optionSize: Int,
    index: Int,
    onReboot: (String) -> Unit,
) {
    Text(
        text = stringResource(option.labelRes),
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                showTopPopup.value = false
                onReboot(option.reason)
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        style = textStyles.bodyL,
        color = colorScheme.labelPrimary,
        maxLines = 1,
    )
}
