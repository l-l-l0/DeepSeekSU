package me.weishu.kernelsu.ui.screen.superuser

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.ListPopupColumn
import io.github.suqi8.coui.kmp.basic.ListPopupDefaults
import io.github.suqi8.coui.kmp.basic.PopupPositionProvider
import io.github.suqi8.coui.kmp.basic.PullToRefresh
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.SmallTopAppBar
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.rememberPullToRefreshState
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.basic.ArrowRight
import io.github.suqi8.coui.kmp.icon.basic.ArrowUpDown
import io.github.suqi8.coui.kmp.icon.basic.Check
import io.github.suqi8.coui.kmp.icon.basic.More
import io.github.suqi8.coui.kmp.icon.basic.Search
import io.github.suqi8.coui.kmp.icon.basic.SearchCleanup
import io.github.suqi8.coui.kmp.overlay.OverlayListPopup
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.theme.COUITheme.textStyles
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import kotlinx.coroutines.delay
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.model.AppInfo
import me.weishu.kernelsu.ui.component.AppIconImage
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.SearchStatus
import me.weishu.kernelsu.ui.util.ownerNameForUid
import me.weishu.kernelsu.ui.viewmodel.AppSortConfig
import me.weishu.kernelsu.ui.viewmodel.AppSortType

/** Duration of the COUI search field expand/collapse transition, in milliseconds. */
private const val SEARCH_TRANSITION_MILLIS = 320L

/**
 * COUI (ColorOS 17) implementation of the superuser page.
 *
 * Mirrors [SuperUserPagerMiuix] with the COUI component set. There is no blur in the COUI build
 * (the `coui-blur` dependency is not used), so the top bar is a plain opaque bar and the content is
 * never composited through a backdrop layer; surfaces are opaque.
 *
 * The search UI follows the COUI layout instead of the Miuix offset animation: the search field
 * lives in [SmallTopAppBar]'s `bottomContent`, and while the search is open the results are painted
 * by an opaque surface inside the scaffold content. The [SearchStatus] state machine is unchanged so
 * the view model keeps working as before.
 */
