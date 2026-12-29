package one.muisnowdevs.apps.ndhucalendar.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import one.muisnowdevs.apps.ndhucalendar.model.CalendarEntry
import one.muisnowdevs.apps.ndhucalendar.model.MonthPageCount
import one.muisnowdevs.apps.ndhucalendar.model.WeekPageCount
import one.muisnowdevs.apps.ndhucalendar.model.entriesOn
import one.muisnowdevs.apps.ndhucalendar.model.mondayOnPage
import one.muisnowdevs.apps.ndhucalendar.model.monthOnPage
import one.muisnowdevs.apps.ndhucalendar.model.pageOf
import one.muisnowdevs.apps.ndhucalendar.model.weekPageOf
import one.muisnowdevs.apps.ndhucalendar.ui.component.AgendaRow
import one.muisnowdevs.apps.ndhucalendar.ui.component.CategoryFilterSheet
import one.muisnowdevs.apps.ndhucalendar.ui.component.MonthGrid
import one.muisnowdevs.apps.ndhucalendar.ui.component.MonthHeader
import one.muisnowdevs.apps.ndhucalendar.ui.component.NoEvents
import one.muisnowdevs.apps.ndhucalendar.ui.component.SectionTitle
import one.muisnowdevs.apps.ndhucalendar.ui.component.WithEventPane
import one.muisnowdevs.apps.ndhucalendar.ui.component.rememberCalendarCollapse
import one.muisnowdevs.apps.ndhucalendar.ui.component.shortDateText
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.EventRoute
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.LocalWindowLayout
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.TopLevelRoute
import uniffi.ndhucal.Category

private val AgendaPaneWidth = 360.dp
// A lazy list needs a limit inside the pane, which scrolls as a whole and so sets none.
private val LongestAgendaHeight = 10_000.dp

/**
 * A month of events, past ones included, with the picked day's agenda underneath. Scrolling down
 * leaves only that day's week, which then takes the month's place in being swiped. With room for two
 * panes, the month stays whole and the agenda moves beside it, giving way to an open event's page.
 */
