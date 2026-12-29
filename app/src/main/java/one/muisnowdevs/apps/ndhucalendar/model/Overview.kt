package one.muisnowdevs.apps.ndhucalendar.model

import uniffi.ndhucal.Subcategory
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

/** What is on now and next. [headline] is the one closest to its deadline and is in neither list. */
data class Overview(
    val headline: CalendarEntry?,
    val ongoing: List<CalendarEntry>,
    val upcoming: List<CalendarEntry>,
)

fun overviewOn(entries: List<CalendarEntry>, today: LocalDate): Overview {
    val ongoing = entries
        .filter { it.statusOn(today) == EventStatus.Ongoing }
        .sortedWith(compareBy({ it.end }, { !it.isImportant }))
    val upcoming = entries
        .filter { it.statusOn(today) == EventStatus.Upcoming }
        .sortedBy { it.start }
    val headline = ongoing.firstOrNull() ?: upcoming.firstOrNull()

    return Overview(headline, ongoing - setOfNotNull(headline), upcoming - setOfNotNull(headline))
}

private val SemesterEnds =
    setOf(Subcategory.SEMESTER_END, Subcategory.WINTER_BREAK, Subcategory.SUMMER_BREAK)

/** Weeks since classes began, counting from one; null between semesters. */
fun weekOfSemester(entries: List<CalendarEntry>, today: LocalDate): Int? {
    val classesBegin = entries
        .filter { it.subcategory == Subcategory.CLASSES_BEGIN && it.start <= today }
        .maxOfOrNull { it.start } ?: return null
    val hasEnded = entries.any {
        it.subcategory in SemesterEnds && it.start > classesBegin && it.start <= today
    }
    if (hasEnded) return null

    val firstMonday = classesBegin.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    return (ChronoUnit.WEEKS.between(firstMonday, today) + 1).toInt()
}

fun favoritesByDistance(
    entries: List<CalendarEntry>,
    favoriteKeys: Set<String>,
    today: LocalDate
): List<CalendarEntry> = entries
    .filter { it.key in favoriteKeys }
    .sortedWith(
        compareBy({ it.statusOn(today) == EventStatus.Ended }, { it.daysFrom(today) })
    )

/** The events [day] falls within: those starting that day first, then those carried over. */
fun entriesOn(entries: List<CalendarEntry>, day: LocalDate): List<CalendarEntry> =
    entries.filter { day in it.start..it.end }.sortedBy { it.start != day }
