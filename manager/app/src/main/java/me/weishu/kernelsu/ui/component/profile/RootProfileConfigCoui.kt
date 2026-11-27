package me.weishu.kernelsu.ui.component.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.preference.CheckboxLocation
import io.github.suqi8.coui.kmp.preference.CheckboxPreference
import io.github.suqi8.coui.kmp.preference.OverlayDropdownPreference
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.profile.Capabilities
import me.weishu.kernelsu.profile.Groups
import me.weishu.kernelsu.toRawFlags
import me.weishu.kernelsu.toRootProfileFlags
import me.weishu.kernelsu.ui.util.isSepolicyValid

/**
 * COUI (ColorOS 17) root profile configuration.
 *
 * Mirrors [RootProfileConfigMiuix]. Every editor is an [ArrowPreference] row that opens an
 * [OverlayDialog]; the dialog panels own their title/summary and pin a [DialogButtonBar] to the
 * bottom edge, while the scrollable body supplies its own 24dp horizontal inset because the COUI
 * dialog content slot is unpadded.
 */
@Composable
fun RootProfileConfigCoui(
    modifier: Modifier = Modifier,
    fixedName: Boolean,
    enabled: Boolean = true,
    profile: Natives.Profile,
    onProfileChange: (Natives.Profile) -> Unit,
) {
    Column(
        modifier = modifier
    ) {
        if (!fixedName) {
            TextField(
                value = profile.name,
                onValueChange = { onProfileChange(profile.copy(name = it)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                label = stringResource(R.string.profile_name),
                enabled = enabled,
                singleLine = true,
            )
        }

        CouiEditArrow(
            enabled = enabled,
            title = "UID",
            value = profile.uid,
        ) {
            onProfileChange(
                profile.copy(
                    uid = it,
                    rootUseDefault = false
                )
            )
        }

        CouiEditArrow(
            enabled = enabled,
            title = "GID",
            value = profile.gid,
        ) {
            onProfileChange(
                profile.copy(
                    gid = it,
                    rootUseDefault = false
                )
            )
        }

        val selectedGroups = profile.groups.let { e ->
            e.mapNotNull { g ->
                Groups.entries.find { it.gid == g }
            }
        }

        GroupsPanel(enabled, selectedGroups) {
            onProfileChange(
                profile.copy(
                    groups = it.map { group -> group.gid },
                    rootUseDefault = false
                )
            )
        }

        val selectedCaps = profile.capabilities.mapNotNull { e ->
            Capabilities.entries.find { it.cap == e }
        }

        CapsPanel(enabled, selectedCaps) {
            onProfileChange(
                profile.copy(
                    capabilities = it.map { cap -> cap.cap },
                    rootUseDefault = false
                )
            )
        }

        MountNameSpacePanel(enabled = enabled, profile = profile) {
            onProfileChange(
                profile.copy(
                    namespace = it,
                    rootUseDefault = false
                )
            )
        }

        RootProfileFlagPanel(enabled = enabled, selected = profile.flags.toRootProfileFlags()) {
            onProfileChange(
                profile.copy(
                    flags = it.toRawFlags(),
                )
            )
        }

        SELinuxPanel(enabled = enabled, profile = profile, onSELinuxChange = { domain, rules ->
            onProfileChange(
                profile.copy(
                    context = domain,
                    rules = rules,
                    rootUseDefault = false
                )
            )
        })
    }
}

/**
 * Numeric editor row used for UID and GID.
 *
 * Replaces the Miuix-only `SuperEditArrow`: an [ArrowPreference] shows the current value and opens
 * a single-field [OverlayDialog] with the standard COUI button bar.
 */
@Composable
private fun CouiEditArrow(
    enabled: Boolean,
    title: String,
    value: Int,
    onValueChange: (Int) -> Unit,
) {
    val showDialog = remember { mutableStateOf(false) }

    ArrowPreference(
        title = title,
        summary = value.toString(),
        enabled = enabled,
        holdDownState = showDialog.value,
        onClick = { showDialog.value = true },
    )

    CouiEditDialog(
        title = title,
        show = showDialog.value,
        value = value,
        onDismissRequest = { showDialog.value = false },
        onValueChange = onValueChange,
    )
}

@Composable
private fun CouiEditDialog(
    title: String,
    show: Boolean,
    value: Int,
    onDismissRequest: () -> Unit,
    onValueChange: (Int) -> Unit,
) {
    // Re-seeded from the current value every time the dialog opens.
    var text by remember(show, value) { mutableStateOf(value.toString()) }

    OverlayDialog(
        show = show,
        title = title,
        onDismissRequest = onDismissRequest,
        content = {
            TextField(
                value = text,
                onValueChange = { input -> text = input.filter { it.isDigit() } },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                ),
                singleLine = true,
            )
            DialogButtonBar(
                negative = DialogButtonBarAction(
                    text = stringResource(android.R.string.cancel),
                    onClick = onDismissRequest,
                ),
                positive = DialogButtonBarAction(
                    text = stringResource(R.string.confirm),
                    recommended = true,
                    onClick = {
                        onValueChange(text.toIntOrNull() ?: 0)
                        onDismissRequest()
                    },
                ),
            )
        }
    )
}

/**
 * Shared multi-select dialog for the groups, capabilities and root flag panels.
 *
 * The selection is edited on a local copy and only reported on confirm, which mirrors the
 * cancel/confirm semantics of the Miuix dialogs.
 */
@Composable
private fun <T> CouiSelectionDialog(
    show: Boolean,
    title: String,
    entries: List<T>,
    selected: Set<T>,
    label: @Composable (T) -> String,
    description: @Composable (T) -> String? = { null },
    summary: @Composable (Int) -> String? = { null },
    maxSelection: Int = Int.MAX_VALUE,
    onConfirm: (Set<T>) -> Unit,
    onDismissRequest: () -> Unit,
) {
    var current by remember(show, selected) { mutableStateOf(selected) }

    OverlayDialog(
        show = show,
        title = title,
        summary = summary(current.size),
        onDismissRequest = onDismissRequest,
        content = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .padding(horizontal = 24.dp),
            ) {
                items(entries) { entry ->
                    CheckboxPreference(
                        title = label(entry),
                        summary = description(entry),
                        checkboxLocation = CheckboxLocation.End,
                        insideMargin = PaddingValues(vertical = 12.dp),
                        checked = current.contains(entry),
                        holdDownState = current.contains(entry),
                        onCheckedChange = { isChecked ->
                            current = if (isChecked) {
                                if (current.size < maxSelection) current + entry else current
                            } else {
                                current - entry
                            }
                        },
                    )
                }
            }
            DialogButtonBar(
                negative = DialogButtonBarAction(
                    text = stringResource(android.R.string.cancel),
                    onClick = onDismissRequest,
                ),
                positive = DialogButtonBarAction(
                    text = stringResource(R.string.confirm),
                    recommended = true,
                    onClick = {
                        onConfirm(current)
                        onDismissRequest()
                    },
                ),
            )
        }
    )
}

