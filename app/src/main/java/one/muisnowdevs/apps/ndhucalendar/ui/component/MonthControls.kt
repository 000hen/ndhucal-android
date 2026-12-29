package one.muisnowdevs.apps.ndhucalendar.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.YearMonth
import one.muisnowdevs.apps.ndhucalendar.R

/** The shown month's name, the buttons that step through months or weeks, and the filter's. */
@Composable
fun MonthHeader(
    month: YearMonth,
    isWeekly: Boolean,
    onStep: (Int) -> Unit,
    isFiltered: Boolean,
    onOpenFilter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = dateFormatter(R.string.date_month).format(month),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )
            Text(
                text = "${month.year}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.titleMedium
            )
        }
        PageStepper(isWeekly, onStep)
        FilterButton(isFiltered, onOpenFilter)
    }
}

@Composable
private fun PageStepper(isWeekly: Boolean, onStep: (Int) -> Unit) {
    val haptics = LocalHapticFeedback.current
    fun step(pages: Int) {
        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        onStep(pages)
    }
    val pressed = RoundedCornerShape(12.dp)

    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        FilledTonalIconButton(
            onClick = { step(-1) },
            shapes = IconButtonDefaults.shapes(RoundedCornerShape(24.dp, 8.dp, 8.dp, 24.dp), pressed),
            modifier = Modifier.width(52.dp)
        ) {
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = stringResource(
                    if (isWeekly) R.string.previous_week else R.string.previous_month
                )
            )
        }
        FilledTonalIconButton(
            onClick = { step(1) },
            shapes = IconButtonDefaults.shapes(RoundedCornerShape(8.dp, 24.dp, 24.dp, 8.dp), pressed),
            modifier = Modifier.width(52.dp)
        ) {
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = stringResource(
                    if (isWeekly) R.string.next_week else R.string.next_month
                )
            )
        }
    }
}

@Composable
private fun FilterButton(isFiltered: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    FilledIconToggleButton(
        checked = isFiltered,
        onCheckedChange = { onClick() },
        shapes = IconButtonDefaults.toggleableShapes(),
        colors = IconButtonDefaults.filledIconToggleButtonColors(
            containerColor = scheme.secondaryContainer,
            contentColor = scheme.onSecondaryContainer,
            checkedContainerColor = scheme.primary,
            checkedContentColor = scheme.onPrimary
        )
    ) {
        Icon(
            Icons.Rounded.FilterList,
            contentDescription = stringResource(R.string.filter_categories)
        )
    }
}
