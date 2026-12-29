package one.muisnowdevs.apps.ndhucalendar.ui.component

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
    val haptics = LocalHapticFeedback.current

    ShortNavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        for (route in TopLevelRoute.entries) {
            ShortNavigationBarItem(
                selected = route == selected,
                onClick = {
                    if (route != selected) {
                        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    }
                    onSelect(route)
                },
                icon = { Icon(route.icon, contentDescription = null) },
                label = { Text(stringResource(route.nameRes)) }
            )
        }
    }
}