@Composable
private fun GroupsPanel(
    enabled: Boolean,
    selected: List<Groups>,
    closeSelection: (selection: Set<Groups>) -> Unit
) {
    val showDialog = remember { mutableStateOf(false) }

    val groups = remember {
        Groups.entries.toTypedArray().sortedWith(
            compareBy<Groups> {
                when (it) {
                    Groups.ROOT -> 0
                    Groups.SYSTEM -> 1
                    Groups.SHELL -> 2
                    else -> Int.MAX_VALUE
                }
            }
                .then(compareBy { it.name })
        )
    }

    CouiSelectionDialog(
        show = showDialog.value,
        title = stringResource(R.string.profile_groups),
        entries = groups.toList(),
        selected = selected.toSet(),
        label = { it.display },
        description = { it.desc },
        summary = { "${it} / 32" },
        maxSelection = 32,
        onConfirm = closeSelection,
        onDismissRequest = { showDialog.value = false },
    )

    val tag = if (selected.isEmpty()) {
        "None"
    } else {
        selected.joinToString(separator = ",", transform = { it.display })
    }
    ArrowPreference(
        enabled = enabled,
        title = stringResource(R.string.profile_groups),
        summary = tag,
        onClick = {
            showDialog.value = true
        }
    )
}

@Composable
private fun MountNameSpacePanel(
    enabled: Boolean,
    profile: Natives.Profile,
    onMntNamespaceChange: (namespaceType: Int) -> Unit
) {
    OverlayDropdownPreference(
        enabled = enabled,
        title = stringResource(id = R.string.profile_namespace),
        items = listOf(
            stringResource(id = R.string.profile_namespace_inherited),
            stringResource(id = R.string.profile_namespace_global),
            stringResource(id = R.string.profile_namespace_individual),
        ),
        selectedIndex = profile.namespace, onSelectedIndexChange = { index ->
            onMntNamespaceChange(index)
        }
    )
}

