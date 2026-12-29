package one.muisnowdevs.apps.ndhucalendar.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import one.muisnowdevs.apps.ndhucalendar.R
import one.muisnowdevs.apps.ndhucalendar.model.CalendarEntry
import one.muisnowdevs.apps.ndhucalendar.model.EventStatus
import one.muisnowdevs.apps.ndhucalendar.model.kind

/**
 * An event's shape with the days left inside. The number and its unit share one baseline and
 * shrink together to fit; [showUnit] drops the unit where the shape is too small for both.
 */
@Composable
fun CountdownShape(
    entry: CalendarEntry,
    today: LocalDate,
    size: Dp,
    modifier: Modifier = Modifier,
    colors: EventColors = entry.kind.colors,
    showUnit: Boolean = true,
    rotation: () -> Float = { 0f }
) {
    val status = statusText(entry, today)
    val days = entry.daysFrom(today)
    val unit = pluralStringResource(
        if (entry.statusOn(today) == EventStatus.Ended) R.plurals.day_unit_ago else R.plurals.day_unit,
        days
    )
    val todayText = stringResource(R.string.today)
    val label = buildAnnotatedString {
        if (days == 0) {
            append(todayText)
            return@buildAnnotatedString
        }
        append("$days")
        if (showUnit) withStyle(SpanStyle(fontSize = UnitScale.em)) { append(" $unit") }
    }
    val largestText = with(LocalDensity.current) { (size * LargestTextShare).toSp() }

    Box(
        modifier = modifier
            .size(size)
            .clearAndSetSemantics { contentDescription = status },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .matchParentSize()
                .graphicsLayer { rotationZ = rotation() }
                .background(colors.shape, entry.kind.shape)
        )
        BasicText(
            text = label,
            modifier = Modifier.fillMaxWidth(entry.kind.textWidthShare),
            style = TextStyle(
                color = colors.onShape,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            ),
            softWrap = false,
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = largestText)
        )
    }
}

private const val UnitScale = 0.34f
private const val LargestTextShare = 0.45f
