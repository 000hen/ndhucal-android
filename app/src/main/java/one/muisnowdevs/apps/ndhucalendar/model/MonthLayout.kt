package one.muisnowdevs.apps.ndhucalendar.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

private const val DaysInWeek = 7L

/** An event's stretch within one week. [column] counts from Monday, [lane] from the top. */
data class MonthBar(
    val entry: CalendarEntry,
    val column: Int,
    val span: Int,
    val lane: Int,
    val startsHere: Boolean,
    val endsHere: Boolean,
)

data class MonthWeek(val days: List<LocalDate>, val bars: List<MonthBar>)

/** The Monday-first weeks covering [month], each event placed in the first lane free for it. */
fun layoutMonth(month: YearMonth, entries: List<CalendarEntry>): List<MonthWeek> {
    val firstMonday =
        month.atDay(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val ordered = entries.sortedWith(compareBy({ it.start }, { -it.dayCount }))

    return generateSequence(firstMonday) { it.plusWeeks(1) }
        .takeWhile { it <= month.atEndOfMonth() }
        .map { monday ->
            MonthWeek(
                days = List(DaysInWeek.toInt()) { monday.plusDays(it.toLong()) },
                bars = layoutWeek(monday, ordered)
            )
        }
        .toList()
}

private fun layoutWeek(monday: LocalDate, ordered: List<CalendarEntry>): List<MonthBar> {
    val sunday = monday.plusDays(DaysInWeek - 1)
    val laneEnds = mutableListOf<Int>()

    return ordered
        .filter { it.start <= sunday && it.end >= monday }
        .map { entry ->
            val first = ChronoUnit.DAYS.between(monday, maxOf(entry.start, monday)).toInt()
            val last = ChronoUnit.DAYS.between(monday, minOf(entry.end, sunday)).toInt()
            val freeLane = laneEnds.indexOfFirst { it < first }
            val lane = if (freeLane == -1) laneEnds.size else freeLane
            if (freeLane == -1) laneEnds.add(last) else laneEnds[freeLane] = last

            MonthBar(
                entry = entry,
                column = first,
                span = last - first + 1,
                lane = lane,
                startsHere = entry.start >= monday,
                endsHere = entry.end <= sunday
            )
        }
}

private val FirstMonth = YearMonth.of(2000, 1)

/** How many months the calendar can be paged through. */
const val MonthPageCount = 100 * 12

fun monthOnPage(page: Int): YearMonth = FirstMonth.plusMonths(page.toLong())

fun pageOf(month: YearMonth): Int = FirstMonth.until(month, ChronoUnit.MONTHS).toInt()
