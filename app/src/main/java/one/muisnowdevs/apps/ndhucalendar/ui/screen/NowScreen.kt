package one.muisnowdevs.apps.ndhucalendar.ui.screen

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import one.muisnowdevs.apps.ndhucalendar.R
import one.muisnowdevs.apps.ndhucalendar.model.CalendarEntry
import one.muisnowdevs.apps.ndhucalendar.model.overviewOn
import one.muisnowdevs.apps.ndhucalendar.model.weekOfSemester
import one.muisnowdevs.apps.ndhucalendar.ui.component.CountdownRow
import one.muisnowdevs.apps.ndhucalendar.ui.component.HeadlineTile
import one.muisnowdevs.apps.ndhucalendar.ui.component.NoEvents
import one.muisnowdevs.apps.ndhucalendar.ui.component.RefreshButton
import one.muisnowdevs.apps.ndhucalendar.ui.component.SectionTitle
import one.muisnowdevs.apps.ndhucalendar.ui.component.TodayHeader
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.EventRoute
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.TopLevelRoute

/** Today at a glance: the most pressing event, then what else is on and what comes next. */
@Composable
fun NowScreen(
    state: CalendarState,
    reselections: Flow<Unit>,
    onReload: () -> Unit,
    onOpenEvent: (CalendarEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = state.today
    val overview = remember(state.entries, today) { overviewOn(state.entries, today) }
    val week = remember(state.entries, today) { weekOfSemester(state.entries, today) }
    val listState = rememberLazyListState()
    LaunchedEffect(reselections) { reselections.collect { listState.animateScrollToItem(0) } }

    val headline = overview.headline
    Box(modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding = tabContentPadding(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            item(key = "today") {
                Row(
                    modifier = Modifier.padding(start = 8.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TodayHeader(today, week, Modifier.weight(1f))
                    RefreshButton(state.isLoading, state.error, onReload)
                }
            }
            if (headline != null) {
                item(key = "headline") {
                    HeadlineTile(
                        entry = headline,
                        today = today,
                        route = EventRoute(TopLevelRoute.Now, headline.key),
                        onClick = { onOpenEvent(headline) }
                    )
                }
            }
            countdownSection(R.string.section_ongoing, overview.ongoing, today, onOpenEvent)
            countdownSection(R.string.section_upcoming, overview.upcoming, today, onOpenEvent)
        }
        if (headline == null) NoEvents(Modifier.padding(tabContentPadding()))
    }
}

private fun LazyListScope.countdownSection(
    @StringRes title: Int,
    entries: List<CalendarEntry>,
    today: LocalDate,
    onOpenEvent: (CalendarEntry) -> Unit
) {
    if (entries.isEmpty()) return

    item(key = title) { SectionTitle(stringResource(title)) }
    itemsIndexed(entries, key = { _, entry -> entry.key }) { index, entry ->
        CountdownRow(
            entry = entry,
            today = today,
            route = EventRoute(TopLevelRoute.Now, entry.key),
            index = index,
            count = entries.size,
            onClick = { onOpenEvent(entry) },
            modifier = Modifier.animateItem()
        )
    }
}
