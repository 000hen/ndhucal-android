package one.muisnowdevs.apps.ndhucalendar.ui.component

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import one.muisnowdevs.apps.ndhucalendar.R
import one.muisnowdevs.apps.ndhucalendar.model.CalendarEntry
import one.muisnowdevs.apps.ndhucalendar.model.EventStatus

/** The language the strings resolved to, which can differ from the system's. */
@Composable
fun stringsLocale(): Locale = Locale.forLanguageTag(stringResource(R.string.language_tag))

@Composable
fun dateFormatter(@StringRes pattern: Int): DateTimeFormatter {
    val patternText = stringResource(pattern)
    val locale = stringsLocale()
    return remember(patternText, locale) { DateTimeFormatter.ofPattern(patternText, locale) }
}

@Composable
fun shortDateText(date: LocalDate): String = dateFormatter(R.string.date_short).format(date)

@Composable
fun rangeText(entry: CalendarEntry): String =
    if (entry.dayCount == 1L) shortDateText(entry.start)
    else stringResource(R.string.date_range, shortDateText(entry.start), shortDateText(entry.end))

/** Only the date that matters now: when an ongoing event ends, or when an upcoming one starts. */
@Composable
fun nextDateText(entry: CalendarEntry, today: LocalDate): String = when (entry.statusOn(today)) {
    EventStatus.Ongoing -> stringResource(R.string.until_date, shortDateText(entry.end))
    EventStatus.Upcoming ->
        if (entry.dayCount == 1L) shortDateText(entry.start)
        else stringResource(R.string.from_date, shortDateText(entry.start))

    EventStatus.Ended -> rangeText(entry)
}

@Composable
fun statusText(entry: CalendarEntry, today: LocalDate): String {
    val days = entry.daysFrom(today)
    if (days == 0) return stringResource(R.string.status_ends_today)

    val status = when (entry.statusOn(today)) {
        EventStatus.Ongoing -> R.plurals.status_ends_in
        EventStatus.Upcoming -> R.plurals.status_starts_in
        EventStatus.Ended -> R.plurals.status_ended_ago
    }
    return pluralStringResource(status, days, days)
}
