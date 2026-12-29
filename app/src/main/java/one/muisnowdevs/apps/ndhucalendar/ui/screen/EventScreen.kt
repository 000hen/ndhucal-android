package one.muisnowdevs.apps.ndhucalendar.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import one.muisnowdevs.apps.ndhucalendar.model.CalendarEntry
import one.muisnowdevs.apps.ndhucalendar.ui.component.EventFacts
import one.muisnowdevs.apps.ndhucalendar.ui.component.EventHeader
import one.muisnowdevs.apps.ndhucalendar.ui.component.eventPageBounds
import one.muisnowdevs.apps.ndhucalendar.ui.component.eventPageColor
import one.muisnowdevs.apps.ndhucalendar.ui.component.eventPageFade
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.EventRoute
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.LocalWindowLayout

/** One event in full, grown out of the card that opened it. Without [onBack] it has no button for it. */
@Composable
fun EventScreen(
    entry: CalendarEntry,
    today: LocalDate,
    route: EventRoute,
    isFavorite: Boolean,
    onFavoriteChange: (Boolean) -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val isInPane = LocalWindowLayout.current.hasTwoPanes
    val pageColor = if (isInPane) scheme.surfaceContainerHigh else scheme.surfaceContainer

    Surface(
        modifier = modifier
            .eventPageBounds(route)
            .fillMaxSize(),
        color = eventPageColor(route, pageColor)
    ) {
        Column(
            Modifier
                .eventPageFade()
                .then(if (isInPane) Modifier else Modifier.verticalScroll(rememberScrollState()))
        ) {
            EventHeader(entry, today, route, isFavorite, onFavoriteChange, onBack)
            EventFacts(
                entry = entry,
                modifier = Modifier
                    .then(if (isInPane) Modifier else Modifier.navigationBarsPadding())
                    .padding(
                        start = 16.dp,
                        top = 20.dp,
                        end = 16.dp,
                        bottom = if (isInPane) 16.dp else 20.dp
                    )
            )
        }
    }
}
