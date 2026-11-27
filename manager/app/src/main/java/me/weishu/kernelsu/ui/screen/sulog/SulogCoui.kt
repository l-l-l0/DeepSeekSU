package me.weishu.kernelsu.ui.screen.sulog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.ListPopupColumn
import io.github.suqi8.coui.kmp.basic.ListPopupDefaults
import io.github.suqi8.coui.kmp.basic.PopupPositionProvider
import io.github.suqi8.coui.kmp.basic.PullToRefresh
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.SmallTopAppBar
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.rememberPullToRefreshState
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.basic.ArrowRight
import io.github.suqi8.coui.kmp.icon.basic.Check
import io.github.suqi8.coui.kmp.icon.basic.Search
import io.github.suqi8.coui.kmp.icon.basic.SearchCleanup
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.icon.extended.Delete
import io.github.suqi8.coui.kmp.icon.extended.Filter
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.overlay.OverlayListPopup
import io.github.suqi8.coui.kmp.preference.OverlayDropdownPreference
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.theme.COUITheme.textStyles
import io.github.suqi8.coui.kmp.utils.PressFeedbackType
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import kotlinx.coroutines.delay
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.SearchStatus
import me.weishu.kernelsu.ui.component.statustag.StatusTagCoui
import me.weishu.kernelsu.ui.util.SulogEntry
import me.weishu.kernelsu.ui.util.SulogEventFilter

/** Duration of the COUI search field expand/collapse transition, in milliseconds. */
private const val SULOG_SEARCH_TRANSITION_MILLIS = 320L

/**
 * COUI (ColorOS 17) implementation of the sulog (su log) page.
 *
 * Mirrors [SulogScreenMiuix] with the COUI component set. There is no blur in the COUI build (the
 * `coui-blur` dependency is not used), so the top bar is a plain opaque bar and the content is never
 * composited through a backdrop layer.
 *
 * The search UI follows the COUI layout instead of the Miuix offset animation: the search field lives
 * in [SmallTopAppBar]'s `bottomContent`, and while the search is open the filtered entries are
 * painted by an opaque surface inside the scaffold content. The [SearchStatus] state machine is kept
 * so the filtering behaviour of the view model is unchanged.
 */