@Composable
fun MonthScreen(
    state: CalendarState,
    reselections: Flow<Unit>,
    onOpenEvent: (CalendarEntry) -> Unit,
    onCloseEvent: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasTwoPanes = LocalWindowLayout.current.hasTwoPanes
    val today by rememberUpdatedState(state.today)
    var selectedDay by rememberSaveable { mutableStateOf(state.today) }
    var isFilterOpen by rememberSaveable { mutableStateOf(false) }
    var selectedCategories by rememberSaveable { mutableStateOf(emptySet<Category>()) }

    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val pageSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val months = rememberPagerState(pageOf(YearMonth.from(state.today))) { MonthPageCount }
    val weeks = rememberPagerState(weekPageOf(state.today)) { WeekPageCount }
    val collapse = rememberCalendarCollapse(months)
    val listState = rememberLazyListState()
    val agendaScroll = rememberScrollState()

    fun select(day: LocalDate) {
        selectedDay = day
        if (collapse.isCollapsed) months.requestScrollToPage(pageOf(YearMonth.from(day)))
        else weeks.requestScrollToPage(weekPageOf(day))
        listState.requestScrollToItem(0)
        scope.launch { agendaScroll.scrollTo(0) }
        onCloseEvent()
    }

    var jump by remember { mutableStateOf<Job?>(null) }
    fun showDay(day: LocalDate) {
        select(day)
        jump = scope.launch {
            if (collapse.isCollapsed) weeks.animateScrollToPage(weekPageOf(day), animationSpec = pageSpec)
            else months.animateScrollToPage(pageOf(YearMonth.from(day)), animationSpec = pageSpec)
        }
    }

    fun dayInMonth(month: YearMonth) = when (month) {
        YearMonth.from(selectedDay) -> selectedDay
        YearMonth.from(today) -> today
        else -> month.atDay(1)
    }

    fun dayInWeek(page: Int) = when (page) {
        weekPageOf(selectedDay) -> selectedDay
        weekPageOf(today) -> today
        else -> mondayOnPage(page)
    }

    // A swipe lands on a page the picked day is not on; everything else picks the day first.
    val isJumping = { jump?.isActive == true }
    SwipeEffect(months, isJumping) { page ->
        val day = dayInMonth(monthOnPage(page))
        if (day != selectedDay) select(day)
    }
    SwipeEffect(weeks, isJumping) { page ->
        val day = dayInWeek(page)
        if (day != selectedDay) select(day)
    }

    LaunchedEffect(reselections) {
        reselections.collect {
            showDay(today)
            collapse.expand()
        }
    }

    LaunchedEffect(hasTwoPanes) { if (hasTwoPanes) collapse.expand() }

    val categories = remember(state.entries) {
        state.entries.map { it.category }.distinct().sorted()
    }
    val shownEntries = remember(state.entries, selectedCategories) {
        state.entries.filter { selectedCategories.isEmpty() || it.category in selectedCategories }
    }
    val agenda = remember(shownEntries, selectedDay) { entriesOn(shownEntries, selectedDay) }

    val padding = tabContentPadding()
    val bottomPadding = PaddingValues(bottom = padding.calculateBottomPadding())
    WithEventPane(
        emptyPane = {
            DayAgenda(
                day = selectedDay,
                entries = agenda,
                listState = listState,
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                onOpenEvent = onOpenEvent
            )
        },
        modifier = modifier,
        emptyPaneScroll = agendaScroll,
        paneWidth = AgendaPaneWidth,
        holdsCards = true
    ) {
        val monthScroll = rememberScrollState()
        Column(
            Modifier
                .fillMaxSize()
                .then(
                    if (hasTwoPanes) Modifier.verticalScroll(monthScroll).padding(bottomPadding)
                    else Modifier.nestedScroll(collapse)
                )
                .padding(start = 16.dp, top = padding.calculateTopPadding(), end = 16.dp)
        ) {
            // Scrolls nothing itself, but lets a drag on the calendar reach the collapse too.
            val dragsCollapse =
                Modifier.scrollable(rememberScrollableState { 0f }, Orientation.Vertical)
            Column(
                Modifier
                    .then(if (hasTwoPanes) Modifier else dragsCollapse)
                    .wrapContentHeight(Alignment.Top, unbounded = true)
            ) {
                val month =
                    if (collapse.isCollapsed) YearMonth.from(dayInWeek(weeks.targetPage))
                    else monthOnPage(months.targetPage)
                MonthHeader(
                    month = month,
                    isWeekly = collapse.isCollapsed,
                    onStep = { step ->
                        showDay(
                            if (collapse.isCollapsed) dayInWeek(weeks.targetPage + step)
                            else dayInMonth(monthOnPage(months.targetPage + step))
                        )
                    },
                    isFiltered = selectedCategories.isNotEmpty(),
                    onOpenFilter = { isFilterOpen = true },
                    modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
                )
                MonthGrid(
                    months = months,
                    weeks = weeks,
                    collapse = collapse,
                    entries = state.entries,
                    shownEntries = shownEntries,
                    selected = selectedDay,
                    today = today,
                    dayInWeek = ::dayInWeek,
                    onSelect = { day ->
                        if (day != selectedDay) {
                            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        }
                        showDay(day)
                    }
                )
            }
            if (!hasTwoPanes) {
                DayAgenda(
                    day = selectedDay,
                    entries = agenda,
                    listState = listState,
                    contentPadding = bottomPadding,
                    onOpenEvent = onOpenEvent,
                    modifier = Modifier.weight(1f)
                )
            }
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

@Composable
private fun DayAgenda(
    day: LocalDate,
    entries: List<CalendarEntry>,
    listState: LazyListState,
    contentPadding: PaddingValues,
    onOpenEvent: (CalendarEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier, propagateMinConstraints = true) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = LongestAgendaHeight),
            state = listState,
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            item(key = "day") { SectionTitle(shortDateText(day)) }
            itemsIndexed(entries, key = { _, entry -> entry.key }) { index, entry ->
                AgendaRow(
                    entry = entry,
                    route = EventRoute(TopLevelRoute.Month, entry.key),
                    index = index,
                    count = entries.size,
                    onClick = { onOpenEvent(entry) },
                    modifier = Modifier.animateItem()
                )
            }
        }
        AnimatedVisibility(entries.isEmpty(), enter = fadeIn(), exit = fadeOut()) {
            NoEvents(Modifier.padding(contentPadding).padding(top = 64.dp))
        }
    }
}

/** Ticks as a swipe carries [pagerState] halfway onto another page, then reports where it ends. */
@Composable
private fun SwipeEffect(pagerState: PagerState, isJumping: () -> Boolean, onSettle: (Int) -> Unit) {
    val haptics = LocalHapticFeedback.current
    val currentOnSettle by rememberUpdatedState(onSettle)

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { currentOnSettle(it) }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.drop(1).collect {
            val isSwiping = pagerState.isScrollInProgress && !isJumping()
            if (isSwiping) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        }
    }
}
