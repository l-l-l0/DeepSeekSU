package me.weishu.kernelsu.ui.screen.settings

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.automirrored.rounded.Rule
import androidx.compose.material.icons.rounded.Adb
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LayersClear
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.SmallTopAppBar
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.preference.OverlayDropdownPreference
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.component.KsuIsValid
import me.weishu.kernelsu.ui.component.dialog.rememberLoadingDialog
import me.weishu.kernelsu.ui.component.coui.SendLogDialogCoui
import me.weishu.kernelsu.ui.component.uninstalldialog.UninstallDialog

/**
 * COUI (ColorOS 17) implementation of the settings page.
 *
 * Mirrors [SettingPagerMiuix] with the COUI component set. There is no blur in the COUI build
 * (the `coui-blur` dependency is not used), so the top bar is a plain opaque bar.
 */
@Composable
fun SettingPagerCoui(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
    bottomInnerPadding: Dp,
) {
    val scrollBehavior = COUIScrollBehavior()
    val loadingDialog = rememberLoadingDialog()
    val showUninstallDialog = rememberSaveable { mutableStateOf(false) }
    val showSendLogDialog = rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            // COUI TopAppBar is a collapsing large-title bar; SmallTopAppBar is its fixed-height
            // counterpart and matches the plain Miuix title bar this page used to have.
            SmallTopAppBar(
                color = colorScheme.backgroundWithCard,
                title = stringResource(R.string.settings),
                scrollBehavior = scrollBehavior
            )
        },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal),
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxHeight()
                .scrollEndHaptic()
                .overScrollVertical()
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .padding(horizontal = 12.dp),
            contentPadding = innerPadding,
            overscrollEffect = null,
        ) {
            item {
                Card(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .fillMaxWidth(),
                ) {
                    SwitchPreference(
                        title = stringResource(id = R.string.settings_check_update),
                        summary = stringResource(id = R.string.settings_check_update_summary),
                        startAction = {
                            Icon(
                                Icons.Rounded.SystemUpdate,
                                modifier = Modifier.padding(end = 6.dp),
                                contentDescription = stringResource(id = R.string.settings_check_update),
                                tint = colorScheme.labelPrimary
                            )
                        },
                        checked = uiState.checkUpdate,
                        onCheckedChange = actions.onSetCheckUpdate
                    )
                    KsuIsValid {
                        SwitchPreference(
                            title = stringResource(id = R.string.settings_module_check_update),
                            summary = stringResource(id = R.string.settings_check_update_summary),
                            startAction = {
                                Icon(
                                    Icons.Rounded.SystemUpdateAlt,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = stringResource(id = R.string.settings_check_update),
                                    tint = colorScheme.labelPrimary
                                )
                            },
                            checked = uiState.checkModuleUpdate,
                            onCheckedChange = actions.onSetCheckModuleUpdate
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .fillMaxWidth(),
                ) {
                    OverlayDropdownPreference(
                        title = stringResource(id = R.string.settings_ui_mode),
                        summary = stringResource(id = R.string.settings_ui_mode_summary),
                        items = UiMode.entries.map { it.name },
                        startAction = {
                            Icon(
                                Icons.Rounded.DisplaySettings,
                                modifier = Modifier.padding(end = 6.dp),
                                contentDescription = stringResource(id = R.string.settings_ui_mode),
                                tint = colorScheme.labelPrimary
                            )
                        },
                        selectedIndex = UiMode.entries.indexOf(UiMode.fromValue(uiState.uiMode)),
                        onSelectedIndexChange = actions.onSetUiModeIndex
                    )
                    ArrowPreference(
                        title = stringResource(id = R.string.settings_theme),
                        summary = stringResource(id = R.string.settings_theme_summary),
                        startAction = {
                            Icon(
                                Icons.Rounded.Palette,
                                modifier = Modifier.padding(end = 6.dp),
                                contentDescription = stringResource(id = R.string.settings_theme),
                                tint = colorScheme.labelPrimary
                            )
                        },
                        onClick = actions.onOpenTheme
                    )
                }

                KsuIsValid {
                    Card(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth(),
                    ) {
                        val profileTemplate = stringResource(id = R.string.settings_profile_template)
                        ArrowPreference(
                            title = profileTemplate,
                            summary = stringResource(id = R.string.settings_profile_template_summary),
                            startAction = {
                                Icon(
                                    Icons.Rounded.Description,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = profileTemplate,
                                    tint = colorScheme.labelPrimary
                                )
                            },
                            onClick = actions.onOpenProfileTemplate
                        )
                    }
                }

                KsuIsValid {
                    Card(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth(),
                    ) {
                        val suCompatModeItems = listOf(
                            stringResource(id = R.string.settings_mode_enable_by_default),
                            stringResource(id = R.string.settings_mode_disable_until_reboot),
                            stringResource(id = R.string.settings_mode_disable_always),
                        )

                        val suSummary = when (uiState.suCompatStatus) {
                            "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
                            "managed" -> stringResource(id = R.string.feature_status_managed_summary)
                            "forced" -> stringResource(id = R.string.feature_status_forced_summary)
                            else -> stringResource(id = R.string.settings_sucompat_summary)
                        }
                        OverlayDropdownPreference(
                            title = stringResource(id = R.string.settings_sucompat),
                            summary = suSummary,
                            items = suCompatModeItems,
                            startAction = {
                                Icon(
                                    Icons.Rounded.AdminPanelSettings,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = stringResource(id = R.string.settings_sucompat),
                                    tint = colorScheme.labelPrimary
                                )
                            },
                            enabled = uiState.suCompatStatus == "supported",
                            selectedIndex = uiState.suCompatMode,
                            onSelectedIndexChange = actions.onSetSuCompatMode
                        )

                        val umountSummary = when (uiState.kernelUmountStatus) {
                            "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
                            "managed" -> stringResource(id = R.string.feature_status_managed_summary)
                            "forced" -> stringResource(id = R.string.feature_status_forced_summary)
                            else -> stringResource(id = R.string.settings_kernel_umount_summary)
                        }
                        SwitchPreference(
                            title = stringResource(id = R.string.settings_kernel_umount),
                            summary = umountSummary,
                            startAction = {
                                Icon(
                                    Icons.Rounded.LayersClear,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = stringResource(id = R.string.settings_kernel_umount),
                                    tint = colorScheme.labelPrimary
                                )
                            },
                            enabled = uiState.kernelUmountStatus == "supported",
                            checked = uiState.isKernelUmountEnabled,
                            onCheckedChange = actions.onSetKernelUmountEnabled
                        )

                        val selinuxHideSummary = when (uiState.selinuxHideStatus) {
                            "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
                            "managed" -> stringResource(id = R.string.feature_status_managed_summary)
                            "forced" -> stringResource(id = R.string.feature_status_forced_summary)
                            else -> stringResource(id = R.string.settings_selinux_hide_summary)
                        }
                        SwitchPreference(
                            title = stringResource(id = R.string.settings_selinux_hide),
                            summary = selinuxHideSummary,
                            startAction = {
                                Icon(
                                    Icons.Rounded.Security,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = stringResource(id = R.string.settings_selinux_hide),
                                    tint = colorScheme.labelPrimary
                                )
                            },
                            enabled = uiState.selinuxHideStatus == "supported",
                            checked = uiState.isSelinuxHideEnabled,
                            onCheckedChange = actions.onSetSelinuxHideEnabled
                        )

                        val sulogSummary = when (uiState.sulogStatus) {
                            "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
                            "managed" -> stringResource(id = R.string.feature_status_managed_summary)
                            "forced" -> stringResource(id = R.string.feature_status_forced_summary)
                            else -> stringResource(id = R.string.settings_sulog_summary)
                        }
                        SwitchPreference(
                            title = stringResource(id = R.string.settings_sulog),
                            summary = sulogSummary,
                            startAction = {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Article,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = stringResource(id = R.string.settings_sulog),
                                    tint = if (uiState.sulogStatus == "supported") {
                                        colorScheme.labelPrimary
                                    } else {
                                        colorScheme.disabledNeutral
                                    }
                                )
                            },
                            enabled = uiState.sulogStatus == "supported",
                            checked = uiState.isSulogEnabled,
                            onCheckedChange = actions.onSetSulogEnabled
                        )

                        val adbRootSummary = when (uiState.adbRootStatus) {
                            "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
                            "managed" -> stringResource(id = R.string.feature_status_managed_summary)
                            "forced" -> stringResource(id = R.string.feature_status_forced_summary)
                            else -> stringResource(id = R.string.settings_adb_root_summary)
                        }
                        SwitchPreference(
                            title = stringResource(id = R.string.settings_adb_root),
                            summary = adbRootSummary,
                            startAction = {
                                Icon(
                                    Icons.Rounded.Adb,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = stringResource(id = R.string.settings_adb_root),
                                    tint = colorScheme.labelPrimary
                                )
                            },
                            enabled = uiState.adbRootStatus == "supported",
                            checked = uiState.isAdbRootEnabled,
                            onCheckedChange = actions.onSetAdbRootEnabled
                        )

                        val shellSuAdbOnlySummary = when (uiState.shellSuAdbOnlyStatus) {
                            "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
                            "managed" -> stringResource(id = R.string.feature_status_managed_summary)
                            "forced" -> stringResource(id = R.string.feature_status_forced_summary)
                            else -> stringResource(id = R.string.settings_shell_su_adb_only_summary)
                        }
                        SwitchPreference(
                            title = stringResource(id = R.string.settings_shell_su_adb_only),
                            summary = shellSuAdbOnlySummary,
                            startAction = {
                                Icon(
                                    Icons.Rounded.VerifiedUser,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = stringResource(id = R.string.settings_shell_su_adb_only),
                                    tint = if (uiState.shellSuAdbOnlyStatus == "supported") {
                                        colorScheme.labelPrimary
                                    } else {
                                        colorScheme.disabledNeutral
                                    }
                                )
                            },
                            enabled = uiState.shellSuAdbOnlyStatus == "supported",
                            checked = uiState.isShellSuAdbOnlyEnabled,
                            onCheckedChange = actions.onSetShellSuAdbOnlyEnabled
                        )
                        SwitchPreference(
                            title = stringResource(id = R.string.settings_soft_reboot),
                            summary = stringResource(id = R.string.settings_soft_reboot_summary),
                            startAction = {
                                Icon(
                                    Icons.Rounded.RestartAlt,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = stringResource(id = R.string.settings_soft_reboot),
                                    tint = if (uiState.isLateLoadMode) {
                                        colorScheme.disabledNeutral
                                    } else {
                                        colorScheme.labelPrimary
                                    }
                                )
                            },
                            enabled = !uiState.isLateLoadMode,
                            checked = uiState.isLateLoadMode || uiState.useSoftReboot,
                            onCheckedChange = actions.onSetUseSoftReboot
                        )
                    }

                    Card(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth(),
                    ) {
                        SwitchPreference(
                            title = stringResource(id = R.string.settings_umount_modules_default),
                            summary = stringResource(id = R.string.settings_umount_modules_default_summary),
                            startAction = {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Rule,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = stringResource(id = R.string.settings_umount_modules_default),
                                    tint = colorScheme.labelPrimary
                                )
                            },
                            checked = uiState.isDefaultUmountModules,
                            onCheckedChange = actions.onSetDefaultUmountModules
                        )

                        SwitchPreference(
                            title = stringResource(id = R.string.enable_web_debugging),
                            summary = stringResource(id = R.string.enable_web_debugging_summary),
                            startAction = {
                                Icon(
                                    Icons.Rounded.DeveloperMode,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = stringResource(id = R.string.enable_web_debugging),
                                    tint = colorScheme.labelPrimary
                                )
                            },
                            checked = uiState.enableWebDebugging,
                            onCheckedChange = actions.onSetEnableWebDebugging
                        )
                        SwitchPreference(
                            title = stringResource(id = R.string.settings_auto_jailbreak),
                            summary = stringResource(id = R.string.settings_auto_jailbreak_summary),
                            startAction = {
                                Icon(
                                    Icons.Rounded.FlashOn,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = stringResource(id = R.string.settings_auto_jailbreak),
                                    tint = if (uiState.isLateLoadMode) {
                                        colorScheme.labelPrimary
                                    } else {
                                        colorScheme.disabledNeutral
                                    }
                                )
                            },
                            enabled = uiState.isLateLoadMode,
                            checked = uiState.autoJailbreak,
                            onCheckedChange = actions.onSetAutoJailbreak
                        )
                    }
                }

                if (uiState.isLkmMode) {
                    Card(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth(),
                    ) {
                        val uninstall = stringResource(id = R.string.settings_uninstall)
                        ArrowPreference(
                            title = uninstall,
                            enabled = !uiState.isLateLoadMode,
                            startAction = {
                                Icon(
                                    Icons.Rounded.Delete,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = uninstall,
                                    tint = colorScheme.labelPrimary,
                                )
                            },
                            onClick = { showUninstallDialog.value = true },
                        )
                        UninstallDialog(
                            show = showUninstallDialog.value,
                            onDismissRequest = { showUninstallDialog.value = false }
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .fillMaxWidth(),
                ) {
                    ArrowPreference(
                        title = stringResource(id = R.string.send_log),
                        startAction = {
                            Icon(
                                Icons.Rounded.BugReport,
                                modifier = Modifier.padding(end = 6.dp),
                                contentDescription = stringResource(id = R.string.send_log),
                                tint = colorScheme.labelPrimary
                            )
                        },
                        onClick = { showSendLogDialog.value = true },
                    )
                    SendLogDialogCoui(
                        show = showSendLogDialog.value,
                        onDismissRequest = { showSendLogDialog.value = false },
                        loadingDialog = loadingDialog
                    )
                    val about = stringResource(id = R.string.about)
                    ArrowPreference(
                        title = about,
                        startAction = {
                            Icon(
                                Icons.Rounded.Info,
                                modifier = Modifier.padding(end = 6.dp),
                                contentDescription = about,
                                tint = colorScheme.labelPrimary
                            )
                        },
                        onClick = actions.onOpenAbout,
                    )
                }
                Spacer(Modifier.height(bottomInnerPadding))
            }
        }
    }
}
