package one.muisnowdevs.apps.ndhucalendar.ui.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import one.muisnowdevs.apps.ndhucalendar.model.CalendarEntry
import one.muisnowdevs.apps.ndhucalendar.ui.component.AppNavigationBarHeight
import one.muisnowdevs.apps.ndhucalendar.ui.component.LoadError
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.LocalWindowLayout

@Immutable
data class CalendarState(
    val entries: List<CalendarEntry>,
    val favoriteKeys: Set<String>,
    val today: LocalDate,
    val isLoading: Boolean,
    val error: Throwable?,
)

private enum class Phase { Loading, Failed, Ready }

/** Shows [content] once the calendar has loaded; until then, how that is going. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CalendarContent(
    state: CalendarState,
    onReload: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    // A failed refresh keeps the list it already had; only an empty one gives way.
    val phase = when {
        state.entries.isNotEmpty() -> Phase.Ready
        state.error != null -> Phase.Failed
        else -> Phase.Loading
    }

    AnimatedContent(
        targetState = phase,
        modifier = modifier.fillMaxSize(),
        label = "calendar phase"
    ) { shownPhase ->
        when (shownPhase) {
            Phase.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LoadingIndicator(Modifier.size(72.dp))
            }

            Phase.Failed -> state.error?.let { LoadError(it, onRetry = onReload) }
            Phase.Ready -> content()
        }
    }
}

/** Keeps a tab's content clear of the status bar above and the app's navigation bar below. */
@Composable
fun tabContentPadding(): PaddingValues {
    val barHeight = if (LocalWindowLayout.current.hasRail) 0.dp else AppNavigationBarHeight
    return PaddingValues(
        start = 16.dp,
        top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 16.dp,
        end = 16.dp,
        bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                barHeight + 20.dp
    )
}
