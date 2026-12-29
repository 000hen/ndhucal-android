package one.muisnowdevs.apps.ndhucalendar.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.TextStyle
import one.muisnowdevs.apps.ndhucalendar.R
import one.muisnowdevs.apps.ndhucalendar.model.EventKind

/** Today's date, with the weekday and the week of the semester stacked opposite it. */
@Composable
fun TodayHeader(today: LocalDate, weekOfSemester: Int?, modifier: Modifier = Modifier) {
    val locale = stringsLocale()
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = dateFormatter(R.string.date_day).format(today),
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold
        )
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = today.dayOfWeek.getDisplayName(TextStyle.FULL, locale),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            if (weekOfSemester != null) {
                Text(
                    text = stringResource(R.string.week_of_semester, weekOfSemester),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .padding(start = 8.dp, top = 24.dp, end = 8.dp, bottom = 8.dp)
            .semantics { heading() },
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
}

/** Centred in the space it is given, or running off the bottom where that is too short for it. */
@Composable
fun NoEvents(modifier: Modifier = Modifier) {
    EmptyState(
        icon = Icons.Rounded.EventAvailable,
        text = stringResource(R.string.no_events),
        modifier = modifier
            .fillMaxSize()
            .wrapContentHeight({ size, space -> maxOf((space - size) / 2, 0) }, unbounded = true)
    )
}

/** Fills in for the event's page until one is open. */
@Composable
fun NoEventOpen(modifier: Modifier = Modifier) {
    EmptyState(
        icon = Icons.Rounded.TouchApp,
        text = stringResource(R.string.no_event_open),
        modifier = modifier
            .fillMaxSize()
            .wrapContentHeight()
    )
}

/** Fills in for a list with nothing in it. */
@Composable
fun EmptyState(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(112.dp)
                .background(
                    MaterialTheme.colorScheme.secondaryContainer,
                    EventKind.Important.shape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
        Text(
            text = text,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium
        )
    }
}