@Composable
private fun RootProfileFlagPanel(
    enabled: Boolean,
    selected: List<Natives.Profile.RootProfileFlag>,
    closeSelection: (selection: List<Natives.Profile.RootProfileFlag>) -> Unit
) {
    val showDialog = remember { mutableStateOf(false) }

    val flags = remember {
        Natives.Profile.RootProfileFlag.entries.toTypedArray().sortedBy { it.display }
    }

    CouiSelectionDialog(
        show = showDialog.value,
        title = stringResource(R.string.profile_flags),
        entries = flags.toList(),
        selected = selected.toSet(),
        label = { it.display },
        description = { stringResource(it.desc) },
        onConfirm = { closeSelection(it.toList()) },
        onDismissRequest = { showDialog.value = false },
    )

    val tag = if (selected.isEmpty()) {
        "None"
    } else {
        selected.joinToString(separator = ",", transform = { it.display })
    }
    ArrowPreference(
        enabled = enabled,
        title = stringResource(R.string.profile_flags),
        summary = tag,
        onClick = {
            showDialog.value = true
        }
    )
}

@Composable
private fun CapsPanel(
    enabled: Boolean,
    selected: Collection<Capabilities>,
    closeSelection: (selection: Set<Capabilities>) -> Unit
) {
    val showDialog = remember { mutableStateOf(false) }

    val caps = remember {
        Capabilities.entries.toTypedArray().sortedBy { it.display }
    }

    CouiSelectionDialog(
        show = showDialog.value,
        title = stringResource(R.string.profile_capabilities),
        entries = caps.toList(),
        selected = selected.toSet(),
        label = { it.display },
        description = { it.desc },
        onConfirm = closeSelection,
        onDismissRequest = { showDialog.value = false },
    )

    val tag = if (selected.isEmpty()) {
        "None"
    } else {
        selected.joinToString(separator = ",", transform = { it.display })
    }
    ArrowPreference(
        enabled = enabled,
        title = stringResource(R.string.profile_capabilities),
        summary = tag,
        onClick = {
            showDialog.value = true
        }
    )
}

@Composable
private fun SELinuxPanel(
    enabled: Boolean,
    profile: Natives.Profile,
    onSELinuxChange: (domain: String, rules: String) -> Unit
) {
    val showDialog = remember { mutableStateOf(false) }

    var domain by remember(profile.context) { mutableStateOf(profile.context) }
    var rules by remember(profile.rules) { mutableStateOf(profile.rules) }

    val isDomainValid = remember(domain) {
        val regex = Regex("^[a-z_]+:[a-z0-9_]+:[a-z0-9_]+(:[a-z0-9_]+)?$")
        domain.matches(regex)
    }
    val isRulesValid = remember(rules) { isSepolicyValid(rules) }

    OverlayDialog(
        show = showDialog.value,
        title = stringResource(R.string.profile_selinux_context),
        onDismissRequest = { showDialog.value = false },
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextField(
                    value = domain,
                    onValueChange = { domain = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = stringResource(id = R.string.profile_selinux_domain),
                    // COUI paints the red error outline itself; no manual border colors exist.
                    isError = !isDomainValid,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Ascii,
                        imeAction = ImeAction.Next
                    ),
                    singleLine = true
                )
                TextField(
                    value = rules,
                    onValueChange = { rules = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = stringResource(id = R.string.profile_selinux_rules),
                    isError = !isRulesValid,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Ascii,
                    ),
                    singleLine = false
                )
            }
            DialogButtonBar(
                negative = DialogButtonBarAction(
                    text = stringResource(android.R.string.cancel),
                    onClick = { showDialog.value = false },
                ),
                positive = DialogButtonBarAction(
                    text = stringResource(R.string.confirm),
                    enabled = isDomainValid && isRulesValid,
                    recommended = true,
                    onClick = {
                        onSELinuxChange(domain, rules)
                        showDialog.value = false
                    },
                ),
            )
        }
    )

    ArrowPreference(
        enabled = enabled,
        title = stringResource(R.string.profile_selinux_context),
        summary = profile.context,
        onClick = { showDialog.value = true }
    )
}
