package one.muisnowdevs.apps.ndhucalendar.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import one.muisnowdevs.apps.ndhucalendar.model.CalendarEntry
import one.muisnowdevs.apps.ndhucalendar.model.EventKind
import one.muisnowdevs.apps.ndhucalendar.model.kind
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.EventRoute
import one.muisnowdevs.apps.ndhucalendar.ui.theme.Corners

/** The most pressing event, wide enough to lead the screen. */
@Composable
fun HeadlineTile(
    entry: CalendarEntry,
    today: LocalDate,
    route: EventRoute,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EventKind.Important.colors
    EventTile(colors, route, onClick, modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .heightIn(min = 160.dp)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TileShape(entry, today, route, colors, size = 136.dp)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black
                )
                TileDate(entry, today)
            }
        }
    }
}

@Composable
fun FavoriteTile(
    entry: CalendarEntry,
    today: LocalDate,
    route: EventRoute,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = entry.kind.colors
    EventTile(colors, route, onClick, modifier.heightIn(min = 236.dp)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TileShape(entry, today, route, colors, size = 112.dp)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = entry.title,
                    modifier = Modifier.padding(bottom = 12.dp),
                    style = MaterialTheme.typography.titleLarge.copy(hyphens = Hyphens.Auto),
                    fontWeight = FontWeight.Black
                )
                TileDate(entry, today)
            }
        }
    }
}

@Composable
private fun EventTile(
    colors: EventColors,
    route: EventRoute,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val isOpen = isOpenBeside(route)
    val outline by animateColorAsState(
        targetValue = if (isOpen) colors.accent else colors.accent.copy(alpha = 0f),
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "tile outline"
    )

    Surface(
        selected = isOpen,
        onClick = onClick,
        modifier = modifier.eventCardBounds(route, Corners.Tile, colors.tile),
        shape = Corners.Tile,
        color = colors.tile,
        contentColor = colors.onTile,
        border = BorderStroke(3.dp, outline),
        content = content
    )
}

@Composable
private fun TileShape(
    entry: CalendarEntry,
    today: LocalDate,
    route: EventRoute,
    colors: EventColors,
    size: Dp
) {
    val turn = arrivalTurn(entry.kind.symmetricTurn)
    CountdownShape(
        entry = entry,
        today = today,
        size = size,
        modifier = Modifier.eventShapeBounds(route),
        colors = colors,
        rotation = { turn.value }
    )
}

@Composable
private fun TileDate(entry: CalendarEntry, today: LocalDate) {
    Text(
        text = nextDateText(entry, today),
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium
    )
}