@Composable
fun SulogScreenCoui(
    state: SulogScreenState,
    actions: SulogActions,
) {
    val scrollBehavior = COUIScrollBehavior()
    val pullToRefreshState = rememberPullToRefreshState()
    val listState = rememberLazyListState()
    val fileSelector = buildSulogFileSelector(state.files, state.selectedFilePath)
    val refreshTexts = listOf(
        stringResource(R.string.refresh_pulling),
        stringResource(R.string.refresh_release),
        stringResource(R.string.refresh_refresh),
        stringResource(R.string.refresh_complete),
    )
    var searchStatus by remember { mutableStateOf(SearchStatus("")) }
    var selectedEntry by remember { mutableStateOf<SulogEntry?>(null) }

    LaunchedEffect(state.searchText, state.visibleEntries) {
        searchStatus = searchStatus.copy(
            searchText = state.searchText,
            resultStatus = if (state.searchText.isBlank()) SearchStatus.ResultStatus.DEFAULT else SearchStatus.ResultStatus.SHOW,
        )
    }

    // The Miuix pager completed SearchStatus transitions from the animation callbacks of its
    // animated top padding. The COUI page has no offset animation, so the transition is timed here.
    val latestSearchStatus = rememberUpdatedState(searchStatus)
    LaunchedEffect(searchStatus.current) {
        if (searchStatus.isAnimatingExpand() || searchStatus.current == SearchStatus.Status.COLLAPSING) {
            delay(SULOG_SEARCH_TRANSITION_MILLIS)
            searchStatus = latestSearchStatus.value.onAnimationComplete()
        }
    }

    fun onSearchStatusChange(nextStatus: SearchStatus) {
        searchStatus = nextStatus.copy(
            resultStatus = if (nextStatus.searchText.isBlank()) SearchStatus.ResultStatus.DEFAULT else SearchStatus.ResultStatus.SHOW,
        )
        actions.onSearchTextChange(nextStatus.searchText)
    }

    Scaffold(
        topBar = {
            // COUI TopAppBar is a collapsing large-title bar; SmallTopAppBar is its fixed-height
            // counterpart and matches the plain Miuix title bar this page used to have.
            SmallTopAppBar(
                color = colorScheme.backgroundWithCard,
                title = stringResource(R.string.settings_sulog),
                navigationIcon = {
                    IconButton(
                        onClick = actions.onBack,
                    ) {
                        val layoutDirection = LocalLayoutDirection.current
                        Icon(
                            modifier = Modifier.graphicsLayer {
                                if (layoutDirection == LayoutDirection.Rtl) scaleX = -1f
                            },
                            imageVector = COUIIcons.Back,
                            contentDescription = null,
                            tint = colorScheme.labelPrimary,
                        )
                    }
                },
                actions = {
                    IconButton(
                        modifier = Modifier.padding(end = 8.dp),
                        onClick = actions.onCleanFile,
                    ) {
                        Icon(
                            imageVector = COUIIcons.Delete,
                            tint = colorScheme.labelPrimary,
                            contentDescription = stringResource(R.string.sulog_clean_title),
                        )
                    }

                    SulogFilterMenu(state = state, actions = actions)
                },
                scrollBehavior = scrollBehavior,
                bottomContent = {
                    SulogSearchBar(
                        searchStatus = searchStatus,
                        onSearchStatusChange = ::onSearchStatusChange,
                    )
                },
            )
        },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal),
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        val contentPadding = PaddingValues(
            top = innerPadding.calculateTopPadding() + 6.dp,
            start = innerPadding.calculateStartPadding(layoutDirection),
            end = innerPadding.calculateEndPadding(layoutDirection),
        )
        val latestVisibleEntries = rememberUpdatedState(state.visibleEntries)

        Box(modifier = Modifier.fillMaxSize()) {
            PullToRefresh(
                isRefreshing = state.isLoading || state.isRefreshing,
                onRefresh = actions.onRefresh,
                pullToRefreshState = pullToRefreshState,
                contentPadding = contentPadding,
                // COUI PullToRefresh forwards the nested scroll events of the app bar itself, so the
                // list must not attach the scroll behavior connection a second time.
                topAppBarScrollBehavior = scrollBehavior,
                refreshTexts = refreshTexts,
            ) {
                ScrollToTopOnChange(
                    listState,
                    state.searchText,
                    state.selectedFilters,
                    state.selectedFilePath,
                ) { latestVisibleEntries.value }
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxHeight()
                        .scrollEndHaptic()
                        .overScrollVertical(),
                    contentPadding = contentPadding,
                    overscrollEffect = null,
                ) {
                    item {
                        SulogStatusSection(state, actions)
                    }

                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .padding(bottom = 12.dp),
                        ) {
                            OverlayDropdownPreference(
                                title = stringResource(R.string.sulog_log_files),
                                items = fileSelector.items,
                                enabled = fileSelector.items.isNotEmpty(),
                                selectedIndex = fileSelector.selectedIndex,
                                onSelectedIndexChange = { index ->
                                    state.files.getOrNull(index)?.let { file ->
                                        actions.onSelectFile(file.path)
                                    }
                                },
                            )
                        }
                    }

                    sulogEntriesSection(
                        entries = state.visibleEntries,
                        errorMessage = state.errorMessage,
                        onEntryClick = { selectedEntry = it },
                    )

                    item {
                        Spacer(
                            Modifier.height(
                                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                                        WindowInsets.captionBar.asPaddingValues().calculateBottomPadding()
                            )
                        )
                    }
                }
            }

            // While the search is open the filtered entries replace the list. The overlay lives in
            // the scaffold content (the COUI scaffold owns its popup host), and the app bar is
            // painted above it so the title and the search field stay visible.
            if (!searchStatus.isCollapsed()) {
                SulogSearchResultOverlay(
                    searchStatus = searchStatus,
                    state = state,
                    onEntryClick = { selectedEntry = it },
                    topBarHeight = innerPadding.calculateTopPadding(),
                )
            }
        }

        // The COUI dialog host is owned by the Scaffold, so the dialog must be composed inside the
        // content scope; composing it after the Scaffold would register it on a state list that no
        // host draws.
        SulogDetailDialogCoui(
            show = selectedEntry != null,
            entry = selectedEntry,
            onDismiss = { selectedEntry = null },
        )
    }
}

/**
 * Filter menu of the top bar.
 *
 * The Miuix variant renders an `OverlayListPopup` that is only drawn when a Miuix popup host is
 * composed; the COUI Scaffold provides a COUI popup host instead, so the menu is rebuilt with the
 * COUI list popup primitives.
 */
