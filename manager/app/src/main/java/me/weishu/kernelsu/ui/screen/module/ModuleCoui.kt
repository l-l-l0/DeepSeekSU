package me.weishu.kernelsu.ui.screen.module

import android.annotation.SuppressLint
import android.app.Activity.RESULT_OK
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.FixedScale
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.FloatingActionButton
import io.github.suqi8.coui.kmp.basic.FloatingActionButtonDefaults
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.ListPopupColumn
import io.github.suqi8.coui.kmp.basic.ListPopupDefaults
import io.github.suqi8.coui.kmp.basic.PopupPositionProvider
import io.github.suqi8.coui.kmp.basic.PullToRefresh
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.SmallTopAppBar
import io.github.suqi8.coui.kmp.basic.SnackbarDuration
import io.github.suqi8.coui.kmp.basic.SnackbarHost
import io.github.suqi8.coui.kmp.basic.SnackbarHostState
import io.github.suqi8.coui.kmp.basic.SnackbarResult
import io.github.suqi8.coui.kmp.basic.Switch
import io.github.suqi8.coui.kmp.basic.TagView
import io.github.suqi8.coui.kmp.basic.TagViewDefaults
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.basic.rememberPullToRefreshState
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.basic.Check
import io.github.suqi8.coui.kmp.icon.basic.Search
import io.github.suqi8.coui.kmp.icon.basic.SearchCleanup
import io.github.suqi8.coui.kmp.icon.extended.Add
import io.github.suqi8.coui.kmp.icon.extended.Delete
import io.github.suqi8.coui.kmp.icon.extended.Download
import io.github.suqi8.coui.kmp.icon.extended.Play
import io.github.suqi8.coui.kmp.icon.extended.Sort
import io.github.suqi8.coui.kmp.icon.extended.Undo
import io.github.suqi8.coui.kmp.icon.extended.UploadCloud
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.overlay.OverlayListPopup
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.theme.COUITheme.textStyles
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.model.Module
import me.weishu.kernelsu.data.model.ModuleUpdateInfo
import me.weishu.kernelsu.data.repository.isSoftRebootPreferred
import me.weishu.kernelsu.ui.component.ObserveAsEvents
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.SearchStatus
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog
import me.weishu.kernelsu.ui.component.dialog.rememberLoadingDialog
import me.weishu.kernelsu.ui.theme.LocalModuleDescriptionMaxLines
import me.weishu.kernelsu.ui.util.getFileName
import me.weishu.kernelsu.ui.util.reboot

/** Duration of the COUI search field expand/collapse transition, in milliseconds. */
private const val MODULE_SEARCH_TRANSITION_MILLIS = 320L

/**
 * COUI (ColorOS 17) implementation of the module page.
 *
 * Mirrors [ModulePagerMiuix] with the COUI component set. There is no blur in the COUI build (the
 * `coui-blur` dependency is not used), so the top bar is a plain opaque bar and the content is
 * never composited through a backdrop layer; surfaces are opaque.
 *
 * The search UI follows the COUI layout instead of the Miuix offset animation: the search field
 * lives in [SmallTopAppBar]'s `bottomContent`, and while the search is open the results are painted
 * by an opaque surface inside the scaffold content. The [SearchStatus] state machine is unchanged
 * so the view model keeps working as before.
 */
