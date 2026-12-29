package one.muisnowdevs.apps.ndhucalendar.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import one.muisnowdevs.apps.ndhucalendar.R
import one.muisnowdevs.apps.ndhucalendar.model.CalendarEntry
import one.muisnowdevs.apps.ndhucalendar.ui.theme.Corners
import uniffi.ndhucal.Subcategory

/** What an event is and who announced it, as one segmented group. */
@Composable
fun EventFacts(entry: CalendarEntry, modifier: Modifier = Modifier) {
    val category = stringResource(R.string.fact_category) to stringResource(entry.category.nameRes)
    val type = stringResource(R.string.fact_type) to stringResource(entry.subcategory.nameRes)
    val source = stringResource(R.string.fact_source) to entry.source
    val facts = listOfNotNull(
        category,
        type.takeIf { entry.subcategory != Subcategory.OTHER },
        source.takeIf { entry.source.isNotBlank() }
    )

    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        facts.forEachIndexed { index, (label, value) -> FactRow(label, value, index, facts.size) }
    }
}

@Composable
private fun FactRow(label: String, value: String, index: Int, count: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = Corners.segment(index, count),
        color = MaterialTheme.colorScheme.surfaceBright
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .semantics(mergeDescendants = true) { },
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = value,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
