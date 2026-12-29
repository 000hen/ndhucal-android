package one.muisnowdevs.apps.ndhucalendar.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import one.muisnowdevs.apps.ndhucalendar.model.CalendarEntry
import one.muisnowdevs.apps.ndhucalendar.model.EventStatus
import one.muisnowdevs.apps.ndhucalendar.model.kind
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.EventRoute
import one.muisnowdevs.apps.ndhucalendar.ui.theme.Corners

/** A row counting down to an event, with its progress underneath while it is on. */
@Composable
fun CountdownRow(
    entry: CalendarEntry,
    today: LocalDate,
    route: EventRoute,
    index: Int,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    EventRow(
        route = route,
        index = index,
        count = count,
        onClick = onClick,
        modifier = modifier,
        leading = {
            CountdownShape(
                entry = entry,
                today = today,
                size = 46.dp,
                modifier = Modifier.eventShapeBounds(route),
                showUnit = false
            )
        }
    ) {
        if (entry.statusOn(today) != EventStatus.Ongoing) {
            EventRowText(entry.title, rangeText(entry))
            return@EventRow
        }
        Column {
            Row {
                EventRowTitle(
                    entry.title,
                    Modifier
                        .weight(1f)
                        .alignByBaseline()
                )
                EventRowDate(
                    nextDateText(entry, today),
                    Modifier
                        .padding(start = 12.dp)
                        .alignByBaseline()
                )
            }
            EventProgress(
                progress = entry.progressOn(today),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

/** A row for a day's agenda, where the event's shape alone tells its kind. */
@Composable
fun AgendaRow(
    entry: CalendarEntry,
    route: EventRoute,
    index: Int,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    EventRow(
        route = route,
        index = index,
        count = count,
        onClick = onClick,
        modifier = modifier,
        leading = {
            Box(
                Modifier
                    .eventShapeBounds(route)
                    .size(24.dp)
                    .background(entry.kind.colors.shape, entry.kind.shape)
            )
        }
    ) {
        EventRowText(entry.title, rangeText(entry))
    }
}

@Composable
private fun EventRow(
    route: EventRoute,
    index: Int,
    count: Int,
    onClick: () -> Unit,
    leading: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val corners = Corners.segment(index, count)
    val color = MaterialTheme.colorScheme.surfaceBright
    SegmentedListItem(
        selected = isOpenBeside(route),
        onClick = onClick,
        shapes = ListItemDefaults.shapes(shape = corners, selectedShape = Corners.segment(0, 1)),
        modifier = modifier
            .eventCardBounds(route, corners, color)
            .fillMaxWidth()
            .heightIn(min = 64.dp),
        leadingContent = leading,
        verticalAlignment = Alignment.CenterVertically,
        colors = ListItemDefaults.segmentedColors(
            containerColor = color,
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        contentPadding = PaddingValues(start = 10.dp, top = 8.dp, end = 16.dp, bottom = 8.dp),
        content = content
    )
}

@Composable
private fun EventRowText(title: String, date: String) {
    Column {
        EventRowTitle(title)
        EventRowDate(date)
    }
}

@Composable
private fun EventRowTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun EventRowDate(date: String, modifier: Modifier = Modifier) {
    Text(
        text = date,
        modifier = modifier,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium
    )
}
