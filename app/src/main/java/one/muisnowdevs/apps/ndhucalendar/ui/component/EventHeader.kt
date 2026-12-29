package one.muisnowdevs.apps.ndhucalendar.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import one.muisnowdevs.apps.ndhucalendar.R
import one.muisnowdevs.apps.ndhucalendar.model.CalendarEntry
import one.muisnowdevs.apps.ndhucalendar.model.kind
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.EventRoute
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.LocalWindowLayout
import one.muisnowdevs.apps.ndhucalendar.ui.theme.Corners

private val PaneButtonMargin = 8.dp
private val WideButtonSize = DpSize(64.dp, 48.dp)

/** The top of an event's page: its countdown writ large, over the dates it runs between. */
@Composable
fun EventHeader(
    entry: CalendarEntry,
    today: LocalDate,
    route: EventRoute,
    isFavorite: Boolean,
    onFavoriteChange: (Boolean) -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val colors = entry.kind.colors
    val turn = arrivalTurn(entry.kind.symmetricTurn)
    val buttonMargin = if (LocalWindowLayout.current.hasTwoPanes) PaneButtonMargin else 16.dp
    StatusBarIconsOver(colors.tile)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = Corners.Header,
        color = colors.tile,
        contentColor = colors.onTile
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(top = 8.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth().padding(horizontal = buttonMargin)) {
                if (onBack != null) BackButton(onBack)
                Spacer(Modifier.weight(1f))
                FavoriteToggle(isFavorite, onFavoriteChange, colors)
            }
            CountdownShape(
                entry = entry,
                today = today,
                size = 224.dp,
                modifier = Modifier.eventShapeBounds(route),
                rotation = { turn.value }
            )
            Text(
                text = entry.title,
                modifier = Modifier.padding(start = 24.dp, top = 14.dp, end = 24.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black
            )
            EventTimeline(entry, today, colors, Modifier.padding(start = 24.dp, top = 16.dp, end = 24.dp))
        }
    }
}

@Composable
private fun BackButton(onClick: () -> Unit) {
    val paneCorner = cornerInsidePane()
    FilledIconButton(
        onClick = onClick,
        shapes = IconButtonDefaults.shapes(
            shape = paneButtonShape(24.dp, topStart = paneCorner),
            pressedShape = paneButtonShape(12.dp, topStart = paneCorner)
        ),
        modifier = Modifier.size(if (paneCorner == null) DpSize(48.dp, 48.dp) else WideButtonSize),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceBright,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Icon(
            Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.back)
        )
    }
}

@Composable
private fun FavoriteToggle(
    isFavorite: Boolean,
    onFavoriteChange: (Boolean) -> Unit,
    colors: EventColors
) {
    val haptics = LocalHapticFeedback.current
    val paneCorner = cornerInsidePane()
    FilledIconToggleButton(
        checked = isFavorite,
        onCheckedChange = {
            haptics.performToggle(it)
            onFavoriteChange(it)
        },
        shapes = IconButtonDefaults.toggleableShapes(
            shape = paneButtonShape(24.dp, topEnd = paneCorner),
            pressedShape = paneButtonShape(12.dp, topEnd = paneCorner),
            checkedShape = paneButtonShape(16.dp, topEnd = paneCorner)
        ),
        modifier = Modifier.size(WideButtonSize),
        colors = IconButtonDefaults.filledIconToggleButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceBright,
            contentColor = MaterialTheme.colorScheme.onSurface,
            checkedContainerColor = colors.shape,
            checkedContentColor = colors.onShape
        )
    ) {
        Icon(
            if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
            contentDescription = stringResource(R.string.favorite)
        )
    }
}

/** In a pane, the radius that curves about the same centre as its corner, [PaneButtonMargin] further in. */
@Composable
private fun cornerInsidePane(): Dp? {
    if (!LocalWindowLayout.current.hasTwoPanes) return null

    val paneCorner = LocalPageCorners.current.topEnd
    val radius = with(LocalDensity.current) { paneCorner.toPx(Size.Zero, this).toDp() }
    return (radius - PaneButtonMargin).coerceIn(0.dp, WideButtonSize.height)
}

/** Rounded by [radius], but for a given top corner and what that leaves for the one below it. */
private fun paneButtonShape(radius: Dp, topStart: Dp? = null, topEnd: Dp? = null): RoundedCornerShape {
    fun below(top: Dp?) = minOf(radius, WideButtonSize.height - (top ?: radius))
    return RoundedCornerShape(
        topStart = topStart ?: radius,
        topEnd = topEnd ?: radius,
        bottomEnd = below(topEnd),
        bottomStart = below(topStart)
    )
}

/** The event's dates, with the one being counted to picked out in the shape's own colour. */
@Composable
private fun EventTimeline(
    entry: CalendarEntry,
    today: LocalDate,
    colors: EventColors,
    modifier: Modifier = Modifier
) {
    if (entry.dayCount == 1L) {
        TimelineDate(entry.start, isCounted = true, colors, modifier)
        return
    }

    val counted = entry.countedDateOn(today)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        EventProgress(
            progress = entry.progressOn(today),
            color = colors.accent,
            trackColor = colors.onTile.copy(alpha = 0.25f),
            thickness = 7.dp,
            height = 22.dp,
            wavelength = 40.dp
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TimelineDate(entry.start, isCounted = counted == entry.start, colors)
            TimelineDate(entry.end, isCounted = counted == entry.end, colors)
        }
    }
}

@Composable
private fun TimelineDate(
    date: LocalDate,
    isCounted: Boolean,
    colors: EventColors,
    modifier: Modifier = Modifier
) {
    val pill = Modifier
        .background(colors.shape, CircleShape)
        .padding(horizontal = 14.dp)
    Text(
        text = shortDateText(date),
        modifier = modifier
            .then(if (isCounted) pill else Modifier)
            .padding(vertical = 4.dp),
        color = if (isCounted) colors.onShape else colors.onTile,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Bold
    )
}
