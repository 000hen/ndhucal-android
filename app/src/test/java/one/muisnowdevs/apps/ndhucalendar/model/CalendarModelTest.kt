package one.muisnowdevs.apps.ndhucalendar.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import uniffi.ndhucal.Category
import uniffi.ndhucal.Subcategory
import java.time.LocalDate
import java.time.YearMonth

class CalendarModelTest {
    private val today = LocalDate.of(2026, 12, 29)

    private fun entry(
        title: String,
        start: LocalDate,
        end: LocalDate = start,
        subcategory: Subcategory = Subcategory.OTHER,
        isImportant: Boolean = false
    ) = CalendarEntry(
        key = title,
        title = title,
        englishTitle = title,
        start = start,
        end = end,
        category = Category.OTHER,
        subcategory = subcategory,
        isImportant = isImportant,
        source = ""
    )

    @Test
    fun countsToStartBeforeAnEventAndToEndFromThenOn() {
        val event = entry("event", LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 31))

        assertEquals(4, event.daysFrom(LocalDate.of(2026, 12, 10)))
        assertEquals(2, event.daysFrom(today))
        assertEquals(0, event.daysFrom(LocalDate.of(2026, 12, 31)))
        assertEquals(3, event.daysFrom(LocalDate.of(2027, 1, 3)))
    }

    @Test
    fun headlineIsTheNearestDeadlineWithTiesGoingToTheImportantOne() {
        val later = entry("later", today, today.plusDays(9))
        val routine = entry("routine", today, today.plusDays(2))
        val important = entry("important", today, today.plusDays(2), isImportant = true)
        val next = entry("next", today.plusDays(1))

        val overview = overviewOn(listOf(later, next, routine, important), today)

        assertEquals(important, overview.headline)
        assertEquals(listOf(routine, later), overview.ongoing)
        assertEquals(listOf(next), overview.upcoming)
    }

    @Test
    fun headlineFallsBackToTheNextEventWhenNothingIsOn() {
        val next = entry("next", today.plusDays(1))
        val overview = overviewOn(listOf(entry("after", today.plusDays(5)), next), today)

        assertEquals(next, overview.headline)
        assertEquals(1, overview.upcoming.size)
    }

    @Test
    fun weekOfSemesterRunsFromClassesToTheBreak() {
        val entries = listOf(
            entry("begin", LocalDate.of(2026, 9, 7), subcategory = Subcategory.CLASSES_BEGIN),
            entry("break", LocalDate.of(2027, 1, 4), subcategory = Subcategory.WINTER_BREAK)
        )

        assertNull(weekOfSemester(entries, LocalDate.of(2026, 9, 6)))
        assertEquals(1, weekOfSemester(entries, LocalDate.of(2026, 9, 7)))
        assertEquals(17, weekOfSemester(entries, today))
        assertNull(weekOfSemester(entries, LocalDate.of(2027, 1, 4)))
    }

    @Test
    fun favoritesPutEndedEventsLast() {
        val ended = entry("ended", today.minusDays(1))
        val far = entry("far", today.plusDays(20))
        val near = entry("near", today.plusDays(3))

        val favorites = favoritesByDistance(listOf(ended, far, near), setOf("ended", "far", "near"), today)

        assertEquals(listOf(near, far, ended), favorites)
    }

    @Test
    fun everyDayOfAWeekIsOnThePageOfItsMonday() {
        val monday = LocalDate.of(2026, 12, 28)
        val page = weekPageOf(monday)

        assertEquals(monday, mondayOnPage(page))
        assertEquals(page, weekPageOf(LocalDate.of(2027, 1, 3)))
        assertEquals(page + 1, weekPageOf(LocalDate.of(2027, 1, 4)))
    }

    @Test
    fun monthBarsBreakAtWeekEndsAndNeverOverlapInALane() {
        val long = entry("long", LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 9))
        val overlapping = entry("overlapping", LocalDate.of(2026, 12, 9))
        val free = entry("free", LocalDate.of(2026, 12, 11))

        val weeks = layoutMonth(YearMonth.of(2026, 12), listOf(free, overlapping, long))

        assertEquals(LocalDate.of(2026, 11, 30), weeks.first().days.first())
        assertEquals(5, weeks.size)
        assertEquals(
            listOf(MonthBar(long, 5, 2, 0, startsHere = true, endsHere = false)),
            weeks[0].bars
        )
        assertEquals(
            listOf(
                MonthBar(long, 0, 3, 0, startsHere = false, endsHere = true),
                MonthBar(overlapping, 2, 1, 1, startsHere = true, endsHere = true),
                MonthBar(free, 4, 1, 0, startsHere = true, endsHere = true)
            ),
            weeks[1].bars
        )
    }
}