@SuppressLint("StringFormatInvalid", "LocalContextGetResourceValueCall")
@Composable
fun ModulePagerCoui(
    uiState: ModuleUiState,
    confirmDialogState: ModuleConfirmDialogState?,
    moduleEvent: Flow<ModuleEffect>,
    actions: ModuleActions,
    bottomInnerPadding: Dp,
) {
    val modules = uiState.moduleList
    val searchStatus = uiState.searchStatus

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val installPromptWithName = stringResource(R.string.module_install_prompt_with_name, "%s")
    val confirmDialog = rememberConfirmDialog(
        onConfirm = {
            when (val request = confirmDialogState?.request) {
                is ModuleConfirmRequest.Uninstall -> {
                    actions.onUninstallModule(request.module)
                }

                is ModuleConfirmRequest.Update -> {
                    actions.onConfirmUpdate(request)
                }

                null -> Unit
            }
        },
        onDismiss = actions.onDismissConfirmRequest,
    )

    val scrollBehavior = COUIScrollBehavior()

    val shortcutState = rememberModuleShortcutState(context)
    val showShortcutDialog = remember { mutableStateOf(false) }

    val pickShortcutIconLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        shortcutState.updateIconUri(uri?.toString())
    }

    // The Miuix pager completed SearchStatus transitions from the animation callbacks of its
    // animated top padding. The COUI page has no offset animation, so the transition is timed here.
    // The latest state is read after the delay so text typed while the field is still expanding is
    // not rolled back by the completion callback.
    val latestSearchStatus = rememberUpdatedState(searchStatus)
    LaunchedEffect(searchStatus.current) {
        if (searchStatus.isAnimatingExpand() || searchStatus.current == SearchStatus.Status.COLLAPSING) {
            delay(MODULE_SEARCH_TRANSITION_MILLIS)
            actions.onSearchStatusChange(latestSearchStatus.value.onAnimationComplete())
        }
    }

    LaunchedEffect(confirmDialogState) {
        confirmDialogState?.let {
            confirmDialog.showConfirm(
                title = it.title,
                content = it.content,
                markdown = it.markdown,
                html = it.html,
                confirm = it.confirm,
                dismiss = it.dismiss,
                restricted = it.restricted,
            )
        }
    }

    val scope = rememberCoroutineScope()
    val snackbarJob = remember { mutableStateOf<Job?>(null) }
    ObserveAsEvents(moduleEvent) { event ->
        when (event) {
            is ModuleEffect.Toast -> {
                Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }

            is ModuleEffect.SnackBar -> {
                // Cancel the previous reboot snackbar so a new one replaces it instead of queueing.
                snackbarJob.value?.cancel()
                // Soft reboot keeps the jailbreak and still applies module changes.
                val softReboot = isSoftRebootPreferred()
                snackbarJob.value = scope.launch {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = context.getString(if (softReboot) R.string.reboot_soft else R.string.reboot),
                        duration = SnackbarDuration.Long,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        reboot(if (softReboot) "soft_reboot" else "")
                    }
                }
            }
        }
    }

    fun onModuleAddShortcut(module: Module, type: ShortcutType) {
        shortcutState.bindModule(module)
        shortcutState.selectType(type)
        showShortcutDialog.value = true
    }

    Scaffold(
        topBar = {
            // COUI TopAppBar is a collapsing large-title bar; SmallTopAppBar is its fixed-height
            // counterpart and matches the plain Miuix title bar this page used to have.
            SmallTopAppBar(
                color = colorScheme.backgroundWithCard,
                title = stringResource(R.string.module),
                navigationIcon = {
                    IconButton(onClick = actions.onOpenRepo) {
                        Icon(
                            imageVector = COUIIcons.Download,
                            tint = colorScheme.labelPrimary,
                            contentDescription = stringResource(R.string.module_repos),
                        )
                    }
                },
                actions = {
                    ModuleSortMenu(uiState = uiState, actions = actions)
                },
                scrollBehavior = scrollBehavior,
                bottomContent = {
                    ModuleSearchBar(
                        searchStatus = searchStatus,
                        onSearchStatusChange = actions.onSearchStatusChange,
                    )
                },
            )
        },
        floatingActionButton = {
            if (uiState.installButtonVisible) {
                val moduleInstall = stringResource(id = R.string.module_install)
                val confirmTitle = stringResource(R.string.module)
                var zipUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
                val installConfirmDialog = rememberConfirmDialog(
                    onConfirm = {
                        actions.onOpenFlash(zipUris)
                    }
                )
                val selectZipLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) { activityResult ->
                    val uris = mutableListOf<Uri>()
                    if (activityResult.resultCode != RESULT_OK) {
                        return@rememberLauncherForActivityResult
                    }
                    val data = activityResult.data ?: return@rememberLauncherForActivityResult
                    val clipData = data.clipData

                    if (clipData != null) {
                        for (i in 0 until clipData.itemCount) {
                            clipData.getItemAt(i)?.uri?.let { uris.add(it) }
                        }
                    } else {
                        data.data?.let { uris.add(it) }
                    }

                    if (uris.size == 1) {
                        actions.onOpenFlash(listOf(uris.first()))
                    } else if (uris.size > 1) {
                        // Multiple files selected: ask for confirmation before flashing them all.
                        zipUris = uris
                        val moduleNames = uris.mapIndexed { index, uri ->
                            "\n${index + 1}. ${uri.getFileName(context)}"
                        }.joinToString("")
                        val confirmContent = installPromptWithName.format(moduleNames)
                        installConfirmDialog.showConfirm(
                            title = confirmTitle,
                            content = confirmContent
                        )
                    }
                }
                FloatingActionButton(
                    modifier = Modifier.padding(bottom = bottomInnerPadding),
                    onClick = {
                        // Select the zip files to install.
                        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                            type = "application/zip"
                            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                        }
                        selectZipLauncher.launch(intent)
                    },
                ) {
                    Icon(
                        imageVector = COUIIcons.Add,
                        contentDescription = moduleInstall,
                        modifier = Modifier.size(24.dp),
                        tint = colorScheme.onPrimary,
                    )
                }
            }
        },
        snackbarHost = {
            SnackbarHost(
                state = snackbarHostState,
                modifier = if (uiState.installButtonVisible) {
                    Modifier
                } else {
                    // No FAB slot to stack above: keep the snackbar clear of the main bottom bar.
                    Modifier.padding(bottom = bottomInnerPadding + 20.dp)
                },
            )
        },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal),
    ) { innerPadding ->
        if (uiState.magiskInstalled) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.module_magisk_conflict),
                    textAlign = TextAlign.Center,
                    color = colorScheme.labelPrimary,
                )
            }
            return@Scaffold
        }
        val layoutDirection = LocalLayoutDirection.current
        val listState = rememberLazyListState()
        val refreshTick = remember { mutableIntStateOf(0) }
        val pullToRefreshState = rememberPullToRefreshState()
        val refreshTexts = listOf(
            stringResource(R.string.refresh_pulling),
            stringResource(R.string.refresh_release),
            stringResource(R.string.refresh_refresh),
            stringResource(R.string.refresh_complete),
        )
        val contentPadding = PaddingValues(
            top = innerPadding.calculateTopPadding() + 6.dp,
            start = innerPadding.calculateStartPadding(layoutDirection),
            end = innerPadding.calculateEndPadding(layoutDirection),
            bottom = bottomInnerPadding + FloatingActionButtonDefaults.MinHeight + 20.dp + 12.dp,
        )

        Box(modifier = Modifier.fillMaxSize()) {
            PullToRefresh(
                isRefreshing = uiState.isRefreshing,
                onRefresh = {
                    actions.onRefresh()
                    refreshTick.intValue++
                },
                pullToRefreshState = pullToRefreshState,
                contentPadding = contentPadding,
                // COUI PullToRefresh forwards the nested scroll events of the app bar itself, so the
                // list must not attach the scroll behavior connection a second time.
                topAppBarScrollBehavior = scrollBehavior,
                refreshTexts = refreshTexts,
            ) {
                if (modules.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                top = innerPadding.calculateTopPadding(),
                                start = innerPadding.calculateStartPadding(layoutDirection),
                                end = innerPadding.calculateEndPadding(layoutDirection),
                                bottom = bottomInnerPadding,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        // The refresh indicator doubles as the first-load hint;
                        // only announce emptiness once loading has finished.
                        if (uiState.hasLoaded) {
                            Text(
                                text = stringResource(R.string.module_empty),
                                textAlign = TextAlign.Center,
                                color = colorScheme.labelSecondaryVariant,
                            )
                        }
                    }
                } else {
                    val latestModules = rememberUpdatedState(modules)
                    val latestRefreshing = rememberUpdatedState(uiState.isRefreshing)
                    ScrollToTopOnChange(
                        listState,
                        uiState.sortEnabledFirst,
                        uiState.sortActionFirst,
                        refreshTick.intValue,
                        isBusy = { latestRefreshing.value },
                    ) { latestModules.value }
                    ModuleCouiList(
                        modifier = Modifier
                            .fillMaxHeight()
                            .scrollEndHaptic()
                            .overScrollVertical(),
                        modules = modules,
                        updateInfoMap = uiState.updateInfo,
                        actions = actions,
                        onModuleAddShortcut = { module, type ->
                            onModuleAddShortcut(module, type)
                        },
                        contentPadding = contentPadding,
                        listState = listState,
                    )
                }
            }

            // While the search is open the results replace the list. The overlay lives in the
            // scaffold content (the COUI scaffold owns its popup host), and the app bar is painted
            // above it so the title and the search field stay visible.
            if (!searchStatus.isCollapsed()) {
                ModuleSearchResultOverlay(
                    searchStatus = searchStatus,
                    uiState = uiState,
                    actions = actions,
                    onModuleAddShortcut = { module, type ->
                        onModuleAddShortcut(module, type)
                    },
                    bottomInnerPadding = bottomInnerPadding,
                    topBarHeight = innerPadding.calculateTopPadding(),
                )
            }
        }

        // The COUI dialog host is owned by the Scaffold, so the dialog must be composed inside the
        // content scope; composing it after the Scaffold would register it on the default state
        // list that no host draws.
        ModuleShortcutDialogCoui(
            show = showShortcutDialog.value,
            onDismissRequest = { showShortcutDialog.value = false },
            shortcutState = shortcutState,
            onPickShortcutIcon = { pickShortcutIconLauncher.launch("image/*") },
            onDeleteShortcut = {
                shortcutState.deleteShortcut(context)
                showShortcutDialog.value = false
            },
            onConfirmShortcut = {
                shortcutState.createShortcut(context)
                showShortcutDialog.value = false
            },
        )
    }
}

