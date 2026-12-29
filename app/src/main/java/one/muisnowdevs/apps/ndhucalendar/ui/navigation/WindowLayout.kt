package one.muisnowdevs.apps.ndhucalendar.ui.navigation

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** What the window has room for: a rail in place of the bar, then a pane for the event's page. */
enum class WindowLayout(val hasRail: Boolean, val hasTwoPanes: Boolean) {
    Compact(hasRail = false, hasTwoPanes = false),
    Medium(hasRail = true, hasTwoPanes = false),
    Expanded(hasRail = true, hasTwoPanes = true);

    companion object {
        fun of(width: Dp): WindowLayout = when {
            width < 600.dp -> Compact
            width < 840.dp -> Medium
            else -> Expanded
        }
    }
}

val LocalWindowLayout = staticCompositionLocalOf { WindowLayout.Compact }
