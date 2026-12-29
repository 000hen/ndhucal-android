package one.muisnowdevs.apps.ndhucalendar.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import one.muisnowdevs.apps.ndhucalendar.R
import one.muisnowdevs.apps.ndhucalendar.model.CalendarEntry
import one.muisnowdevs.apps.ndhucalendar.model.MonthPageCount
import one.muisnowdevs.apps.ndhucalendar.model.entriesOn
import one.muisnowdevs.apps.ndhucalendar.model.monthOnPage
import one.muisnowdevs.apps.ndhucalendar.model.pageOf
import one.muisnowdevs.apps.ndhucalendar.ui.component.AgendaRow
import one.muisnowdevs.apps.ndhucalendar.ui.component.CategoryFilterSheet
import one.muisnowdevs.apps.ndhucalendar.ui.component.EmptyText
import one.muisnowdevs.apps.ndhucalendar.ui.component.MonthGrid
import one.muisnowdevs.apps.ndhucalendar.ui.component.MonthHeader
import one.muisnowdevs.apps.ndhucalendar.ui.component.SectionTitle
import one.muisnowdevs.apps.ndhucalendar.ui.component.shortDateText
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.EventRoute
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.TopLevelRoute
import uniffi.ndhucal.Category

/** A month of events, past ones included, with the picked day's agenda underneath. */
@Composable
fun MonthScreen(
    state: CalendarState,
    reselections: Flow<Unit>,
    onOpenEvent: (CalendarEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val today by rememberUpdatedState(state.today)
    var selectedDay by rememberSaveable { mutableStateOf(state.today) }
    var isFilterOpen by rememberSaveable { mutableStateOf(false) }
    var selectedCategories by rememberSaveable { mutableStateOf(emptySet<Category>()) }

    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val pageSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val pagerState = rememberPagerState(pageOf(YearMonth.from(state.today))) { MonthPageCount }

    var jump by remember { mutableStateOf<Job?>(null) }
    fun showDay(day: LocalDate) {
        selectedDay = day
        val page = pageOf(YearMonth.from(day))
        jump = scope.launch { pagerState.animateScrollToPage(page, animationSpec = pageSpec) }
    }

    fun firstDayShown(month: YearMonth) =
        if (month == YearMonth.from(today)) today else month.atDay(1)

    // A swipe lands on a month the picked day is not in; everything else picks the day first.
    LaunchedEffect(pagerState) {
        snapshotFlow { monthOnPage(pagerState.settledPage) }.collect { month ->
            if (month != YearMonth.from(selectedDay)) selectedDay = firstDayShown(month)
        }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.drop(1).collect {
            val isSwiping = jump?.isActive != true
            if (isSwiping) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(reselections) {
        reselections.collect {
            showDay(today)
            listState.animateScrollToItem(0)
        }
    }

    val categories = remember(state.entries) {
        state.entries.map { it.category }.distinct().sorted()
    }
    val shownEntries = remember(state.entries, selectedCategories) {
        state.entries.filter { selectedCategories.isEmpty() || it.category in selectedCategories }
    }
    val agenda = remember(shownEntries, selectedDay) { entriesOn(shownEntries, selectedDay) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = tabContentPadding(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        item(key = "month") {
            MonthHeader(
                month = monthOnPage(pagerState.targetPage),
                onMonthChange = { showDay(firstDayShown(it)) },
                isFiltered = selectedCategories.isNotEmpty(),
                onOpenFilter = { isFilterOpen = true },
                modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
            )
        }
        item(key = "grid") {
            MonthGrid(
                pagerState = pagerState,
                entries = state.entries,
                shownEntries = shownEntries,
                selected = selectedDay,
                today = today,
                onSelect = { day ->
                    if (day != selectedDay) {
                        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    }
                    showDay(day)
                }
            )
        }
        item(key = "day") { SectionTitle(shortDateText(selectedDay)) }
        if (agenda.isEmpty()) {
            item(key = "empty") {
                EmptyText(
                    text = stringResource(R.string.no_events),
                    modifier = Modifier.animateItem(placementSpec = null)
                )
            }
        }
        itemsIndexed(agenda, key = { _, entry -> entry.key }) { index, entry ->
            AgendaRow(
                entry = entry,
                route = EventRoute(TopLevelRoute.Month, entry.key),
                index = index,
                count = agenda.size,
                onClick = { onOpenEvent(entry) },
                // Placement stays unanimated: chasing the grid as it resizes would trail behind it.
                modifier = Modifier.animateItem(placementSpec = null)
            )
        }
    }

    if (isFilterOpen) {
        CategoryFilterSheet(
            categories = categories,
            selected = selectedCategories,
            onApply = { selectedCategories = it },
            onDismissRequest = { isFilterOpen = false }
        )
    }
}