/**
 * Sort menu of the top bar.
 *
 * The Miuix variant renders an `OverlayListPopup` that is only drawn when a Miuix popup host is
 * composed; the COUI Scaffold provides a COUI popup host instead, so the menu is rebuilt with the
 * COUI list popup primitives.
 */
@Composable
private fun ModuleSortMenu(
    uiState: ModuleUiState,
    actions: ModuleActions,
) {
    var showSortPopup by remember { mutableStateOf(false) }

    // The COUI popup anchors itself to the bounds of its parent layout, so the icon and the popup
    // share a Box to make the icon the anchor.
    Box {
        IconButton(
            onClick = { showSortPopup = true },
            holdDownState = showSortPopup,
        ) {
            Icon(
                imageVector = COUIIcons.Sort,
                tint = colorScheme.labelPrimary,
                contentDescription = null,
            )
        }
        OverlayListPopup(
            show = showSortPopup,
            popupPositionProvider = ListPopupDefaults.dropdownPositionProvider(),
            alignment = PopupPositionProvider.Align.TopEnd,
            onDismissRequest = { showSortPopup = false },
        ) {
            ListPopupColumn {
                ModulePopupMenuItem(
                    text = stringResource(R.string.module_sort_action_first),
                    selected = uiState.sortActionFirst,
                    onClick = {
                        actions.onToggleSortActionFirst()
                        showSortPopup = false
                    },
                )
                ModulePopupMenuItem(
                    text = stringResource(R.string.module_sort_enabled_first),
                    selected = uiState.sortEnabledFirst,
                    onClick = {
                        actions.onToggleSortEnabledFirst()
                        showSortPopup = false
                    },
                )
            }
        }
    }
}

