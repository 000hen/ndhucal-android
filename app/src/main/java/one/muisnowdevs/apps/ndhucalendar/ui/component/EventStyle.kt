package one.muisnowdevs.apps.ndhucalendar.ui.component

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import one.muisnowdevs.apps.ndhucalendar.model.EventKind

/**
 * [shape] fills the event's own shape, and [tile] the large surface that shape sits on.
 * [accent] is for thin strokes, which need more contrast than a filled shape.
 */
@Immutable
data class EventColors(
    val shape: Color,
    val onShape: Color,
    val tile: Color,
    val onTile: Color,
    val accent: Color
)

val EventKind.colors: EventColors
    @Composable get() = with(MaterialTheme.colorScheme) {
        when (this@colors) {
            EventKind.Important ->
                EventColors(primary, onPrimary, primaryContainer, onPrimaryContainer, primary)

            EventKind.DayOff ->
                EventColors(tertiary, onTertiary, tertiaryContainer, onTertiaryContainer, tertiary)

            EventKind.Normal ->
                EventColors(
                    secondaryContainer,
                    onSecondaryContainer,
                    surfaceContainerHighest,
                    onSurface,
                    secondary
                )
        }
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val EventKind.shape: Shape
    @Composable get() = when (this) {
        EventKind.Important -> MaterialShapes.Cookie9Sided
        EventKind.DayOff -> MaterialShapes.Cookie4Sided
        EventKind.Normal -> MaterialShapes.Circle
    }.toShape()

/** A turn that lands the shape back on its own outline, so a spin ends where it began. */
val EventKind.symmetricTurn: Float
    get() = when (this) {
        EventKind.Important -> 120f
        EventKind.DayOff -> 90f
        EventKind.Normal -> 0f
    }

/** How much of the shape's width is clear for text, which is less where its sides cave in. */
val EventKind.textWidthShare: Float
    get() = if (this == EventKind.DayOff) 0.64f else 0.76f
