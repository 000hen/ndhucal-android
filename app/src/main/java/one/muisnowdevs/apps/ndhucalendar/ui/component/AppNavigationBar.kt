package one.muisnowdevs.apps.ndhucalendar.ui.component

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import one.muisnowdevs.apps.ndhucalendar.R
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.TopLevelRoute

/** The bar's height above the system's own navigation area. */
val AppNavigationBarHeight = 64.dp

@get:StringRes
private val TopLevelRoute.nameRes: Int
    get() = when (this) {
        TopLevelRoute.Now -> R.string.tab_now
        TopLevelRoute.Month -> R.string.tab_month
        TopLevelRoute.Favorites -> R.string.tab_favorites
    }

private val TopLevelRoute.icon: ImageVector
    get() = when (this) {
        TopLevelRoute.Now -> Icons.Rounded.Schedule
        TopLevelRoute.Month -> Icons.Rounded.CalendarMonth
        TopLevelRoute.Favorites -> Icons.Rounded.Star
    }

@Composable
fun AppNavigationBar(
    selected: TopLevelRoute,
    onSelect: (TopLevelRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    val select = selectWithTick(selected, onSelect)

    ShortNavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        for (route in TopLevelRoute.entries) {
            ShortNavigationBarItem(
                selected = route == selected,
                onClick = { select(route) },
                icon = { Icon(route.icon, contentDescription = null) },
                label = { Text(stringResource(route.nameRes)) }
            )
        }
    }
}

@Composable
fun AppNavigationRail(
    selected: TopLevelRoute,
    onSelect: (TopLevelRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    val select = selectWithTick(selected, onSelect)

    WideNavigationRail(
        modifier = modifier,
        colors = WideNavigationRailDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        header = { if (LocalWindowInfo.current.containerDpSize.height >= 480.dp) AppIcon() },
        arrangement = Arrangement.Center
    ) {
        for (route in TopLevelRoute.entries) {
            WideNavigationRailItem(
                selected = route == selected,
                onClick = { select(route) },
                icon = { Icon(route.icon, contentDescription = null) },
                label = { Text(stringResource(route.nameRes)) },
                railExpanded = false
            )
        }
    }
}

/** The launcher's themed icon: its layers are 108 wide, of which the mask shows the middle 72. */
@Composable
private fun AppIcon() {
    Box(
        modifier = Modifier
            .padding(start = 24.dp)
            .size(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(R.drawable.ic_launcher_monochrome),
            contentDescription = null,
            modifier = Modifier.requiredSize(72.dp),
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun selectWithTick(
    selected: TopLevelRoute,
    onSelect: (TopLevelRoute) -> Unit
): (TopLevelRoute) -> Unit {
    val haptics = LocalHapticFeedback.current
    return { route ->
        if (route != selected) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        onSelect(route)
    }
}