/**
 * One row of a COUI list popup.
 *
 * COUI has no `DropdownImpl` equivalent for [OverlayListPopup]; its popup rows are plain content
 * inside a [ListPopupColumn], so the selection mark is drawn here with the COUI check icon.
 */
@Composable
private fun ModulePopupMenuItem(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            style = textStyles.bodyL,
            color = colorScheme.labelPrimary,
            maxLines = 1,
        )
        if (selected) {
            Icon(
                imageVector = COUIIcons.Basic.Check,
                contentDescription = null,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(20.dp),
                tint = colorScheme.primary,
            )
        }
    }
}

/**
 * Search field of the top bar: a tappable placeholder while collapsed, a real text field once the
 * search is opening.
 *
 * Keeping both states in the app bar (instead of drawing a second field in the pager like the Miuix
 * version does) keeps the bar height stable across the transition.
 */
@Composable
private fun ModuleSearchBar(
    searchStatus: SearchStatus,
    onSearchStatusChange: (SearchStatus) -> Unit,
) {
    if (searchStatus.isCollapsed()) {
        ModuleFakeSearchField(
            label = searchStatus.label,
            onClick = {
                onSearchStatusChange(searchStatus.copy(current = SearchStatus.Status.EXPANDING))
            },
        )
    } else {
        ModuleExpandingSearchField(
            searchStatus = searchStatus,
            onSearchStatusChange = onSearchStatusChange,
        )
    }
}

