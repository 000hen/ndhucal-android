package one.muisnowdevs.apps.ndhucalendar.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign
import one.muisnowdevs.apps.ndhucalendar.R
import one.muisnowdevs.apps.ndhucalendar.model.CalendarEntry
import one.muisnowdevs.apps.ndhucalendar.model.EventKind
import one.muisnowdevs.apps.ndhucalendar.model.MonthBar
import one.muisnowdevs.apps.ndhucalendar.model.MonthWeek
import one.muisnowdevs.apps.ndhucalendar.model.isDayOff
import one.muisnowdevs.apps.ndhucalendar.model.kind
import one.muisnowdevs.apps.ndhucalendar.model.layoutMonth
import one.muisnowdevs.apps.ndhucalendar.model.monthOnPage
import one.muisnowdevs.apps.ndhucalendar.ui.theme.Corners

private val DayHeight = 36.dp
private val DayGap = 4.dp
private val BarGap = 2.dp
private val WeekGap = 12.dp
private val MinWeekHeight = 72.dp

/**
 * Months to swipe between on a panel, each event drawn as a bar across the days it covers. Bars
 * for [entries] missing from [shownEntries] stay around invisibly, ready to fade back in.
 */
@Composable
fun MonthGrid(
    pagerState: PagerState,
    entries: List<CalendarEntry>,
    shownEntries: List<CalendarEntry>,
    selected: LocalDate,
    today: LocalDate,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val pageHeights = remember { mutableStateMapOf<Int, Int>() }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = Corners.Panel,
        color = MaterialTheme.colorScheme.surfaceBright
    ) {
        Column(Modifier.padding(top = 10.dp, bottom = 6.dp)) {
            WeekdayHeader(Modifier.padding(horizontal = 8.dp))
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.heightBetweenPages(pagerState, pageHeights),
                verticalAlignment = Alignment.Top
            ) { page ->
                val month = monthOnPage(page)
                val weeks = remember(month, entries) { layoutMonth(month, entries) }
                val shownWeeks =
                    remember(month, shownEntries) { layoutMonth(month, shownEntries) }
                Column(
                    Modifier
                        .wrapContentHeight(Alignment.Top, unbounded = true)
                        .onSizeChanged { pageHeights[page] = it.height }
                        .padding(horizontal = 8.dp)
                ) {
                    for ((week, shownWeek) in weeks zip shownWeeks) {
                        WeekRow(shownWeek, week.bars, month, selected, today, onSelect)
                    }
                }
            }
        }
    }
}

/** Follows a swipe from one page's height to the next, where a pager alone would jump. */
private fun Modifier.heightBetweenPages(
    pagerState: PagerState,
    pageHeights: Map<Int, Int>
): Modifier = layout { measurable, constraints ->
    val offset = pagerState.currentPageOffsetFraction
    val current = pageHeights[pagerState.currentPage]
    val neighbour = pageHeights[pagerState.currentPage + offset.sign.toInt()]
    val placeable = measurable.measure(
        if (current == null) constraints
        else constraints.copy(
            minHeight = 0,
            maxHeight = lerp(current, neighbour ?: current, abs(offset))
        )
    )
    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
}

