package one.muisnowdevs.apps.ndhucalendar.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

private val StartRoute = TopLevelRoute.Now

@Composable
fun rememberNavigationState(): NavigationState {
    val topLevelRoute = rememberSaveable { mutableStateOf(StartRoute) }
    val backStacks = TopLevelRoute.entries.associateWith { rememberNavBackStack(it) }
    return remember { NavigationState(topLevelRoute, backStacks) }
}

/** One back stack per tab; leaving any other tab goes back through [StartRoute] first. */
class NavigationState(
    topLevelRoute: MutableState<TopLevelRoute>,
    private val backStacks: Map<TopLevelRoute, NavBackStack<NavKey>>
) {
    var topLevelRoute by topLevelRoute
        private set

    private val currentStack get() = backStacks.getValue(topLevelRoute)

    val isAtTopLevel: Boolean get() = currentStack.last() is TopLevelRoute

    private val _reselections = MutableSharedFlow<TopLevelRoute>(extraBufferCapacity = 1)
    val reselections: SharedFlow<TopLevelRoute> = _reselections.asSharedFlow()

    fun selectTab(route: TopLevelRoute) {
        if (route != topLevelRoute) {
            topLevelRoute = route
            return
        }
        closeEvent()
        _reselections.tryEmit(route)
    }

    /** With [canReplace] unset, an open event stays: a second tap can land on a growing card. */
    fun openEvent(eventKey: String, canReplace: Boolean) {
        val route = EventRoute(topLevelRoute, eventKey)
        if (isAtTopLevel) currentStack.add(route)
        else if (canReplace) currentStack[currentStack.lastIndex] = route
    }

    fun closeEvent() {
        if (!isAtTopLevel) currentStack.removeLastOrNull()
    }

    fun goBack() {
        if (isAtTopLevel) topLevelRoute = StartRoute else closeEvent()
    }

    @Composable
    fun toDecoratedEntries(
        entryProvider: (NavKey) -> NavEntry<NavKey>
    ): List<NavEntry<NavKey>> {
        val entriesByTab = backStacks.mapValues { (_, stack) ->
            rememberDecoratedNavEntries(
                backStack = stack,
                entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
                entryProvider = entryProvider
            )
        }
        return listOf(StartRoute, topLevelRoute).distinct().flatMap(entriesByTab::getValue)
    }
}