@Composable
private fun ModuleFakeSearchField(
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(top = 2.dp, bottom = 8.dp)
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colorScheme.cardBackground)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = COUIIcons.Basic.Search,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = colorScheme.labelTertiary,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = textStyles.bodyM,
            color = colorScheme.labelSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun ModuleExpandingSearchField(
    searchStatus: SearchStatus,
    onSearchStatusChange: (SearchStatus) -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    var textFieldValue by remember { mutableStateOf(TextFieldValue(searchStatus.searchText)) }

    LaunchedEffect(searchStatus.searchText) {
        if (textFieldValue.text != searchStatus.searchText) {
            textFieldValue = TextFieldValue(searchStatus.searchText)
        }
    }

    LaunchedEffect(Unit) {
        if (searchStatus.isAnimatingExpand()) {
            focusRequester.requestFocus()
        }
    }

    val navEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = navEventState,
        isBackEnabled = true,
        onBackCompleted = {
            onSearchStatusChange(
                searchStatus.copy(searchText = "", current = SearchStatus.Status.COLLAPSING)
            )
        },
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(top = 2.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colorScheme.cardBackground)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            BasicTextField(
                value = textFieldValue,
                onValueChange = {
                    textFieldValue = it
                    onSearchStatusChange(searchStatus.copy(searchText = it.text))
                },
                singleLine = true,
                textStyle = textStyles.bodyM.copy(color = colorScheme.labelPrimary),
                cursorBrush = SolidColor(colorScheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                decorationBox = { innerTextField ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = COUIIcons.Basic.Search,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = colorScheme.labelTertiary,
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            innerTextField()
                        }
                        if (searchStatus.searchText.isNotEmpty()) {
                            Icon(
                                imageVector = COUIIcons.Basic.SearchCleanup,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable(
                                        onClick = {
                                            textFieldValue = TextFieldValue("")
                                            onSearchStatusChange(searchStatus.copy(searchText = ""))
                                        }
                                    ),
                                tint = colorScheme.labelSecondary,
                            )
                        }
                    }
                },
            )
        }
        Text(
            text = stringResource(android.R.string.cancel),
            modifier = Modifier
                .padding(start = 12.dp)
                .clickable(
                    onClick = {
                        onSearchStatusChange(
                            searchStatus.copy(searchText = "", current = SearchStatus.Status.COLLAPSING)
                        )
                    }
                ),
            style = textStyles.buttonM,
            color = colorScheme.primary,
            maxLines = 1,
        )
    }
}

/**
 * Search results, painted over the module list while the search is open.
 *
 * The Miuix pager drew itself in the scaffold popup slot and animated its own top padding; the COUI
 * scaffold has no such slot, so the overlay is a plain surface inside the content. It is painted
 * below the app bar, which keeps its title and the search field, and its top gap is the measured top
 * bar height.
 */
@Composable
private fun ModuleSearchResultOverlay(
    searchStatus: SearchStatus,
    uiState: ModuleUiState,
    actions: ModuleActions,
    onModuleAddShortcut: (Module, ShortcutType) -> Unit,
    bottomInnerPadding: Dp,
    topBarHeight: Dp,
) {
    val surfaceAlpha by animateFloatAsState(
        targetValue = if (searchStatus.shouldExpand()) 1f else 0f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "ModuleSearchSurfaceAlpha",
    )
    val surfaceColor = colorScheme.surface

    Column(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind { drawRect(surfaceColor.copy(alpha = surfaceAlpha)) }
            .pointerInput(Unit) {
                detectTapGestures { }
            },
    ) {
        Spacer(Modifier.height(topBarHeight))
        AnimatedVisibility(
            visible = searchStatus.isExpand(),
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            ModuleSearchResults(
                uiState = uiState,
                actions = actions,
                onModuleAddShortcut = onModuleAddShortcut,
                bottomInnerPadding = bottomInnerPadding,
            )
        }
    }
}

@Composable
private fun ModuleSearchResults(
    uiState: ModuleUiState,
    actions: ModuleActions,
    onModuleAddShortcut: (Module, ShortcutType) -> Unit,
    bottomInnerPadding: Dp,
) {
    val imeBottomPadding = WindowInsets.ime.asPaddingValues().calculateBottomPadding()

    ModuleCouiList(
        modifier = Modifier
            .fillMaxSize()
            .overScrollVertical(),
        modules = uiState.searchResults,
        updateInfoMap = uiState.updateInfo,
        actions = actions,
        onModuleAddShortcut = onModuleAddShortcut,
        contentPadding = PaddingValues(
            top = 6.dp,
            bottom = maxOf(bottomInnerPadding, imeBottomPadding),
        ),
    )
}

