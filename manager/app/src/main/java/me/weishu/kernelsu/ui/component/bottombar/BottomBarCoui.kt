package me.weishu.kernelsu.ui.component.bottombar

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import io.github.suqi8.coui.kmp.basic.NavigationBar
import io.github.suqi8.coui.kmp.basic.NavigationBarItem
import io.github.suqi8.coui.kmp.theme.COUITheme
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.ui.LocalMainPagerState

/**
 * COUI (ColorOS 17) bottom navigation bar.
 *
 * The floating / blurred variant is Miuix specific; COUI draws the ColorOS material itself, so the
 * bar is always the standard [NavigationBar] here.
 */
@Composable
fun BottomBarCoui(
    navigationBadge: NavigationBadgeState,
    modifier: Modifier,
) {
    val fullFeatured = Natives.isFullFeatured()
    if (!fullFeatured) return

    val mainState = LocalMainPagerState.current

    val items = BottomBarDestination.entries.map { destination ->
        Pair(stringResource(destination.label), destination.icon)
    }

    NavigationBar(
        modifier = modifier,
        color = COUITheme.colorScheme.backgroundWithCard,
        content = {
            items.forEachIndexed { index, (label, icon) ->
                NavigationBarItem(
                    selected = mainState.selectedPage == index,
                    onClick = { mainState.animateToPage(index) },
                    icon = icon,
                    label = label,
                    modifier = Modifier.weight(1f),
                    badge = navigationBadgeCount(index, navigationBadge),
                )
            }
        },
    )
}

/** COUI badges are count based, so the badge state is reduced to a plain number. */
internal fun navigationBadgeCount(
    index: Int,
    state: NavigationBadgeState,
): Int? = badgeFor(index, state)?.count?.takeIf { it > 0 }
