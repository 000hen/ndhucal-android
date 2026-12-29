package one.muisnowdevs.apps.ndhucalendar.model

import one.muisnowdevs.apps.ndhucalendar.source.TranslatedEvent
import uniffi.ndhucal.CalendarDate
import uniffi.ndhucal.Category
import uniffi.ndhucal.Subcategory
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs

enum class EventStatus { Upcoming, Ongoing, Ended }

enum class EventKind { Important, DayOff, Normal }

data class CalendarEntry(
    val key: String,
    val title: String,
    val englishTitle: String,
    val start: LocalDate,
    val end: LocalDate,
    val category: Category,
    val subcategory: Subcategory,
    val isImportant: Boolean,
    val source: String,
) {
    val dayCount: Long get() = ChronoUnit.DAYS.between(start, end) + 1

    fun statusOn(today: LocalDate): EventStatus = when {
        today < start -> EventStatus.Upcoming
        today > end -> EventStatus.Ended
        else -> EventStatus.Ongoing
    }

    /** The date an event is counted against: its start until it begins, then its end. */
    fun countedDateOn(today: LocalDate): LocalDate =
        if (statusOn(today) == EventStatus.Upcoming) start else end

    fun daysFrom(today: LocalDate): Int =
        abs(ChronoUnit.DAYS.between(today, countedDateOn(today))).toInt()

    fun progressOn(today: LocalDate): Float =
        ((ChronoUnit.DAYS.between(start, today) + 1f) / dayCount).coerceIn(0f, 1f)
}

/** Holidays and breaks: the days with no classes. */
val CalendarEntry.isDayOff: Boolean
    get() = category == Category.HOLIDAY || category == Category.VACATION

val CalendarEntry.kind: EventKind
    get() = when {
        isDayOff -> EventKind.DayOff
        isImportant -> EventKind.Important
        else -> EventKind.Normal
    }

fun CalendarDate.toLocalDate(): LocalDate = LocalDate.of(year, month.toInt(), day.toInt())

fun TranslatedEvent.toEntry(): CalendarEntry {
    val startDate = event.start.toLocalDate()
    val endDate = event.end.toLocalDate()

    return CalendarEntry(
        key = "$startDate/$endDate/${event.source}/${event.title}",
        title = event.title,
        englishTitle = englishTitle,
        start = startDate,
        end = endDate,
        category = event.category,
        subcategory = event.subcategory,
        isImportant = event.subcategory.isImportant(),
        source = event.source,
    )
}