@Composable
private fun SulogFilterMenu(
    state: SulogScreenState,
    actions: SulogActions,
) {
    var showFilterPopup by remember { mutableStateOf(false) }

    // The COUI popup anchors itself to the bounds of its parent layout, so the icon and the popup
    // share a Box to make the icon the anchor.
    Box {
        IconButton(
            onClick = { showFilterPopup = true },
            holdDownState = showFilterPopup,
        ) {
            Icon(
                imageVector = COUIIcons.Filter,
                tint = colorScheme.labelPrimary,
                contentDescription = stringResource(R.string.sulog_filter_title),
            )
        }
        OverlayListPopup(
            show = showFilterPopup,
            popupPositionProvider = ListPopupDefaults.dropdownPositionProvider(),
            alignment = PopupPositionProvider.Align.TopEnd,
            onDismissRequest = { showFilterPopup = false },
        ) {
            ListPopupColumn {
                SulogEventFilter.entries.forEach { filter ->
                    SulogFilterMenuItem(
                        text = sulogFilterLabel(filter),
                        selected = filter in state.selectedFilters,
                        onClick = { actions.onToggleFilter(filter) },
                    )
                }
            }
        }
    }
}

/**
 * One row of the filter popup.
 *
 * COUI has no `DropdownImpl` equivalent for [OverlayListPopup]; its popup rows are plain content
 * inside a [ListPopupColumn], so the selection mark is drawn here with the COUI check icon.
 */
@Composable
private fun SulogFilterMenuItem(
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

@Composable
private fun SulogStatusSection(
    state: SulogScreenState,
    actions: SulogActions,
) {
    // Skip entirely when no banner is shown; an empty Row would still take up its bottom padding
    // above the file selector.
    val showBanner = when (state.sulogStatus) {
        "unsupported", "managed", "forced" -> true
        "supported" -> !state.isSulogEnabled
        else -> false
    }
    if (!showBanner) return

    Row(
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp),
    ) {
        when (state.sulogStatus) {
            "unsupported" -> {
                SulogWarningCard(
                    message = stringResource(R.string.sulog_unsupported_title),
                )
            }

            "managed" -> {
                SulogWarningCard(
                    message = stringResource(R.string.feature_status_managed_summary),
                )
            }

            "forced" -> {
                SulogWarningCard(
                    message = stringResource(R.string.feature_status_forced_summary),
                )
            }

            "supported" if !state.isSulogEnabled -> {
                SulogWarningCard(
                    message = stringResource(R.string.sulog_disabled_title),
                    action = {
                        TextButton(
                            text = stringResource(R.string.sulog_enable_action),
                            onClick = actions.onEnableSulog,
                            colors = ButtonDefaults.textButtonColorsPrimary(),
                        )
                    },
                )
            }

            else -> Unit
        }
    }
}

/**
 * COUI counterpart of the shared `WarningCard`.
 *
 * The shared component is built on Miuix primitives, so this file carries its own copy on top of a
 * COUI card: the tinted container comes from the COUI semantic color slots instead of Miuix's
 * `isDynamicColor` / dark-theme branching.
 */
@Composable
private fun SulogWarningCard(
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val containerColor = colorScheme.errorTextBg
    val contentColor = colorScheme.error
    Card(
        modifier = modifier,
        colors = CardDefaults.defaultColors(
            color = containerColor,
            contentColor = contentColor,
        ),
        pressFeedbackType = PressFeedbackType.Sink,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = message,
                style = textStyles.bodyS,
                color = contentColor,
            )
            action?.invoke()
        }
    }
}

private fun LazyListScope.sulogEntriesSection(
    entries: List<SulogEntry>,
    errorMessage: String?,
    onEntryClick: (SulogEntry) -> Unit,
) {
    when {
        errorMessage != null -> item {
            SulogMessageCard(
                modifier = Modifier.fillParentMaxSize(),
                title = stringResource(R.string.sulog_failed_to_load),
                summary = errorMessage,
            )
        }

        else -> itemsIndexed(entries, key = { index, entry -> "$index-${entry.key}" }) { _, entry ->
            SulogEntryCard(
                entry = entry,
                onClick = { onEntryClick(entry) },
            )
        }
    }
}

