package me.weishu.kernelsu.ui.component.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import io.github.suqi8.coui.kmp.preference.InputPreference
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R

/**
 * COUI (ColorOS 17) app profile configuration.
 *
 * Mirrors [AppProfileConfigMiuix]. The inline name editor is a COUI [InputPreference], which is
 * the closest counterpart of the Miuix inline text row, and the umount switch is the COUI
 * [SwitchPreference]. Both rows paint their own surface from the enclosing
 * [io.github.suqi8.coui.kmp.basic.Card], so this composable stays a plain column.
 */
@Composable
fun AppProfileConfigCoui(
    modifier: Modifier = Modifier,
    fixedName: Boolean,
    enabled: Boolean,
    profile: Natives.Profile,
    onProfileChange: (Natives.Profile) -> Unit,
) {
    Column(modifier = modifier) {
        if (!fixedName) {
            InputPreference(
                value = profile.name,
                onValueChange = { onProfileChange(profile.copy(name = it)) },
                title = stringResource(R.string.profile_name),
                enabled = enabled,
            )
        }

        SwitchPreference(
            title = stringResource(R.string.profile_umount_modules),
            summary = stringResource(R.string.profile_umount_modules_summary),
            checked = if (enabled) {
                profile.umountModules
            } else {
                Natives.isDefaultUmountModules()
            },
            enabled = enabled,
            onCheckedChange = {
                onProfileChange(
                    profile.copy(
                        umountModules = it,
                        nonRootUseDefault = false
                    )
                )
            }
        )
    }
}
