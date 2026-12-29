package one.muisnowdevs.apps.ndhucalendar.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.booleanResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.scene.SinglePaneSceneStrategy
import androidx.navigation3.ui.NavDisplay
import java.time.LocalDate
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import one.muisnowdevs.apps.ndhucalendar.EventFavorite
import one.muisnowdevs.apps.ndhucalendar.R
import one.muisnowdevs.apps.ndhucalendar.model.CalendarEntry
import one.muisnowdevs.apps.ndhucalendar.ui.component.AppNavigationBar
import one.muisnowdevs.apps.ndhucalendar.ui.component.AppNavigationRail
import one.muisnowdevs.apps.ndhucalendar.ui.component.EventTransitions
import one.muisnowdevs.apps.ndhucalendar.ui.component.LocalEventTransitions
import one.muisnowdevs.apps.ndhucalendar.ui.component.LocalPageCorners
import one.muisnowdevs.apps.ndhucalendar.ui.component.NoEventOpen
import one.muisnowdevs.apps.ndhucalendar.ui.component.WithEventPane
import one.muisnowdevs.apps.ndhucalendar.ui.component.screenCornerRadius
import one.muisnowdevs.apps.ndhucalendar.ui.component.switchTransition
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.EventPageMetadata
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.EventRoute
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.LocalWindowLayout
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.NavigationState
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.TopLevelRoute
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.TwoPaneSceneStrategy
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.WindowLayout
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.rememberNavigationState
import one.muisnowdevs.apps.ndhucalendar.ui.screen.CalendarContent
import one.muisnowdevs.apps.ndhucalendar.ui.screen.CalendarState
import one.muisnowdevs.apps.ndhucalendar.ui.screen.EventScreen
import one.muisnowdevs.apps.ndhucalendar.ui.screen.FavoritesScreen
import one.muisnowdevs.apps.ndhucalendar.ui.screen.MonthScreen
import one.muisnowdevs.apps.ndhucalendar.ui.screen.NowScreen
import one.muisnowdevs.apps.ndhucalendar.viewmodel.CalendarViewModel

private val EventPageTransitions = NavDisplay.transitionSpec {
    fadeIn() togetherWith ExitTransition.KeepUntilTransitionsFinished
} + NavDisplay.popTransitionSpec {
    EnterTransition.None togetherWith fadeOut()
} + NavDisplay.predictivePopTransitionSpec {
    EnterTransition.None togetherWith fadeOut()
}

@Composable
fun CalendarApp(viewModel: CalendarViewModel = viewModel()) {
    val context = LocalContext.current
    val favorites = remember(context) { EventFavorite.getInstance(context) }

    val loadedEntries by viewModel.entries.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val favoriteKeys by favorites.favorites.collectAsState()
    val usesChineseTitles = booleanResource(R.bool.uses_chinese_titles)
    val entries = remember(loadedEntries, usesChineseTitles) {
        if (usesChineseTitles) loadedEntries else loadedEntries.map { it.copy(title = it.englishTitle) }
    }
    // Taken again on every load, so a refresh after midnight moves "today" along with it.
    val today = remember(entries) { LocalDate.now() }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceContainer) {
        CalendarNavigation(
            state = CalendarState(entries, favoriteKeys, today, isLoading, error),
            onReload = viewModel::reload,
            onFavoriteChange = favorites::setFavorite
        )
    }
}

@Composable
private fun CalendarNavigation(
    state: CalendarState,
    onReload: () -> Unit,
    onFavoriteChange: (key: String, isFavorite: Boolean) -> Unit
) {
    val navigation = rememberNavigationState()
    val layout = WindowLayout.of(LocalWindowInfo.current.containerDpSize.width)
    val haptics = LocalHapticFeedback.current
    fun goBack() {
        haptics.performHapticFeedback(HapticFeedbackType.GestureEnd)
        navigation.goBack()
    }

    fun openEvent(event: CalendarEntry) =
        navigation.openEvent(event.key, canReplace = layout.hasTwoPanes)

    val entryProvider = entryProvider<NavKey> {
        entry<TopLevelRoute> { route ->
            val reselections = remember(navigation, route) {
                navigation.reselections.filter { it == route }.map { }
            }
            CalendarContent(state, onReload) {
                when (route) {
                    TopLevelRoute.Now -> WithEventPane({ NoEventOpen() }) {
                        NowScreen(state, reselections, onReload, ::openEvent)
                    }

                    TopLevelRoute.Month ->
                        MonthScreen(state, reselections, ::openEvent, navigation::closeEvent)

                    TopLevelRoute.Favorites -> WithEventPane({ NoEventOpen() }) {
                        FavoritesScreen(state, reselections, onReload, ::openEvent)
                    }
                }
            }
        }
        entry<EventRoute>(
            clazzContentKey = { it.toString() },
            metadata = EventPageTransitions + EventPageMetadata
        ) { route ->
            val event = state.entries.firstOrNull { it.key == route.eventKey }
            if (event == null) {
                CalendarContent(state, onReload) { }
                return@entry
            }
            EventScreen(
                entry = event,
                today = state.today,
                route = route,
                isFavorite = event.key in state.favoriteKeys,
                onFavoriteChange = { onFavoriteChange(event.key, it) },
                // In a pane only the month's agenda is hidden behind the page, so only there is a way back.
                onBack = if (layout.hasTwoPanes && route.origin != TopLevelRoute.Month) null else ::goBack
            )
        }
    }

    val switch = switchTransition()

    Row(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
    ) {
        if (layout.hasRail) {
            AppNavigationRail(
                selected = navigation.topLevelRoute,
                onSelect = navigation::selectTab,
                // A growing page can overshoot its bounds, which the rail then covers.
                modifier = Modifier.zIndex(1f)
            )
        }
        SharedTransitionLayout(Modifier.weight(1f)) {
            val transitions = remember(this) { EventTransitions(this) }
            CompositionLocalProvider(
                LocalEventTransitions provides transitions,
                LocalWindowLayout provides layout,
                LocalPageCorners provides pageCorners(layout)
            ) {
                Box(Modifier.fillMaxSize()) {
                    NavDisplay(
                        entries = navigation.toDecoratedEntries(entryProvider),
                        modifier = Modifier.fillMaxSize(),
                        sceneStrategies = listOf(
                            if (layout.hasTwoPanes) TwoPaneSceneStrategy else SinglePaneSceneStrategy()
                        ),
                        transitionSpec = { switch },
                        popTransitionSpec = { switch },
                        predictivePopTransitionSpec = { switch },
                        onBack = ::goBack
                    )
                    AppNavigationBarHost(
                        navigation = navigation,
                        isVisible = !layout.hasRail && navigation.isAtTopLevel,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .renderInSharedTransitionScopeOverlay(zIndexInOverlay = 3f)
                    )
                }
            }
        }
    }
}

/** An open page reaches the screen's own corners, except along the rail. */
@Composable
private fun pageCorners(layout: WindowLayout): RoundedCornerShape {
    val screen = screenCornerRadius()
    val start = if (layout.hasRail) 0.dp else screen
    return RoundedCornerShape(start, screen, screen, start)
}

/** Slides the bar away while an event's page is open. */
@Composable
private fun AppNavigationBarHost(
    navigation: NavigationState,
    isVisible: Boolean,
    modifier: Modifier = Modifier
) {
    val slideSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    AnimatedVisibility(
        visible = isVisible,
        modifier = modifier,
        enter = slideInVertically(slideSpec) { it },
        exit = slideOutVertically(slideSpec) { it }
    ) {
        AppNavigationBar(navigation.topLevelRoute, navigation::selectTab)
    }
}
