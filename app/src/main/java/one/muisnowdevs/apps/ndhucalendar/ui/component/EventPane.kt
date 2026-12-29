package one.muisnowdevs.apps.ndhucalendar.ui.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.EventRoute
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.LocalOpenPage
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.LocalWindowLayout
import one.muisnowdevs.apps.ndhucalendar.ui.theme.Corners

private val PaneMargin = 8.dp

/**
 * Sets [content] beside a pane for the open event's page, where the window has room for both.
 * [emptyPane] fills the pane until then; if it [holdsCards], they are what the page grows out of.
 */
@Composable
fun WithEventPane(
    emptyPane: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    emptyPaneScroll: ScrollState = rememberScrollState(),
    paneWidth: Dp? = null,
    holdsCards: Boolean = false,
    content: @Composable () -> Unit
) {
    if (!LocalWindowLayout.current.hasTwoPanes) {
        Box(modifier) { content() }
        return
    }

    Row(modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalCardsGrow provides false) {
            Box(Modifier.weight(1f)) { content() }
        }
        EventPane(
            emptyPane = emptyPane,
            emptyPaneScroll = emptyPaneScroll,
            holdsCards = holdsCards,
            modifier = if (paneWidth == null) Modifier.weight(1f) else Modifier.width(paneWidth)
        )
    }
}

/** Each content brings its own panel, at least as tall as the window, that scrolls away whole. */
@Composable
private fun EventPane(
    emptyPane: @Composable () -> Unit,
    emptyPaneScroll: ScrollState,
    holdsCards: Boolean,
    modifier: Modifier = Modifier
) {
    val corners = Corners.inside(screenCornerRadius(), PaneMargin)
    val switch = switchTransition()

    AnimatedContent(
        targetState = LocalOpenPage.current,
        modifier = modifier.fillMaxHeight(),
        transitionSpec = {
            when {
                !holdsCards ->
                    switch.targetContentEnter togetherWith ExitTransition.KeepUntilTransitionsFinished

                targetState != null ->
                    fadeIn() togetherWith ExitTransition.KeepUntilTransitionsFinished

                else -> (EnterTransition.None togetherWith fadeOut())
                    .apply { targetContentZIndex = -1f }
            }
        },
        contentKey = { it?.contentKey },
        label = "event pane"
    ) { page ->
        CompositionLocalProvider(
            LocalNavAnimatedContentScope provides this,
            LocalPageCorners provides corners,
            LocalOpenPage provides null
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(if (page == null) emptyPaneScroll else rememberScrollState())
                    .windowInsetsPadding(
                        WindowInsets.statusBars
                            .union(WindowInsets.navigationBars)
                            .only(WindowInsetsSides.Vertical)
                    )
                    .padding(top = PaneMargin, end = PaneMargin, bottom = PaneMargin)
                    .clip(corners),
                propagateMinConstraints = true
            ) {
                if (page != null) page.Content()
                else Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, content = emptyPane)
            }
        }
    }
}

/** Whether [route]'s page is open in the pane next to its card. */
@Composable
fun isOpenBeside(route: EventRoute): Boolean =
    LocalOpenPage.current?.contentKey == route.toString()