@Composable
private fun ModuleCouiList(
    modifier: Modifier = Modifier,
    modules: List<Module>,
    updateInfoMap: Map<String, ModuleUpdateInfo>,
    actions: ModuleActions,
    onModuleAddShortcut: (Module, ShortcutType) -> Unit,
    contentPadding: PaddingValues,
    listState: LazyListState = rememberLazyListState(),
) {
    val loadingDialog = rememberLoadingDialog()
    val scope = rememberCoroutineScope()
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxHeight(),
        contentPadding = contentPadding,
        overscrollEffect = null,
    ) {
        items(
            items = modules,
            key = { it.id },
            contentType = { "module" },
        ) { module ->
            val currentModuleState = rememberUpdatedState(module)
            val moduleUpdateInfo = updateInfoMap[module.id] ?: ModuleUpdateInfo.Empty
            ModuleCouiItem(
                module = module,
                updateUrl = moduleUpdateInfo.downloadUrl,
                onUninstall = {
                    actions.onRequestUninstallConfirmation(currentModuleState.value)
                },
                onUndoUninstall = {
                    scope.launch {
                        loadingDialog.withLoading { actions.onUndoUninstallModule(module) }
                    }
                },
                onCheckChanged = { _: Boolean ->
                    scope.launch {
                        loadingDialog.withLoading {
                            actions.onToggleModule(module)
                        }
                    }
                },
                onUpdate = {
                    scope.launch {
                        loadingDialog.withLoading {
                            actions.onRequestUpdateConfirmation(currentModuleState.value, moduleUpdateInfo)
                        }
                    }
                },
                onExecuteAction = {
                    actions.onExecuteModuleAction(currentModuleState.value)
                },
                onAddActionShortcut = { type: ShortcutType ->
                    onModuleAddShortcut(currentModuleState.value, type)
                },
                onOpenWebUi = {
                    if (module.hasWebUi) {
                        actions.onOpenWebUi(module)
                    }
                },
            )
        }
    }
}