@Composable
private fun SulogEntryCard(
    entry: SulogEntry,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp),
        onClick = onClick,
        showIndication = true,
    ) {
        // COUI cards are unpadded by default, so the content row carries its own 16dp inset.
        val layoutDirection = LocalLayoutDirection.current
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = sulogEntryTitle(entry),
                    modifier = Modifier.basicMarquee(),
                    fontWeight = FontWeight(600),
                    style = textStyles.bodyXL,
                    color = colorScheme.labelPrimary,
                    maxLines = 1,
                    softWrap = false,
                )
                sulogEntryDescription(entry)?.let {
                    Text(
                        text = it,
                        style = textStyles.bodyXS,
                        color = colorScheme.labelSecondaryVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                entry.timestampText?.let {
                    Text(
                        text = it,
                        modifier = Modifier.basicMarquee(),
                        style = textStyles.bodyXS,
                        fontWeight = FontWeight(600),
                        color = colorScheme.labelSecondaryVariant,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    // COUI has no tertiary container, so the tags use the theme container and one of
                    // the semantic accent containers instead.
                    val colors = listOf(
                        colorScheme.primary to colorScheme.onPrimary,
                        colorScheme.containerTheme to colorScheme.labelOnColor,
                        colorScheme.containerBlue to colorScheme.labelOnColor,
                    )
                    sulogEntrySummaryTags(entry).forEachIndexed { index, tag ->
                        val (bg, fg) = colors.getOrElse(index) { colors.last() }
                        StatusTagCoui(label = tag, backgroundColor = bg, contentColor = fg)
                    }
                }
            }
            sulogEntryStatus(entry)?.let {
                Text(
                    text = it,
                    color = colorScheme.labelTertiary,
                    style = textStyles.bodyXS,
                    fontWeight = FontWeight(600),
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }
            Image(
                modifier = Modifier
                    .graphicsLayer {
                        if (layoutDirection == LayoutDirection.Rtl) scaleX = -1f
                    }
                    .padding(start = 8.dp)
                    .size(width = 10.dp, height = 16.dp),
                imageVector = COUIIcons.Basic.ArrowRight,
                contentDescription = null,
                colorFilter = ColorFilter.tint(colorScheme.labelTertiary),
            )
        }
    }
}

@Composable
private fun SulogMessageCard(
    modifier: Modifier,
    title: String,
    summary: String?,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                style = textStyles.headlineXS,
                fontWeight = FontWeight(600),
                color = colorScheme.labelSecondaryVariant,
            )
            if (summary != null) {
                Text(
                    text = summary,
                    style = textStyles.bodyM,
                    color = colorScheme.labelSecondaryVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SulogDetailDialogCoui(
    show: Boolean,
    entry: SulogEntry?,
    onDismiss: () -> Unit,
) {
    var lastEntry by remember { mutableStateOf(entry) }
    if (entry != null) lastEntry = entry
    val displayEntry = lastEntry ?: return
    OverlayDialog(
        show = show,
        title = sulogEntryTitle(displayEntry),
        onDismissRequest = onDismiss,
        content = {
            Column {
                SelectionContainer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState())
                        // The COUI dialog content slot is unpadded, so the body supplies its own
                        // 24dp horizontal inset while the button bar below stays full width.
                        .padding(horizontal = 24.dp),
                ) {
                    Text(
                        text = sulogEntryDetailText(displayEntry),
                        style = textStyles.bodyM,
                        fontFamily = FontFamily.Monospace,
                        color = colorScheme.labelPrimary,
                    )
                }
                Spacer(Modifier.height(12.dp))
                DialogButtonBar(
                    negative = null,
                    positive = DialogButtonBarAction(
                        text = stringResource(android.R.string.ok),
                        recommended = true,
                        onClick = onDismiss,
                    ),
                )
            }
        },
    )
}

/**
 * Search field of the top bar: a tappable placeholder while collapsed, a real text field once the
 * search is opening.
 */
@Composable
private fun SulogSearchBar(
    searchStatus: SearchStatus,
    onSearchStatusChange: (SearchStatus) -> Unit,
) {
    if (searchStatus.isCollapsed()) {
        SulogFakeSearchField(
            label = searchStatus.label,
            onClick = {
                onSearchStatusChange(searchStatus.copy(current = SearchStatus.Status.EXPANDING))
            },
        )
    } else {
        SulogExpandingSearchField(
            searchStatus = searchStatus,
            onSearchStatusChange = onSearchStatusChange,
        )
    }
}

@Composable
private fun SulogFakeSearchField(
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
private fun SulogExpandingSearchField(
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
 * Search results, painted over the entry list while the search is open.
 *
 * The Miuix pager drew itself in the scaffold popup slot; the COUI scaffold has no such slot, so the
 * overlay is a plain surface inside the content. It is painted below the app bar, which keeps the
 * title and the search field, and its top gap is the measured top bar height.
 */
@Composable
private fun SulogSearchResultOverlay(
    searchStatus: SearchStatus,
    state: SulogScreenState,
    onEntryClick: (SulogEntry) -> Unit,
    topBarHeight: Dp,
) {
    val surfaceAlpha by animateFloatAsState(
        targetValue = if (searchStatus.shouldExpand()) 1f else 0f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "SulogSearchSurfaceAlpha",
    )
    val surfaceColor: Color = colorScheme.surface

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
            val imeBottomPadding = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .overScrollVertical(),
                contentPadding = PaddingValues(
                    top = 6.dp,
                    bottom = imeBottomPadding,
                ),
                overscrollEffect = null,
            ) {
                sulogEntriesSection(
                    entries = state.visibleEntries,
                    errorMessage = state.errorMessage,
                    onEntryClick = onEntryClick,
                )
            }
        }
    }
}