@Composable
fun SuperUserPagerCoui(
    uiState: SuperUserUiState,
    actions: SuperUserActions,
    bottomInnerPadding: Dp,
) {
    val searchStatus = uiState.searchStatus
    val scrollBehavior = COUIScrollBehavior()

    // The Miuix pager completed SearchStatus transitions from the animation callbacks of its
    // animated top padding. The COUI page has no offset animation, so the transition is timed here.
    // The latest state is read after the delay so text typed while the field is still expanding is
    // not rolled back by the completion callback.
    val latestSearchStatus = rememberUpdatedState(searchStatus)
    LaunchedEffect(searchStatus.current) {
        if (searchStatus.isAnimatingExpand() || searchStatus.current == SearchStatus.Status.COLLAPSING) {
            delay(SEARCH_TRANSITION_MILLIS)
            actions.onSearchStatusChange(latestSearchStatus.value.onAnimationComplete())
        }
    }

    Scaffold(
        topBar = {
            // COUI TopAppBar is a collapsing large-title bar; SmallTopAppBar is its fixed-height
            // counterpart and matches the plain Miuix title bar this page used to have.
            SmallTopAppBar(
                color = colorScheme.backgroundWithCard,
                title = stringResource(R.string.superuser),
                navigationIcon = {
                    IconButton(onClick = actions.onOpenSulog) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Article,
                            contentDescription = stringResource(R.string.settings_sulog),
                            tint = colorScheme.labelPrimary,
                        )
                    }
                },
                actions = {
                    SortMenu(uiState = uiState, onUpdateSortConfig = actions.onUpdateSortConfig)
                    ViewOptionsMenu(
                        uiState = uiState,
                        onToggleShowSystemApps = actions.onToggleShowSystemApps,
                        onToggleShowOnlyPrimaryUserApps = actions.onToggleShowOnlyPrimaryUserApps,
                    )
                },
                scrollBehavior = scrollBehavior,
                bottomContent = {
                    SuperUserSearchBar(
                        searchStatus = searchStatus,
                        onSearchStatusChange = actions.onSearchStatusChange,
                    )
                },
            )
        },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal),
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        val lazyListState = rememberLazyListState()
        val refreshTick = remember { mutableIntStateOf(0) }
        val latestGroupedApps = rememberUpdatedState(uiState.groupedApps)
        val latestRefreshing = rememberUpdatedState(uiState.isRefreshing)
        val expandedUids = remember { mutableStateOf(setOf<Int>()) }
        val pullToRefreshState = rememberPullToRefreshState()
        val contentPadding = PaddingValues(
            top = innerPadding.calculateTopPadding() + 6.dp,
            start = innerPadding.calculateStartPadding(layoutDirection),
            end = innerPadding.calculateEndPadding(layoutDirection),
        )
        val refreshTexts = listOf(
            stringResource(R.string.refresh_pulling),
            stringResource(R.string.refresh_release),
            stringResource(R.string.refresh_refresh),
            stringResource(R.string.refresh_complete),
        )

        ScrollToTopOnChange(
            lazyListState,
            uiState.sortConfig,
            uiState.showSystemApps,
            uiState.showOnlyPrimaryUserApps,
            refreshTick.intValue,
            isBusy = { latestRefreshing.value },
        ) { latestGroupedApps.value }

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
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier
                        .fillMaxHeight()
                        .scrollEndHaptic()
                        .overScrollVertical(),
                    contentPadding = contentPadding,
                    overscrollEffect = null,
                ) {
                    items(uiState.groupedApps, key = { it.uid }, contentType = { "group" }) { group ->
                        val expanded = expandedUids.value.contains(group.uid)
                        Column {
                            GroupItem(
                                group = group,
                                onToggleExpand = {
                                    if (group.apps.size > 1) {
                                        expandedUids.value =
                                            if (expanded) expandedUids.value - group.uid else expandedUids.value + group.uid
                                    }
                                },
                            ) {
                                actions.onOpenProfile(group)
                            }
                            AnimatedVisibility(
                                visible = expanded && group.apps.size > 1,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column {
                                    group.apps.forEach { app ->
                                        SimpleAppItem(app = app)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                }
                            }
                        }
                    }
                    item {
                        Spacer(Modifier.height(bottomInnerPadding))
                    }
                }
            }

            // While the search is open the results replace the list. The overlay lives in the
            // scaffold content (the COUI scaffold owns its popup host, so there is no externally
            // supplied popup slot); the app bar is painted above it and keeps the search field.
            if (!searchStatus.isCollapsed()) {
                SearchResultOverlay(
                    searchStatus = searchStatus,
                    uiState = uiState,
                    actions = actions,
                    bottomInnerPadding = bottomInnerPadding,
                    topBarHeight = innerPadding.calculateTopPadding(),
                )
            }
        }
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
private fun SortMenu(
    uiState: SuperUserUiState,
    onUpdateSortConfig: (AppSortConfig) -> Unit,
) {
    var showSortPopup by remember { mutableStateOf(false) }
    val sortConfig = uiState.sortConfig
    val sortEntries = listOf(
        AppSortType.NAME to R.string.sort_by_name,
        AppSortType.PACKAGE_NAME to R.string.sort_by_package_name,
        AppSortType.INSTALL_TIME to R.string.sort_by_install_time,
        AppSortType.UPDATE_TIME to R.string.sort_by_update_time,
    )

    // The COUI popup anchors itself to the bounds of its parent layout, so the icon and the popup
    // share a Box to make the icon the anchor.
    Box {
        IconButton(
            onClick = { showSortPopup = true },
            holdDownState = showSortPopup,
        ) {
            Icon(
                imageVector = COUIIcons.Basic.ArrowUpDown,
                tint = colorScheme.labelPrimary,
                contentDescription = stringResource(R.string.menu_sort),
            )
        }
        OverlayListPopup(
            show = showSortPopup,
            popupPositionProvider = ListPopupDefaults.dropdownPositionProvider(),
            alignment = PopupPositionProvider.Align.TopEnd,
            onDismissRequest = { showSortPopup = false },
        ) {
            ListPopupColumn {
                sortEntries.forEach { (type, resId) ->
                    PopupMenuItem(
                        text = stringResource(resId),
                        selected = sortConfig.sortType == type,
                        onClick = {
                            onUpdateSortConfig(sortConfig.withType(type))
                            showSortPopup = false
                        },
                    )
                }
                HorizontalDivider(
                    Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                    1.5.dp,
                    colorScheme.divider,
                )
                PopupMenuItem(
                    text = stringResource(R.string.sort_reverse),
                    selected = sortConfig.reversed,
                    onClick = {
                        onUpdateSortConfig(sortConfig.toggleReversed())
                        showSortPopup = false
                    },
                )
            }
        }
    }
}

