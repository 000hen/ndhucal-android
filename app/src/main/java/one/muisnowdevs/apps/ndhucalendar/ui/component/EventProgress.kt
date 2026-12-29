package one.muisnowdevs.apps.ndhucalendar.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** How far an event has run, as a wave that fills once on arrival and then keeps flowing. */
@Composable
fun EventProgress(
    progress: Float,
    color: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
    thickness: Dp = 4.dp,
    height: Dp = 12.dp,
    wavelength: Dp = 24.dp
) {
    var target by rememberSaveable { mutableFloatStateOf(0f) }
    LaunchedEffect(progress) { target = progress }
    val filled by animateFloatAsState(
        targetValue = target,
        animationSpec = MaterialTheme.motionScheme.slowSpatialSpec(),
        label = "event progress"
    )
    val stroke = with(LocalDensity.current) { Stroke(thickness.toPx(), cap = StrokeCap.Round) }

    LinearWavyProgressIndicator(
        progress = { filled.coerceIn(0f, 1f) },
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clearAndSetSemantics { },
        color = color,
        trackColor = trackColor,
        stroke = stroke,
        trackStroke = stroke,
        stopSize = 0.dp,
        amplitude = { 1f },
        wavelength = wavelength
    )
}
