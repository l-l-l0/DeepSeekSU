package me.weishu.kernelsu.ui.screen.templateeditor

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.SmallTopAppBar
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.icon.extended.Delete
import io.github.suqi8.coui.kmp.icon.extended.Ok
import io.github.suqi8.coui.kmp.preference.InputPreference
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.profile.RootProfileConfigCoui

/**
 * COUI (ColorOS 17) implementation of the app profile template editor.
 *
 * Mirrors [TemplateEditorScreenMiuix] with the COUI component set. There is no blur in the COUI
 * build (the `coui-blur` dependency is not used), so the top bar is a plain opaque bar.
 *
 * @author weishu
 * @date 2023/10/20.
 */
@Composable
fun TemplateEditorScreenCoui(
    state: TemplateEditorUiState,
    actions: TemplateEditorActions,
) {
    val scrollBehavior = COUIScrollBehavior()

    Scaffold(
        topBar = {
            // COUI TopAppBar is a collapsing large-title bar; SmallTopAppBar is its fixed-height
            // counterpart and matches the plain Miuix title bar this page used to have.
            SmallTopAppBar(
                color = colorScheme.backgroundWithCard,
                title = if (state.isCreation) {
                    stringResource(R.string.app_profile_template_create)
                } else if (state.readOnly) {
                    stringResource(R.string.app_profile_template_view)
                } else {
                    stringResource(R.string.app_profile_template_edit)
                },
                navigationIcon = {
                    IconButton(
                        onClick = actions.onBack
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
                    when {
                        !state.readOnly && !state.isCreation -> {
                            IconButton(
                                onClick = actions.onDelete
                            ) {
                                Icon(
                                    imageVector = COUIIcons.Delete,
                                    contentDescription = stringResource(id = R.string.app_profile_template_delete),
                                    tint = colorScheme.labelPrimary
                                )
                            }
                        }

                        state.isCreation -> {
                            IconButton(
                                onClick = actions.onSave
                            ) {
                                Icon(
                                    imageVector = COUIIcons.Ok,
                                    contentDescription = stringResource(id = R.string.app_profile_template_save),
                                    tint = colorScheme.labelPrimary
                                )
                            }
                        }
                    }
                },
                scrollBehavior = scrollBehavior
            )
        },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxHeight()
                .scrollEndHaptic()
                .overScrollVertical()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = innerPadding,
            overscrollEffect = null
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                ) {
                    TextEdit(
                        label = stringResource(id = R.string.app_profile_template_name),
                        text = state.template.name,
                        enabled = !state.readOnly,
                        onValueChange = actions.onNameChange,
                    )

                    TextEdit(
                        label = stringResource(id = R.string.app_profile_template_id),
                        text = state.template.id,
                        isError = state.idErrorHint.isNotEmpty(),
                        errorMessage = state.idErrorHint,
                        enabled = !state.readOnly,
                        onValueChange = actions.onIdChange,
                    )
                    TextEdit(
                        label = stringResource(R.string.module_author),
                        text = state.template.author,
                        enabled = !state.readOnly,
                        onValueChange = actions.onAuthorChange,
                    )

                    TextEdit(
                        label = stringResource(id = R.string.app_profile_template_description),
                        text = state.template.description,
                        enabled = !state.readOnly,
                        onValueChange = actions.onDescriptionChange,
                    )

                    RootProfileConfigCoui(
                        fixedName = true,
                        enabled = !state.readOnly,
                        profile = toNativeProfile(state.template),
                        onProfileChange = actions.onProfileChange,
                    )
                }
                Spacer(
                    Modifier.height(
                        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                                WindowInsets.captionBar.asPaddingValues().calculateBottomPadding()
                    )
                )
            }
        }
    }
}

/**
 * One editable row.
 *
 * COUI has no inline editor matching the Miuix `EditText` row; [InputPreference] carries the label
 * and shows the validation message below the row, so the id conflict / invalid id message that the
 * Miuix version only tinted red is now also spelled out.
 */
@Composable
private fun TextEdit(
    label: String,
    text: String,
    isError: Boolean = false,
    errorMessage: String = "",
    enabled: Boolean = true,
    onValueChange: (String) -> Unit = {}
) {
    InputPreference(
        title = label.uppercase(),
        value = text,
        onValueChange = onValueChange,
        enabled = enabled,
        errorMessage = if (isError) errorMessage else "",
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Ascii,
        ),
    )
}