/**
 * "Show system apps" / "show only primary user apps" menu of the top bar.
 *
 * Rebuilt on the COUI list popup primitives for the same reason as [SortMenu].
 */
@Composable
private fun ViewOptionsMenu(
    uiState: SuperUserUiState,
    onToggleShowSystemApps: () -> Unit,
    onToggleShowOnlyPrimaryUserApps: () -> Unit,
) {
    var showOptionsPopup by remember { mutableStateOf(false) }
    val isMultiUser = uiState.userIds.size > 1

    Box {
        IconButton(
            onClick = { showOptionsPopup = true },
            holdDownState = showOptionsPopup,
        ) {
            Icon(
                imageVector = COUIIcons.Basic.More,
                tint = colorScheme.labelPrimary,
                contentDescription = null,
            )
        }
        OverlayListPopup(
            show = showOptionsPopup,
            popupPositionProvider = ListPopupDefaults.dropdownPositionProvider(),
            alignment = PopupPositionProvider.Align.TopEnd,
            onDismissRequest = { showOptionsPopup = false },
        ) {
            ListPopupColumn {
                PopupMenuItem(
                    text = stringResource(R.string.show_system_apps),
                    selected = uiState.showSystemApps,
                    onClick = {
                        onToggleShowSystemApps()
                        showOptionsPopup = false
                    },
                )
                if (isMultiUser) {
                    PopupMenuItem(
                        text = stringResource(R.string.show_only_primary_user_apps),
                        selected = uiState.showOnlyPrimaryUserApps,
                        onClick = {
                            onToggleShowOnlyPrimaryUserApps()
                            showOptionsPopup = false
                        },
                    )
                }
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
private fun PopupMenuItem(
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
                modifier = Modifier.padding(start = 8.dp).size(20.dp),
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
private fun SuperUserSearchBar(
    searchStatus: SearchStatus,
    onSearchStatusChange: (SearchStatus) -> Unit,
) {
    if (searchStatus.isCollapsed()) {
        FakeSearchField(
            label = searchStatus.label,
            onClick = {
                onSearchStatusChange(searchStatus.copy(current = SearchStatus.Status.EXPANDING))
            },
        )
    } else {
        ExpandingSearchField(
            searchStatus = searchStatus,
            onSearchStatusChange = onSearchStatusChange,
        )
    }
}

@Composable
private fun FakeSearchField(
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
private fun ExpandingSearchField(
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
 * Search results, painted over the app list while the search is open.
 *
 * The Miuix pager drew itself in the scaffold popup slot and animated its own top padding; the COUI
 * scaffold has no such slot, so the overlay is a plain surface inside the content. It is painted
 * below the app bar, which keeps its title and the search field, and its top gap is the measured top
 * bar height.
 */
@Composable
private fun SearchResultOverlay(
    searchStatus: SearchStatus,
    uiState: SuperUserUiState,
    actions: SuperUserActions,
    bottomInnerPadding: Dp,
    topBarHeight: Dp,
) {
    val surfaceAlpha by animateFloatAsState(
        targetValue = if (searchStatus.shouldExpand()) 1f else 0f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "SuperUserSearchSurfaceAlpha",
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
            when (searchStatus.resultStatus) {
                SearchStatus.ResultStatus.DEFAULT -> RecentlyInstalledResults(
                    uiState = uiState,
                    actions = actions,
                    bottomInnerPadding = bottomInnerPadding,
                )

                SearchStatus.ResultStatus.SHOW -> SearchResults(
                    uiState = uiState,
                    actions = actions,
                    bottomInnerPadding = bottomInnerPadding,
                )

                SearchStatus.ResultStatus.EMPTY, SearchStatus.ResultStatus.LOAD -> {}
            }
        }
    }
}

@Composable
private fun RecentlyInstalledResults(
    uiState: SuperUserUiState,
    actions: SuperUserActions,
    bottomInnerPadding: Dp,
) {
    val imeBottomPadding = WindowInsets.ime.asPaddingValues().calculateBottomPadding()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .overScrollVertical(),
    ) {
        item {
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.recently_installed),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = colorScheme.labelSecondaryVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
            )
        }
        items(uiState.recentlyInstalledResults, key = { it.uid }, contentType = { "recent-group" }) { group ->
            Column {
                GroupItem(
                    group = group,
                    onToggleExpand = {},
                ) {
                    actions.onOpenProfile(group)
                }
                AnimatedVisibility(
                    visible = group.apps.size > 1,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column {
                        group.apps.forEach { app ->
                            SimpleAppItem(app = app)
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(maxOf(bottomInnerPadding, imeBottomPadding)))
        }
    }
}

@Composable
private fun SearchResults(
    uiState: SuperUserUiState,
    actions: SuperUserActions,
    bottomInnerPadding: Dp,
) {
    val expandedSearchUids = remember { mutableStateOf(setOf<Int>()) }
    val imeBottomPadding = WindowInsets.ime.asPaddingValues().calculateBottomPadding()

    LaunchedEffect(uiState.searchResults) {
        expandedSearchUids.value = uiState.searchResults
            .filter { it.apps.size > 1 }
            .map { it.uid }
            .toSet()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .overScrollVertical(),
    ) {
        item {
            Spacer(Modifier.height(6.dp))
        }
        items(uiState.searchResults, key = { it.uid }, contentType = { "group" }) { group ->
            val expanded = expandedSearchUids.value.contains(group.uid)
            Column {
                GroupItem(
                    group = group,
                    onToggleExpand = {
                        if (group.apps.size > 1) {
                            expandedSearchUids.value =
                                if (expanded) expandedSearchUids.value - group.uid else expandedSearchUids.value + group.uid
                        }
                    },
                ) {
                    actions.onOpenProfile(group)
                }
                AnimatedVisibility(
                    visible = expanded && group.apps.size > 1,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column {
                        group.apps.forEach { app ->
                            SimpleAppItem(
                                app = app,
                                matched = group.matchedIdentifiers.contains(app.displayIdentifier),
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(maxOf(bottomInnerPadding, imeBottomPadding)))
        }
    }
}

@Composable
private fun SimpleAppItem(
    app: AppInfo,
    matched: Boolean = false,
) {
    Row {
        Box(
            modifier = Modifier
                .padding(start = 12.dp)
                .width(6.dp)
                .height(24.dp)
                .align(Alignment.CenterVertically)
                .clip(RoundedCornerShape(16.dp))
                .background(if (matched) colorScheme.primary else colorScheme.containerTheme)
        )
        Card(
            modifier = Modifier
                .padding(start = 6.dp, end = 12.dp, bottom = 6.dp)
        ) {
            // COUI's BasicComponent already carries its own 16dp/10dp inside margin, which is why
            // no explicit one is passed here.
            BasicComponent(
                title = app.label,
                summary = app.displayIdentifier,
                startAction = {
                    AppIconImage(
                        packageInfo = app.packageInfo,
                        label = app.label,
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(40.dp)
                    )
                },
            )
        }
    }
}

/**
 * One entry of the superuser list: app icon, title (the owning package name for a user group), the
 * package identifier and the status tags.
 *
 * The Miuix version derived the tag colors from `secondaryContainer` / `tertiaryContainer` and had a
 * separate light/dark branch for the unmount tag; COUI exposes semantic slots instead, so the tags
 * use the COUI green, neutral fill and theme container colors and need no theme check.
 */
@Composable
private fun GroupItem(
    group: GroupedApps,
    onToggleExpand: () -> Unit,
    onClickPrimary: () -> Unit,
) {
    // COUI has no per-tag theme containers, so the status tags use the semantic COUI color slots:
    // green for an allowed root request, neutral fill for an unmounted app, theme containers for the
    // app-defined profile and the secondary user.
    val rootBg = colorScheme.containerGreen
    val rootFg = colorScheme.green
    val unmountBg = colorScheme.fillThin
    val unmountFg = colorScheme.labelSecondary
    val customBg = colorScheme.containerThemeHalftone
    val customFg = colorScheme.labelTheme
    val userBg = colorScheme.secondaryContainer
    val userFg = colorScheme.labelPrimary

    val userId = group.uid / 100000
    val tags = remember(
        group.anyAllowSu,
        group.shouldUmount,
        group.anyCustom,
        userId,
        rootBg,
        rootFg,
        unmountBg,
        unmountFg,
        customBg,
        customFg,
        userBg,
        userFg,
    ) {
        buildList {
            if (group.anyAllowSu) add(StatusMeta("ROOT", rootBg, rootFg))
            if (group.shouldUmount) add(StatusMeta("UMOUNT", unmountBg, unmountFg))
            if (group.anyCustom) add(StatusMeta("CUSTOM", customBg, customFg))
            if (userId != 0) add(StatusMeta("USER $userId", userBg, userFg))
        }
    }
    Card(
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp),
        onClick = onClickPrimary,
        onLongPress = if (group.apps.size > 1) onToggleExpand else null,
        showIndication = true,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIconImage(
                packageInfo = group.primary.packageInfo,
                label = group.primary.label,
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(48.dp)
            )
            Column(
                modifier = Modifier
                    .weight(1f),
            ) {
                Text(
                    text = if (group.apps.size > 1) ownerNameForUid(group.uid) else group.primary.label,
                    modifier = Modifier.basicMarquee(),
                    fontWeight = FontWeight(600),
                    style = textStyles.bodyXL,
                    color = colorScheme.labelPrimary,
                    maxLines = 1,
                    softWrap = false,
                )
                Text(
                    text = if (group.apps.size > 1) {
                        stringResource(R.string.group_contains_apps, group.apps.size)
                    } else {
                        group.primary.displayIdentifier
                    },
                    modifier = Modifier.basicMarquee(),
                    style = textStyles.bodyS,
                    color = colorScheme.labelSecondaryVariant,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            if (tags.isNotEmpty()) {
                Column(
                    modifier = Modifier.padding(start = 12.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tags.forEach { tag ->
                        StatusTag(
                            label = tag.label,
                            backgroundColor = tag.bg,
                            contentColor = tag.fg,
                        )
                    }
                }
            }
            val layoutDirection = LocalLayoutDirection.current
            Icon(
                modifier = Modifier
                    .graphicsLayer {
                        if (layoutDirection == LayoutDirection.Rtl) scaleX = -1f
                    }
                    .padding(start = 8.dp)
                    .size(width = 10.dp, height = 16.dp),
                imageVector = COUIIcons.Basic.ArrowRight,
                contentDescription = null,
                tint = colorScheme.labelTertiary,
            )
        }
    }
}

/**
 * COUI counterpart of the shared `StatusTag`.
 *
 * The shared component dispatches to its Miuix implementation for [me.weishu.kernelsu.ui.UiMode.Coui],
 * so this file carries its own copy on top of a COUI text and the COUI semantic colors.
 */
@Composable
private fun StatusTag(
    label: String,
    backgroundColor: Color,
    contentColor: Color,
) {
    Box(
        modifier = Modifier
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(6.dp)
            )
    ) {
        Text(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            text = label,
            color = contentColor,
            fontSize = 9.sp,
            fontWeight = FontWeight(750),
            maxLines = 1,
            softWrap = false,
        )
    }
}