@Composable
private fun WeekdayHeader(modifier: Modifier = Modifier) {
    val locale = stringsLocale()
    Row(modifier.clearAndSetSemantics { }) {
        for (day in DayOfWeek.entries) {
            Text(
                text = day.getDisplayName(TextStyle.NARROW, locale),
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun WeekRow(
    week: MonthWeek,
    allBars: List<MonthBar>,
    month: YearMonth,
    selected: LocalDate,
    today: LocalDate,
    onSelect: (LocalDate) -> Unit
) {
    val barHeight = with(LocalDensity.current) { 18.sp.toDp() }
    val shownBars = week.bars.associateBy { it.entry.key }
    val laneCount = week.bars.maxOfOrNull { it.lane + 1 } ?: 0
    val height by animateDpAsState(
        targetValue = maxOf(
            DayHeight + DayGap + (barHeight + BarGap) * laneCount + WeekGap,
            MinWeekHeight
        ),
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "week height"
    )

    Box(Modifier.height(height)) {
        Row {
            for (day in week.days) {
                val isDayOff = week.bars.any { it.entry.isDayOff && day in it.entry.start..it.entry.end }
                DayCell(
                    day = day,
                    isSelected = day == selected,
                    isToday = day == today,
                    isDayOff = isDayOff,
                    isInMonth = YearMonth.from(day) == month,
                    onClick = { onSelect(day) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }
        Box(
            Modifier
                .padding(top = DayHeight + DayGap)
                .clearAndSetSemantics { }
        ) {
            for (bar in allBars) {
                key(bar.entry.key) {
                    val shownBar = shownBars[bar.entry.key]
                    EventBar(
                        bar = bar,
                        modifier = Modifier.barPlacement(
                            bar = shownBar ?: bar,
                            isShown = shownBar != null,
                            height = barHeight
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day: LocalDate,
    isSelected: Boolean,
    isToday: Boolean,
    isDayOff: Boolean,
    isInMonth: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val isMarked = isSelected || isToday
    val markScale by animateFloatAsState(
        targetValue = if (isMarked) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "day mark"
    )
    val markColor by animateColorAsState(
        targetValue = if (isSelected || !isToday) scheme.primary else scheme.primaryContainer,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "day mark colour"
    )
    val textColor by animateColorAsState(
        targetValue = when {
            isSelected -> scheme.onPrimary
            isToday -> scheme.onPrimaryContainer
            isDayOff -> scheme.tertiary
            isInMonth -> scheme.onSurface
            else -> scheme.onSurfaceVariant.copy(alpha = 0.6f)
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "day colour"
    )
    val dateText = shortDateText(day)
    val label = if (isToday) stringResource(R.string.day_label_today, dateText) else dateText

    Box(
        modifier = modifier
            .selectable(
                selected = isSelected,
                interactionSource = null,
                indication = null,
                onClick = onClick
            )
            .semantics { contentDescription = label },
        contentAlignment = Alignment.TopCenter
    ) {
        Box(Modifier.size(DayHeight), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        scaleX = markScale
                        scaleY = markScale
                        rotationZ = (markScale - 1f) * EventKind.Important.symmetricTurn
                    }
                    .background(markColor, EventKind.Important.shape)
            )
            Text(
                text = "${day.dayOfMonth}",
                modifier = Modifier.clearAndSetSemantics { },
                color = textColor,
                fontSize = 18.sp,
                fontWeight = if (isInMonth || isMarked) FontWeight.ExtraBold else FontWeight.Medium
            )
        }
    }
}

/** Keeps a bar over its days while it slides between lanes, fading as the filter hides or shows it. */
@Composable
private fun Modifier.barPlacement(bar: MonthBar, isShown: Boolean, height: Dp): Modifier {
    val alpha by animateFloatAsState(
        targetValue = if (isShown) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "bar alpha"
    )
    val top by animateDpAsState(
        targetValue = (height + BarGap) * bar.lane + BarGap,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "bar top"
    )
    return layout { measurable, constraints ->
        val dayWidth = constraints.maxWidth / DayOfWeek.entries.size.toFloat()
        val placeable = measurable.measure(
            Constraints.fixed((dayWidth * bar.span).roundToInt(), height.roundToPx())
        )
        layout(constraints.maxWidth, constraints.minHeight) {
            placeable.placeWithLayer((dayWidth * bar.column).roundToInt(), top.roundToPx()) {
                this.alpha = alpha
            }
        }
    }
}

@Composable
private fun EventBar(bar: MonthBar, modifier: Modifier = Modifier) {
    val colors = bar.entry.kind.colors
    val isDayOff = bar.entry.isDayOff
    val isSingleDay = bar.span == 1
    val text =
        if (bar.entry.dayCount == 1L) stringResource(bar.entry.category.nameRes)
        else bar.entry.title
    val start = CornerSize(if (bar.startsHere) 50 else 0)
    val end = CornerSize(if (bar.endsHere) 50 else 0)

    Text(
        text = text,
        modifier = modifier
            .fillMaxHeight()
            .padding(horizontal = 1.dp)
            .background(
                color = if (isDayOff) colors.tile else colors.shape,
                shape = RoundedCornerShape(start, end, end, start)
            )
            .padding(horizontal = if (isSingleDay) 0.dp else 8.dp),
        color = if (isDayOff) colors.onTile else colors.onShape,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Medium,
        textAlign = if (isSingleDay) TextAlign.Center else TextAlign.Start,
        softWrap = false,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}