/**
 * One module card.
 *
 * The Miuix version derived its chips from `tertiaryContainer` / `secondaryContainer` and switched
 * the action icon alpha for the dark theme; COUI exposes semantic slots instead, so the update chip
 * uses the COUI orange container, the META tag the theme container and the action buttons the
 * secondary container, with no theme check.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ModuleCouiItem(
    module: Module,
    updateUrl: String,
    onUndoUninstall: () -> Unit,
    onUninstall: () -> Unit,
    onCheckChanged: (Boolean) -> Unit,
    onUpdate: () -> Unit,
    onExecuteAction: () -> Unit,
    onAddActionShortcut: (ShortcutType) -> Unit,
    onOpenWebUi: () -> Unit,
) {
    val actionContainer = colorScheme.secondaryContainer
    val actionIconTint = colorScheme.labelPrimary
    val updateBg = colorScheme.containerOrange
    val updateTint = colorScheme.orange
    val metaBg = colorScheme.containerThemeHalftone
    val metaTint = colorScheme.labelTheme
    val hasUpdate = updateUrl.isNotEmpty()
    val textDecoration = if (module.remove) TextDecoration.LineThrough else null
    val hasDescription = module.description.isNotBlank()
    val maxLinesLimit = LocalModuleDescriptionMaxLines.current
    var expanded by rememberSaveable(module.id) { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp),
        onClick = if (hasDescription) {
            { expanded = !expanded }
        } else {
            null
        },
        showIndication = hasDescription,
    ) {
        // COUI's Card defaults to a zero inside margin, so the card content applies its own.
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 4.dp),
                ) {
                    val moduleVersion = stringResource(id = R.string.module_version)
                    val moduleAuthor = stringResource(id = R.string.module_author)

                    SubcomposeLayout { constraints ->
                        val spacingPx = 6.dp.roundToPx()
                        var nameTextLayout: TextLayoutResult? = null
                        val metaPlaceable = if (module.metamodule) {
                            subcompose("meta") {
                                TagView(
                                    text = "META",
                                    colors = TagViewDefaults.tagViewColors(
                                        containerColor = metaBg,
                                        contentColor = metaTint,
                                        strokeColor = Color.Transparent,
                                    ),
                                    textSize = 10.dp,
                                )
                            }.first().measure(Constraints(0, constraints.maxWidth, 0, constraints.maxHeight))
                        } else {
                            null
                        }

                        val reserved = (metaPlaceable?.width ?: 0) + if (metaPlaceable != null) spacingPx else 0
                        val nameMax = (constraints.maxWidth - reserved).coerceAtLeast(0)
                        val namePlaceable = subcompose("name") {
                            Text(
                                text = module.name,
                                fontSize = 17.sp,
                                fontWeight = FontWeight(550),
                                color = colorScheme.labelPrimary,
                                textDecoration = textDecoration,
                                onTextLayout = { nameTextLayout = it },
                            )
                        }.first().measure(
                            Constraints(constraints.minWidth, nameMax, constraints.minHeight, constraints.maxHeight)
                        )

                        val width = (namePlaceable.width + reserved).coerceIn(constraints.minWidth, constraints.maxWidth)
                        val height = maxOf(namePlaceable.height, metaPlaceable?.height ?: 0)

                        layout(width, height) {
                            namePlaceable.placeRelative(0, 0)
                            val endX = nameTextLayout?.let { layoutRes ->
                                val last = (layoutRes.lineCount - 1).coerceAtLeast(0)
                                layoutRes.getLineRight(last).toInt()
                            } ?: namePlaceable.width
                            metaPlaceable?.placeRelative(endX + spacingPx, (height - metaPlaceable.height) / 2)
                        }
                    }
                    Text(
                        text = "$moduleVersion: ${module.version}",
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 2.dp),
                        fontWeight = FontWeight(550),
                        color = colorScheme.labelSecondaryVariant,
                        textDecoration = textDecoration,
                    )
                    Text(
                        text = "$moduleAuthor: ${module.author}",
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 1.dp),
                        fontWeight = FontWeight(550),
                        color = colorScheme.labelSecondaryVariant,
                        textDecoration = textDecoration,
                    )
                    module.preinitWarning()?.let {
                        Text(
                            text = stringResource(it),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 1.dp),
                            fontWeight = FontWeight(550),
                            color = colorScheme.error,
                        )
                    }
                }
                Switch(
                    enabled = !module.update,
                    checked = module.enabled,
                    onCheckedChange = {
                        if (it != module.enabled) onCheckChanged(it)
                    },
                )
            }

            if (hasDescription) {
                ExpandableDescriptionText(
                    text = module.description,
                    expanded = expanded,
                    maxLinesLimit = maxLinesLimit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    fontSize = 14.sp,
                    color = colorScheme.labelSecondaryVariant,
                    textDecoration = textDecoration,
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                thickness = 0.5.dp,
                color = colorScheme.divider,
            )

            Row {
                AnimatedVisibility(
                    visible = module.enabled && !module.remove && !module.update,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (module.hasActionScript) {
                            Row(
                                modifier = Modifier
                                    .heightIn(min = 35.dp)
                                    .widthIn(min = 35.dp)
                                    .clip(CircleShape)
                                    .background(actionContainer)
                                    .combinedClickable(
                                        onClick = onExecuteAction,
                                        onLongClick = { onAddActionShortcut(ShortcutType.Action) },
                                    )
                                    .padding(
                                        start = if (!module.hasWebUi && !hasUpdate) 6.dp else 0.dp,
                                        end = if (!module.hasWebUi && !hasUpdate) 8.dp else 0.dp,
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    modifier = Modifier.size(24.dp),
                                    imageVector = COUIIcons.Play,
                                    tint = actionIconTint,
                                    contentDescription = stringResource(R.string.action),
                                )
                                if (!module.hasWebUi && !hasUpdate) {
                                    Text(
                                        modifier = Modifier.padding(start = 3.dp, end = 4.dp),
                                        text = stringResource(R.string.action),
                                        color = actionIconTint,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 15.sp,
                                    )
                                }
                            }
                        }
                        if (module.hasWebUi) {
                            Row(
                                modifier = Modifier
                                    .heightIn(min = 35.dp)
                                    .widthIn(min = 35.dp)
                                    .clip(CircleShape)
                                    .background(actionContainer)
                                    .combinedClickable(
                                        onClick = onOpenWebUi,
                                        onLongClick = { onAddActionShortcut(ShortcutType.WebUI) },
                                    )
                                    .padding(horizontal = if (!module.hasActionScript && !hasUpdate) 10.dp else 0.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                // COUI has no code/browser glyph, so the WebUI action keeps the
                                // Material "code" icon that the Miuix page used.
                                Icon(
                                    modifier = Modifier.size(22.dp),
                                    imageVector = Icons.Rounded.Code,
                                    tint = actionIconTint,
                                    contentDescription = stringResource(R.string.open),
                                )
                                if (!module.hasActionScript && !hasUpdate) {
                                    Text(
                                        modifier = Modifier.padding(start = 4.dp, end = 2.dp),
                                        text = stringResource(R.string.open),
                                        color = actionIconTint,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 15.sp,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                AnimatedVisibility(
                    visible = hasUpdate,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    IconButton(
                        modifier = Modifier.padding(end = 8.dp),
                        backgroundColor = updateBg,
                        enabled = !module.remove,
                        minHeight = 35.dp,
                        minWidth = 35.dp,
                        onClick = onUpdate,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Icon(
                                modifier = Modifier.size(20.dp),
                                imageVector = COUIIcons.UploadCloud,
                                tint = updateTint,
                                contentDescription = stringResource(R.string.module_update),
                            )
                            Text(
                                modifier = Modifier.padding(start = 4.dp, end = 3.dp),
                                text = stringResource(R.string.module_update),
                                color = updateTint,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp,
                            )
                        }
                    }
                }
                IconButton(
                    minHeight = 35.dp,
                    minWidth = 35.dp,
                    onClick = if (module.remove) onUndoUninstall else onUninstall,
                    backgroundColor = if (module.remove) {
                        actionContainer.copy(alpha = 0.8f)
                    } else {
                        actionContainer
                    },
                ) {
                    val animatedPadding by animateDpAsState(
                        targetValue = if (!hasUpdate) 10.dp else 0.dp,
                        animationSpec = tween(durationMillis = 300),
                    )
                    Row(
                        modifier = Modifier.padding(horizontal = animatedPadding),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            modifier = Modifier.size(20.dp),
                            imageVector = if (module.remove) COUIIcons.Undo else COUIIcons.Delete,
                            tint = actionIconTint,
                            contentDescription = null,
                        )
                        AnimatedVisibility(
                            visible = !hasUpdate,
                            enter = expandHorizontally(),
                            exit = shrinkHorizontally(),
                        ) {
                            Text(
                                modifier = Modifier.padding(start = 4.dp, end = 3.dp),
                                text = stringResource(
                                    if (module.remove) R.string.undo else R.string.uninstall
                                ),
                                color = actionIconTint,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModuleShortcutDialogCoui(
    show: Boolean,
    onDismissRequest: () -> Unit,
    shortcutState: ModuleShortcutState,
    onPickShortcutIcon: () -> Unit,
    onDeleteShortcut: () -> Unit,
    onConfirmShortcut: () -> Unit,
) {
    val context = LocalContext.current
    val resources = LocalResources.current

    fun copyShortcutUrl() {
        val url = shortcutState.buildShortcutUrl() ?: return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("KernelSU deep link", url))
        Toast.makeText(context, resources.getString(R.string.module_shortcut_scheme_copied), Toast.LENGTH_SHORT).show()
    }

    OverlayDialog(
        show = show,
        title = stringResource(R.string.module_shortcut_title),
        onDismissRequest = onDismissRequest,
        content = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .padding(vertical = 16.dp)
                        .size(100.dp)
                        .clip(RoundedCornerShape(25.dp)),
                ) {
                    val preview = shortcutState.previewIcon
                    if (preview != null) {
                        Image(
                            bitmap = preview,
                            modifier = Modifier.size(100.dp),
                            contentDescription = null,
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .background(colorScheme.cardBackground)
                        )
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = null,
                            contentScale = FixedScale(1.5f),
                        )
                    }
                }
                Row {
                    TextButton(
                        modifier = Modifier.weight(1f),
                        text = stringResource(id = R.string.module_shortcut_icon_pick),
                        onClick = onPickShortcutIcon,
                    )
                    AnimatedVisibility(
                        visible = shortcutState.iconUri != shortcutState.defaultShortcutIconUri,
                        enter = expandHorizontally() + slideInHorizontally(initialOffsetX = { it }),
                        exit = shrinkHorizontally() + slideOutHorizontally(targetOffsetX = { it }),
                        modifier = Modifier.align(Alignment.CenterVertically),
                    ) {
                        IconButton(
                            onClick = shortcutState::resetIconToDefault,
                            modifier = Modifier.padding(start = 12.dp),
                        ) {
                            Icon(
                                imageVector = COUIIcons.Undo,
                                contentDescription = null,
                                tint = colorScheme.labelPrimary,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
                TextField(
                    value = shortcutState.name,
                    onValueChange = shortcutState::updateName,
                    label = stringResource(id = R.string.module_shortcut_name_label),
                )
                if (shortcutState.hasExistingShortcut) {
                    TextButton(
                        text = stringResource(id = R.string.module_shortcut_delete),
                        onClick = onDeleteShortcut,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                TextButton(
                    text = stringResource(id = R.string.module_shortcut_copy_scheme),
                    onClick = ::copyShortcutUrl,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TextButton(
                        text = stringResource(id = android.R.string.cancel),
                        onClick = onDismissRequest,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        text = if (shortcutState.hasExistingShortcut) {
                            stringResource(id = R.string.module_update)
                        } else {
                            stringResource(id = android.R.string.ok)
                        },
                        onClick = onConfirmShortcut,
                        colors = ButtonDefaults.textButtonColorsPrimary(),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
    )
}
